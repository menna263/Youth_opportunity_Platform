package youth;
import java.time.LocalDate;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        String key = System.getenv("GEMINI_API_KEY");
        AIService ai = key == null || key.isBlank() ? null
            : new ExternalAIService(key, System.getenv().getOrDefault("GEMINI_MODEL", "gemini-3.8-flash"));
        PlatformManager pm = new PlatformManager(new FileStorageService("data.json"), ai);
        if (pm.data.organizations.isEmpty()) seed(pm);
        SwingUtilities.invokeLater(() -> new MainFrame(pm).setVisible(true));
    }
    private static void seed(PlatformManager pm) { // sample data only
        Organization org = (Organization) pm.register(true, "Demo Tech", "org@demo.com", "demo1234");
        String date = LocalDate.now().plusMonths(3).toString();
        pm.publish(org, new Internship(), new String[]{"Java Developer Intern", "Help build desktop apps.", "Software", "Addis Ababa", "Java, Git", date}, "3", "yes");
        pm.publish(org, new VolunteeringOpportunity(), new String[]{"Digital Literacy Volunteer", "Teach basic computer skills.", "Education", "Adama", "Teaching, Communication", date}, "6", "Education");
        pm.publish(org, new EntryLevelJob(), new String[]{"Junior Data Clerk", "Enter and check records.", "Administration", "Addis Ababa", "Excel, Typing", date}, "Negotiable", "Full-time");
    }
}
