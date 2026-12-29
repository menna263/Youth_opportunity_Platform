package youth;
import java.util.*;

public class Applicant extends User {
    private String education = "", cvText = "";
    private List<String> skills = new ArrayList<>();
    private final Set<String> saved = new LinkedHashSet<>();

    public String getRole() { return "Applicant"; }
    public String getEducation() { return education; }
    public String getCvText() { return cvText; }
    public List<String> getSkills() { return skills; }
    public Set<String> getSaved() { return Collections.unmodifiableSet(saved); }
    public void updateProfile(String edu, String skillText, String cv) {
        education = edu; skills = Opportunity.split(skillText); cvText = cv;
    }
    public void saveOpportunity(String id) { saved.add(id); }
    public void removeSaved(String id) { saved.remove(id); }
}
