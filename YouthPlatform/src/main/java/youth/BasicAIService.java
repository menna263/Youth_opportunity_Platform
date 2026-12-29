package youth;
import java.util.*;

public class BasicAIService implements AIService {
    public List<Opportunity> recommend(Applicant a, List<Opportunity> open) {
        return open.stream().filter(o -> score(a, o) > 0)
            .sorted(Comparator.comparingLong((Opportunity o) -> score(a, o)).reversed()).limit(5).toList();
    }
    private long score(Applicant a, Opportunity o) {
        return a.getSkills().stream().filter(s -> o.getSkills().stream().anyMatch(s::equalsIgnoreCase)).count();
    }
    public String improveCvText(String cv) {
        String t = cv.trim();
        if (t.isEmpty()) return t;
        return Character.toUpperCase(t.charAt(0)) + t.substring(1) + (t.endsWith(".") ? "" : ".");
    }
}
