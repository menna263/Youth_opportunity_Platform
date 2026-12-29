package youth;
import java.util.List;

public interface AIService {
    List<Opportunity> recommend(Applicant applicant, List<Opportunity> open) throws Exception;
    String improveCvText(String cv) throws Exception;
}
