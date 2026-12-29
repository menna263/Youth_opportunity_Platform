package youth;

public enum ApplicationStatus {
    SUBMITTED, UNDER_REVIEW, SHORTLISTED, ACCEPTED, REJECTED, WITHDRAWN;
    boolean isFinal() { return this == ACCEPTED || this == REJECTED || this == WITHDRAWN; }
    boolean canChangeTo(ApplicationStatus next) { return !isFinal() && next.ordinal() > ordinal(); }
}
