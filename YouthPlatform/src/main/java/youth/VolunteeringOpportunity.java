package youth;

public class VolunteeringOpportunity extends Opportunity {
    private int hoursPerWeek;
    private String cause;
    public String getType() { return "Volunteering"; }
    public String[] extraLabels() { return new String[]{"Hours per week", "Cause"}; }
    public String[] extraValues() { return new String[]{"" + hoursPerWeek, cause}; }
    public void setExtra(String a, String b) { hoursPerWeek = Integer.parseInt(a.trim()); cause = b; }
}
