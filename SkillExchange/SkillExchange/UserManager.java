import java.util.ArrayList;
import java.util.HashMap;

// Member 1 - registration and profile editing
public class UserManager {
    private HashMap<Integer, User> users = new HashMap<>();

    public void register(User user) {
        if (users.containsKey(user.getId())) {
            throw new IllegalArgumentException("User ID already exists.");
        }
        for (User u : users.values()) {
            if (u.getEmail().equalsIgnoreCase(user.getEmail())) {
                throw new IllegalArgumentException("Email already registered.");
            }
        }
        users.put(user.getId(), user);
    }

    public void updateProfile(int id, String newName, String newEmail) {
        User user = findById(id);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        for (User u : users.values()) {
            if (u != user && u.getEmail().equalsIgnoreCase(newEmail.trim())) {
                throw new IllegalArgumentException("Email already registered.");
            }
        }
        if (!newEmail.contains("@")) {
            throw new IllegalArgumentException("Invalid email.");
        }
        user.setName(newName);
        user.setEmail(newEmail);
    }

    public User findById(int id) { return users.get(id); }
    public ArrayList<User> getUsers() { return new ArrayList<>(users.values()); }
}
