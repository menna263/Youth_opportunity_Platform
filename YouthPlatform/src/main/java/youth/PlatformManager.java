package youth;
import java.util.*;
import java.util.stream.Stream;

public class PlatformManager {
    private final StorageService storage;
    private final AIService ai, fallback = new BasicAIService();
    final DataStore data;
    public record Recommendation(List<Opportunity> items, String note) {}

    public PlatformManager(StorageService storage, AIService ai) {
        this.storage = storage; this.ai = ai; data = storage.load();
    }
    public void save() { storage.save(data); }
    private Stream<User> users() { return Stream.concat(data.applicants.stream(), data.organizations.stream()); }
    public User user(String id) { return users().filter(u -> u.getUserId().equals(id)).findFirst().orElseThrow(); }

    public User register(boolean organization, String name, String email, String password) {
        String mail = email.trim().toLowerCase();
        if (name.isBlank() || !mail.matches("\\S+@\\S+\\.\\S+")) throw new IllegalArgumentException("Enter a name and a valid email.");
        if (password.length() < 8) throw new IllegalArgumentException("Password needs at least 8 characters.");
        if (users().anyMatch(u -> u.getEmail().equals(mail))) throw new IllegalArgumentException("Email already registered.");
        User u = organization ? new Organization() : new Applicant();
        u.init(name.trim(), mail, Passwords.hash(password));
        if (u instanceof Organization o) data.organizations.add(o); else data.applicants.add((Applicant) u);
        save();
        return u;
    }
    public User login(String email, String password) {
        return users().filter(u -> u.getEmail().equalsIgnoreCase(email.trim()) && u.checkPassword(password))
            .findFirst().orElseThrow(() -> new IllegalArgumentException("Wrong email or password."));
    }
    public List<Opportunity> opportunities() {
        List<Opportunity> all = new ArrayList<>(data.internships);
        all.addAll(data.volunteering); all.addAll(data.jobs);
        return all;
    }
    public Opportunity opportunity(String id) { return opportunities().stream().filter(o -> o.getId().equals(id)).findFirst().orElseThrow(); }
    public List<Opportunity> search(SearchFilter f) { return opportunities().stream().filter(o -> o.isAvailable() && f.matches(o)).toList(); }

    public void publish(Organization org, Opportunity o, String[] common, String a, String b) {
        o.setExtra(a, b);
        o.update(org.getUserId(), common);
        if (o instanceof Internship i) data.internships.add(i);
        else if (o instanceof VolunteeringOpportunity v) data.volunteering.add(v);
        else data.jobs.add((EntryLevelJob) o);
        save();
    }
    public void submitApplication(Applicant a, Opportunity o, String note) {
        if (!o.isAvailable()) throw new IllegalStateException("This opportunity is closed or expired.");
        if (data.applications.stream().anyMatch(x -> x.getApplicantId().equals(a.getUserId()) && x.getOpportunityId().equals(o.getId())))
            throw new IllegalStateException("You already applied to this opportunity.");
        data.applications.add(Application.create(a.getUserId(), o.getId(), note));
        save();
    }
    public void changeStatus(Application a, ApplicationStatus s) { a.updateStatus(s); save(); }

    public Recommendation recommend(Applicant a) throws Exception {
        List<Opportunity> open = search(new SearchFilter("", "", "", "", ""));
        try { if (ai != null) return new Recommendation(ai.recommend(a, open), "Recommended by the AI model"); }
        catch (Exception e) { System.err.println(e.getMessage()); }
        return new Recommendation(fallback.recommend(a, open), "AI unavailable: basic skill matching used");
    }
    public String improveCv(String cv) throws Exception {
        if (cv.isBlank()) throw new IllegalArgumentException("Write a CV description first.");
        if (ai == null) throw new IllegalStateException("AI is not set up. Add your API key.");
        try { return ai.improveCvText(cv); }
        catch (Exception e) {
            System.err.println(e.getMessage());
            throw new IllegalStateException("AI is busy. Your CV was not changed, so try again shortly.");
        }
    }
}
