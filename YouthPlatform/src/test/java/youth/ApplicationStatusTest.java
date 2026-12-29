package youth;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ApplicationStatusTest {
    @Test void acceptedCannotGoBack() {
        assertFalse(ApplicationStatus.ACCEPTED.canChangeTo(ApplicationStatus.SUBMITTED));
        assertTrue(ApplicationStatus.SUBMITTED.canChangeTo(ApplicationStatus.UNDER_REVIEW));
    }
}
