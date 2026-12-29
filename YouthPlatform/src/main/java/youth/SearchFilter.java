package youth;

public record SearchFilter(String keyword, String type, String field, String location, String skill) {
    private static boolean has(String text, String part) { return text.toLowerCase().contains(part.trim().toLowerCase()); }
    public boolean matches(Opportunity o) {
        return (has(o.getTitle(), keyword) || has(o.getDescription(), keyword)) && has(o.getType(), type)
            && has(o.getField(), field) && has(o.getLocation(), location) && has(String.join(",", o.getSkills()), skill);
    }
}
