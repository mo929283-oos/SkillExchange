import java.util.ArrayList;

// Member 2 - Abstraction: no generic Skill, only Technical or Personal
public abstract class Skill {
    private int skillId;
    private String skillName;
    private String category;

    protected Skill(int skillId, String skillName, String category) {
        this.skillId = skillId;
        this.category = category;
        updateSkill(skillName);
    }

    public void addSkill(ArrayList<Skill> skills) {
        for (Skill s : skills) {
            if (s.skillName.equalsIgnoreCase(skillName)) {
                return; // no duplicates
            }
        }
        skills.add(this);
    }

    public void updateSkill(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        this.skillName = newName.trim();
    }

    public void deleteSkill(ArrayList<Skill> skills) {
        skills.removeIf(s -> s.skillName.equalsIgnoreCase(skillName));
    }

    public void displaySkill() {
        System.out.println("- " + skillName);
    }

    public int getSkillId() { return skillId; }
    public String getSkillName() { return skillName; }
    public String getSkillCategory() { return category; }
}
