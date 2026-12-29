package youth;
import java.util.UUID;

public abstract class User {
    private final String userId = UUID.randomUUID().toString();
    private String fullName, email, passwordHash;

    void init(String name, String email, String hash) { fullName = name; this.email = email; passwordHash = hash; }
    public abstract String getRole();
    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public void setFullName(String n) { fullName = n; }
    boolean checkPassword(String p) { return Passwords.matches(p, passwordHash); }
}
