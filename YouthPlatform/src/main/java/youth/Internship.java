package youth;

public class Internship extends Opportunity {
    private int durationMonths;
    private boolean paid;
    public String getType() { return "Internship"; }
    public String[] extraLabels() { return new String[]{"Duration (months)", "Paid (yes/no)"}; }
    public String[] extraValues() { return new String[]{"" + durationMonths, paid ? "yes" : "no"}; }
    public void setExtra(String a, String b) { durationMonths = Integer.parseInt(a.trim()); paid = b.trim().equalsIgnoreCase("yes"); }
}
