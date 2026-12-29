package youth;

public class EntryLevelJob extends Opportunity {
    private String salaryRange, employmentType;
    public String getType() { return "Entry-level job"; }
    public String[] extraLabels() { return new String[]{"Salary range", "Employment type"}; }
    public String[] extraValues() { return new String[]{salaryRange, employmentType}; }
    public void setExtra(String a, String b) { salaryRange = a; employmentType = b; }
}
