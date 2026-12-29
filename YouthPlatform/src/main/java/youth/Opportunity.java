package youth;
import java.time.LocalDate;
import java.util.*;

public abstract class Opportunity {
    private final String id = UUID.randomUUID().toString().substring(0, 8);
    private String organizationId, title, description, field, location, deadline;
    private List<String> skills = new ArrayList<>();
    private boolean open = true;

    static List<String> split(String text) {
        return new ArrayList<>(Arrays.stream(text.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
    }
    void update(String orgId, String[] v) { // title, description, field, location, skills, deadline
        for (int i : new int[]{0, 2, 3, 5})
            if (v[i].isBlank()) throw new IllegalArgumentException("Title, field, location and deadline are required.");
        LocalDate date;
        try { date = LocalDate.parse(v[5].trim()); }
        catch (Exception e) { throw new IllegalArgumentException("Deadline must look like 2027-03-31."); }
        if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Deadline is in the past.");
        organizationId = orgId; title = v[0]; description = v[1]; field = v[2]; location = v[3];
        skills = split(v[4]); deadline = date.toString();
    }
    public abstract String getType();
    public abstract String[] extraLabels();
    public abstract String[] extraValues();
    public abstract void setExtra(String a, String b);

    public String getDetails() {
        String[] l = extraLabels(), v = extraValues();
        return title + " (" + getType() + ")\nField: " + field + "\nLocation: " + location + "\nSkills: "
            + String.join(", ", skills) + "\nDeadline: " + deadline + "\n" + l[0] + ": " + v[0] + "\n"
            + l[1] + ": " + v[1] + "\n\n" + description;
    }
    public boolean isExpired() { return LocalDate.parse(deadline).isBefore(LocalDate.now()); }
    public boolean isAvailable() { return open && !isExpired(); }
    public void close() { open = false; }
    public boolean isOpen() { return open; }
    public String getId() { return id; }
    public String getOrganizationId() { return organizationId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getField() { return field; }
    public String getLocation() { return location; }
    public String getDeadline() { return deadline; }
    public List<String> getSkills() { return skills; }
}
