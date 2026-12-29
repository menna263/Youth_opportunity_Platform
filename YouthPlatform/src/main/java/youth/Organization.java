package youth;

public class Organization extends User {
    private String sector = "", description = "";
    public String getRole() { return "Organization"; }
    public String getSector() { return sector; }
    public String getDescription() { return description; }
    public void updateProfile(String s, String d) { sector = s; description = d; }
}
