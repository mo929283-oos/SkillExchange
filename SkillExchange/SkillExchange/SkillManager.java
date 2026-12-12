import java.util.ArrayList;
import java.util.HashMap;

// Member 2 - creates and organizes skills
public class SkillManager {
    private static final String[] PERSONAL = {
        "Communication", "Leadership", "Time Management",
        "Public Speaking", "Problem Solving", "Teamwork"
    };
    private static final HashMap<String, Skill> skills = new HashMap<>();
    private static int nextId = 1;

    // Returns the existing skill, or creates it with the right category
    public static Skill createSkill(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        String clean = name.trim();
        String key = clean.toLowerCase();

        if (!skills.containsKey(key)) {
            boolean personal = false;
            for (String p : PERSONAL) {
                if (p.equalsIgnoreCase(clean)) personal = true;
            }
            skills.put(key, personal
                    ? new PersonalSkill(nextId++, clean)
                    : new TechnicalSkill(nextId++, clean));
        }
        return skills.get(key);
    }

    public static ArrayList<Skill> getSkillsByCategory(String category) {
        ArrayList<Skill> result = new ArrayList<>();
        for (Skill s : skills.values()) {
            if (s.getSkillCategory().equalsIgnoreCase(category)) result.add(s);
        }
        return result;
    }
}
