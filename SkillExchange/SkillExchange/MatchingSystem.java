import java.util.ArrayList;

// Member 3
public class MatchingSystem {
    private ArrayList<User> users = new ArrayList<>();
    private ArrayList<User> matchedUsers = new ArrayList<>();

    public void addUser(User user) {
        if (!users.contains(user)) users.add(user);
    }

    // true if user2 can teach something user1 wants to learn
    public boolean checkMatch(User user1, User user2) {
        for (Skill wanted : user1.getLearningSkills()) {
            for (Skill offered : user2.getTeachingSkills()) {
                if (wanted.getSkillName().equalsIgnoreCase(offered.getSkillName())) {
                    return true;
                }
            }
        }
        return false;
    }

    public ArrayList<User> findMatches(User user) {
        matchedUsers.clear();
        for (User other : users) {
            if (other != user && checkMatch(user, other)) matchedUsers.add(other);
        }
        displayMatches(user);
        return new ArrayList<>(matchedUsers);
    }

    public ArrayList<User> findMutualMatches(User user) {
        ArrayList<User> mutual = new ArrayList<>();
        for (User other : users) {
            if (other != user && checkMatch(user, other) && checkMatch(other, user)) {
                mutual.add(other);
            }
        }
        return mutual;
    }

    public void displayMatches(User user) {
        if (matchedUsers.isEmpty()) {
            System.out.println("No matches found.");
            return;
        }
        for (User other : matchedUsers) {
            if (checkMatch(other, user)) {
                System.out.println("Mutual Match Found!");
                System.out.println(user.getName() + " <--> " + other.getName());
            } else {
                System.out.println("Potential Match Found!");
                System.out.println(user.getName() + " --> " + other.getName());
            }
        }
    }
}
