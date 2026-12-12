import java.util.ArrayList;

// Member 1 - Encapsulation: private data, controlled access
public class User {
    private int id;
    private String name;
    private String email;
    private ArrayList<Skill> teachingSkills = new ArrayList<>();
    private ArrayList<Skill> learningSkills = new ArrayList<>();

    public User(int id, String name, String email) {
        this.id = id;
        setName(name);
        setEmail(email);
    }

    public void addTeachingSkill(Skill skill) { skill.addSkill(teachingSkills); }
    public void addLearningSkill(Skill skill) { skill.addSkill(learningSkills); }

    public void addTeachingSkill(String name) { addTeachingSkill(SkillManager.createSkill(name)); }
    public void addLearningSkill(String name) { addLearningSkill(SkillManager.createSkill(name)); }

    public void removeTeachingSkill(Skill skill) { skill.deleteSkill(teachingSkills); }
    public void removeLearningSkill(Skill skill) { skill.deleteSkill(learningSkills); }

    public void displayProfile() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        displayTeachingSkills();
        displayLearningSkills();
    }

    public void displayTeachingSkills() {
        System.out.println(name + "'s Teaching Skills:");
        for (Skill s : teachingSkills) s.displaySkill();
    }

    public void displayLearningSkills() {
        System.out.println(name + "'s Learning Skills:");
        for (Skill s : learningSkills) s.displaySkill();
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email.");
        }
        this.email = email.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    // Copies, so the lists cannot be changed from outside
    public ArrayList<Skill> getTeachingSkills() { return new ArrayList<>(teachingSkills); }
    public ArrayList<Skill> getLearningSkills() { return new ArrayList<>(learningSkills); }
}
