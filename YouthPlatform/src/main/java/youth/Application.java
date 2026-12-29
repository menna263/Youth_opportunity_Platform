package youth;
import java.time.LocalDate;

public class Application {
    private String applicantId, opportunityId, coverNote, submittedOn;
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    static Application create(String applicantId, String opportunityId, String note) {
        Application a = new Application();
        a.applicantId = applicantId; a.opportunityId = opportunityId; a.coverNote = note;
        a.submittedOn = LocalDate.now().toString();
        return a;
    }
    public void updateStatus(ApplicationStatus next) {
        if (!status.canChangeTo(next)) throw new IllegalStateException("Cannot change " + status + " to " + next);
        status = next;
    }
    public ApplicationStatus getStatus() { return status; }
    public String getApplicantId() { return applicantId; }
    public String getOpportunityId() { return opportunityId; }
    public String getCoverNote() { return coverNote; }
    public String getSubmittedOn() { return submittedOn; }
}
