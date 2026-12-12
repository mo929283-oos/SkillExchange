import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class GUI extends JFrame {
    private final UserManager userManager = new UserManager();
    private final MatchingSystem matching = new MatchingSystem();
    private final ArrayList<ExchangeRequest> requests = new ArrayList<>();
    private final ArrayList<ExchangeSession> sessions = new ArrayList<>();
    private int nextUserId = 1, nextRequestId = 1, nextSessionId = 1, nextRatingId = 1;

    // "current user" = the person using the app right now
    private final JComboBox<String> userBox = new JComboBox<>();
    private final JTextArea profile = area(), reviews = area();
    private final DefaultListModel<String> matchModel = new DefaultListModel<>();
    private final DefaultListModel<String> requestModel = new DefaultListModel<>();
    private final DefaultListModel<String> sessionModel = new DefaultListModel<>();
    private final JList<String> matchList = new JList<>(matchModel);
    private final JList<String> requestList = new JList<>(requestModel);
    private final JList<String> sessionList = new JList<>(sessionModel);
    private final ArrayList<User> shownMatches = new ArrayList<>();

    private GUI() {
        super("Skill Exchange Platform");

        JPanel top = row(new JLabel("Current user:"), userBox,
                button("Register", this::register), button("Edit Profile", this::edit));
        userBox.addActionListener(e -> refresh());

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Profile & Skills", tab(new JScrollPane(profile),
                button("Add Teaching Skill", () -> addSkill(true)),
                button("Add Learning Skill", () -> addSkill(false))));
        tabs.add("Matching", tab(new JScrollPane(matchList),
                button("Send Request", this::sendRequest)));
        tabs.add("Requests", tab(new JScrollPane(requestList),
                button("Accept", () -> answer(true)),
                button("Reject", () -> answer(false))));
        tabs.add("Sessions", tab(new JScrollPane(sessionList),
                button("Complete", () -> finish(true)),
                button("Cancel", () -> finish(false)),
                button("Rate Partner", this::rate)));
        tabs.add("Reviews", new JScrollPane(reviews));

        add(top, BorderLayout.NORTH);
        add(tabs);
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private User current() {
        int i = userBox.getSelectedIndex();
        if (i < 0) throw new IllegalStateException("Register a user first.");
        return userManager.getUsers().get(i);
    }

    private void register() {
        String[] data = askUser("", "");
        if (data == null) return;
        User user = new User(nextUserId, data[0], data[1]);
        userManager.register(user);
        matching.addUser(user);
        nextUserId++;
        userBox.addItem(user.getName());
        userBox.setSelectedIndex(userBox.getItemCount() - 1);
    }

    private void edit() {
        User user = current();
        String[] data = askUser(user.getName(), user.getEmail());
        if (data == null) return;
        userManager.updateProfile(user.getId(), data[0], data[1]);
        int i = userBox.getSelectedIndex();
        userBox.insertItemAt(user.getName(), i);
        userBox.removeItemAt(i + 1);
        userBox.setSelectedIndex(i);
        refresh();
    }

    private String[] askUser(String name, String email) {
        JTextField n = new JTextField(name), m = new JTextField(email);
        Object[] form = {"Name:", n, "Email:", m};
        int ok = JOptionPane.showConfirmDialog(this, form, "Profile",
                JOptionPane.OK_CANCEL_OPTION);
        return ok == JOptionPane.OK_OPTION ? new String[]{n.getText(), m.getText()} : null;
    }

    private void addSkill(boolean teaching) {
        User user = current();
        JComboBox<String> box = new JComboBox<>(new String[]{
                "Programming", "Java", "Web Development", "Graphic Design", "Video Editing",
                "Data Analysis", "Cybersecurity", "Communication", "Leadership",
                "Time Management", "Public Speaking", "Problem Solving", "Teamwork"});
        box.setEditable(true); // the user can also type a new skill
        int ok = JOptionPane.showConfirmDialog(this, box, "Choose a skill",
                JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        String name = (String) box.getSelectedItem();
        if (teaching) user.addTeachingSkill(name);
        else user.addLearningSkill(name);
        refresh();
    }

    private void sendRequest() {
        int i = matchList.getSelectedIndex();
        if (i < 0) throw new IllegalStateException("Select a match first.");
        User me = current(), other = shownMatches.get(i);
        for (ExchangeRequest r : requests) {
            if (r.getSender() == me && r.getReceiver() == other
                    && r.getRequestStatus().equals("Pending")) {
                throw new IllegalStateException("A request is already pending.");
            }
        }
        requests.add(new ExchangeRequest(nextRequestId++, me, other));
        refresh();
        message("Request sent to " + other.getName() + ".");
    }

    private void answer(boolean accept) {
        int i = requestList.getSelectedIndex();
        if (i < 0) throw new IllegalStateException("Select a request first.");
        ExchangeRequest r = mine().get(i);
        if (r.getReceiver() != current()) {
            throw new IllegalStateException("Only the receiver can answer this request.");
        }
        if (!accept) {
            r.reject();
        } else {
            String date = JOptionPane.showInputDialog(this, "Session date (e.g. 2026-12-20):");
            if (date == null || date.trim().isEmpty()) return;
            r.accept();
            ExchangeSession s = new ExchangeSession(nextSessionId++, r);
            s.scheduleSession(date.trim());
            sessions.add(s);
        }
        refresh();
    }

    private ExchangeSession selectedSession() {
        int i = sessionList.getSelectedIndex();
        if (i < 0) throw new IllegalStateException("Select a session first.");
        return mySessions().get(i);
    }

    private void finish(boolean completed) {
        ExchangeSession s = selectedSession();
        if (completed) s.complete();
        else s.cancel();
        refresh();
    }

    private void rate() {
        ExchangeSession s = selectedSession();
        User me = current();
        User partner = s.getRequest().getSender() == me
                ? s.getRequest().getReceiver() : s.getRequest().getSender();
        JComboBox<Integer> score = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        JTextField text = new JTextField();
        Object[] form = {"Score:", score, "Review:", text};
        int ok = JOptionPane.showConfirmDialog(this, form, "Rate " + partner.getName(),
                JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        Rating rating = new Rating(nextRatingId, s, me, partner,
                (Integer) score.getSelectedItem(), text.getText());
        rating.addRating();
        nextRatingId++;
        reviews.append(me.getName() + " -> " + partner.getName() + ": "
                + score.getSelectedItem() + "/5  " + text.getText() + "\n");
        refresh();
        message("Rating saved. " + partner.getName() + "'s average: "
                + Rating.calculateAverageRating(partner));
    }

    private ArrayList<ExchangeRequest> mine() {
        ArrayList<ExchangeRequest> list = new ArrayList<>();
        User me = current();
        for (ExchangeRequest r : requests) {
            if (r.getSender() == me || r.getReceiver() == me) list.add(r);
        }
        return list;
    }

    private ArrayList<ExchangeSession> mySessions() {
        ArrayList<ExchangeSession> list = new ArrayList<>();
        ArrayList<ExchangeRequest> my = mine();
        for (ExchangeSession s : sessions) {
            if (my.contains(s.getRequest())) list.add(s);
        }
        return list;
    }

    private void refresh() {
        if (userBox.getSelectedIndex() < 0) return;
        User me = current();

        StringBuilder text = new StringBuilder("Name: " + me.getName()
                + "\nEmail: " + me.getEmail()
                + "\nAverage rating: " + Rating.calculateAverageRating(me));
        text.append("\n\nTeaching Skills:\n");
        for (Skill s : me.getTeachingSkills()) text.append(line(s));
        text.append("\nLearning Skills:\n");
        for (Skill s : me.getLearningSkills()) text.append(line(s));
        profile.setText(text.toString());

        matchModel.clear();
        shownMatches.clear();
        shownMatches.addAll(matching.findMatches(me));
        for (User u : shownMatches) {
            String type = matching.checkMatch(u, me) ? "Mutual Match" : "Potential Match";
            matchModel.addElement(u.getName() + "  (" + type + ")");
        }

        requestModel.clear();
        for (ExchangeRequest r : mine()) {
            requestModel.addElement(r.getSender().getName() + " -> "
                    + r.getReceiver().getName() + "  [" + r.getRequestStatus() + "]");
        }

        sessionModel.clear();
        for (ExchangeSession s : mySessions()) {
            sessionModel.addElement("Session #" + s.getSessionId() + ": "
                    + s.getRequest().getSender().getName() + " & "
                    + s.getRequest().getReceiver().getName() + "  [" + s.getStatus() + "]");
        }
    }

    private static String line(Skill s) {
        return "  - " + s.getSkillName() + " (" + s.getSkillCategory() + ")\n";
    }

    private static JTextArea area() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        return a;
    }

    private static JPanel row(Component... parts) {
        JPanel p = new JPanel();
        for (Component c : parts) p.add(c);
        return p;
    }

    private static JPanel tab(Component center, Component... buttons) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(center);
        p.add(row(buttons), BorderLayout.SOUTH);
        return p;
    }

    // every button shows errors in a dialog instead of crashing
    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                message(ex.getMessage());
            }
        });
        return b;
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUI().setVisible(true));
    }
}
