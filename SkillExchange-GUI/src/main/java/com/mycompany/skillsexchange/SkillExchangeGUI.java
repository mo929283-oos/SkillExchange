package com.mycompany.skillsexchange;

import PersonalSkill.PersonalSkill;
import TechnicalSkill.TechnicalSkill;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SkillExchangeGUI extends JFrame {
    static final Color INK = new Color(0x12343B), ACCENT = new Color(0x0F7C78),
            MIST = new Color(0xF2F6F6), LINE = new Color(0xD5E0E0), GOLD = new Color(0xF2B134);
    static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);

    final SkillExchangeController controller = new SkillExchangeController();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards), nav = new JPanel(new GridLayout(0, 1, 0, 4));
    private boolean refreshing;

    final JTextField name = field(), email = field(), skillName = field(), date = field(), review = field();
    final JComboBox<User> skillUser = userBox(null), matchUser = userBox(null), viewAs = userBox("All users"), reviewer = userBox(null);
    final JComboBox<String> category = new JComboBox<>(new String[]{"Technical", "Personal"});
    final JComboBox<String> direction = new JComboBox<>(new String[]{"I can teach it", "I want to learn it"});
    final JComboBox<ExchangeSession> completed = new JComboBox<>();
    final JSpinner score = new JSpinner(new SpinnerNumberModel(5, 1, 5, 1));
    final JTable users = table("ID", "Name", "Email", "Teaches", "Wants to learn", "Rating");
    final JTable skills = table("ID", "Skill", "Category");
    final JTable matches = table("Name", "Match", "Teaches", "Rating");
    final JTable requests = table("No.", "From", "To", "Status");
    final JTable sessions = table("No.", "Between", "Date", "Status");
    final JTable ratings = table("From", "To", "Score", "Review");

    public SkillExchangeGUI() {
        super("Skill Exchange Platform");
        JPanel side = new JPanel(new BorderLayout(0, 24));
        side.setBackground(INK);
        side.setBorder(BorderFactory.createEmptyBorder(24, 14, 24, 14));
        JLabel brand = new JLabel("<html><b>Skill Exchange</b><br><font size='3' color='#F2B134'>Teach one, learn one</font></html>");
        brand.setFont(BODY.deriveFont(20f));
        brand.setForeground(Color.WHITE);
        side.add(brand, BorderLayout.NORTH);
        nav.setOpaque(false);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(nav, BorderLayout.NORTH);
        side.add(holder);

        page("Users", "Register, or select a row to edit that profile.",
                form("Name", name, "Email", email, button("Register", this::register), button("Save changes", this::saveProfile)), users);
        page("Skills", "Add a skill a user can teach or wants to learn.",
                form("User", skillUser, "Skill name", skillName, "Category", category, "Goal", direction, button("Add skill", this::addSkill)), skills);
        page("Matches", "A mutual match means you can both teach each other.",
                form("Find matches for", matchUser, button("Send request", this::sendRequest)), matches);
        page("Requests", "Choose a user to see what they sent and received.",
                form("View as", viewAs, button("Accept", () -> answer(true)), button("Reject", () -> answer(false)),
                        button("Create session", this::createSession)), requests);
        page("Sessions", "Set a date, then complete or cancel the session.",
                form("Date (dd/mm/yyyy)", date, button("Set date", this::setDate), button("Complete", () -> finish(true)),
                        button("Cancel session", () -> finish(false))), sessions);
        page("Ratings", "Rate your partner after a completed session.",
                form("Session", completed, "Your name", reviewer, "Score (1 to 5)", score, "Review", review,
                        button("Submit rating", this::rate)), ratings);

        users.getSelectionModel().addListSelectionListener(e -> {
            User u = selectedUser();
            if (u != null) { name.setText(u.getName()); email.setText(u.getEmail()); }
        });
        for (JComboBox<?> box : List.of(matchUser, viewAs)) box.addActionListener(e -> refresh());
        completed.addActionListener(e -> { if (!refreshing) fillReviewers(); });
        completed.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof ExchangeSession x) setText((controller.getSessions().indexOf(x) + 1) + ". " + pair(x));
                return this;
            }
        });

        add(side, BorderLayout.WEST);
        add(content);
        show("Users");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(920, 580));
        setLocationRelativeTo(null);
    }

    // ---------- Actions ----------
    void register() {
        if (!validProfile(null)) return;
        controller.addUser(new User(controller.getUsers().size() + 1, name.getText().trim(), email.getText().trim()));
        name.setText("");
        email.setText("");
        refresh();
    }

    void saveProfile() {
        User u = selectedUser();
        if (u == null) { message("Select a user in the table first."); return; }
        if (!validProfile(u)) return;
        u.updateProfile(name.getText().trim(), email.getText().trim());
        refresh();
    }

    private boolean validProfile(User editing) {
        String mail = email.getText().trim();
        if (name.getText().trim().isEmpty() || !mail.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            message("Enter a name and a valid email address.");
            return false;
        }
        for (User u : controller.getUsers()) {
            if (u != editing && u.getEmail().equalsIgnoreCase(mail)) { message("This email is already registered."); return false; }
        }
        return true;
    }

    void addSkill() {
        User u = (User) skillUser.getSelectedItem();
        String text = skillName.getText().trim();
        if (u == null || text.isEmpty()) { message("Choose a user and type a skill name."); return; }
        Skill skill = null;
        for (Skill s : controller.getSkills()) if (s.getSkillName().equalsIgnoreCase(text)) skill = s;
        if (skill == null) {
            int id = controller.getSkills().size() + 1;
            if (category.getSelectedIndex() == 0) {
    skill = new TechnicalSkill(id, text);
} else {
    skill = new PersonalSkill(id, text);
}
            skill.addSkill();
        }
        boolean teaching = direction.getSelectedIndex() == 0;
        ArrayList<Skill> list = teaching ? u.getTeachingSkills() : u.getLearningSkills();
        if (list.contains(skill)) { message(u.getName() + " already has this skill in that list."); return; }
        if ((teaching ? u.getLearningSkills() : u.getTeachingSkills()).contains(skill)) {
            message("A user cannot both teach and learn the same skill.");
            return;
        }
        if (teaching) u.addTeachingSkill(skill); else u.addLearningSkill(skill);
        skillName.setText("");
        refresh();
    }

    void sendRequest() {
        User from = (User) matchUser.getSelectedItem();
        int row = matches.getSelectedRow();
        if (from == null || row < 0) { message("Select a match in the table first."); return; }
        User to = controller.findMatches(from).get(row);
        for (ExchangeRequest r : controller.getRequests()) {
            boolean same = (r.getSender() == from && r.getReceiver() == to) || (r.getSender() == to && r.getReceiver() == from);
            boolean open = r.getRequestStatus().equals("Pending")
                    || (r.getRequestStatus().equals("Accepted") && !closed(r));
            if (same && open) { message("There is already an open request between these two users."); return; }
        }
        controller.createRequest(controller.getRequests().size() + 1, from, to);
        refresh();
        message("Request sent to " + to.getName() + ".");
    }

    private boolean closed(ExchangeRequest r) {
        for (ExchangeSession s : controller.getSessions())
            if (s.getRequest() == r && !s.getSessionStatus().equals("Scheduled")) return true;
        return false;
    }

    private ExchangeRequest selectedRequest() {
        int row = requests.getSelectedRow();
        if (row < 0) { message("Select a request first."); return null; }
        int number = (Integer) requests.getValueAt(row, 0);
        return controller.getRequests().get(number - 1);
    }

    void answer(boolean accept) {
        ExchangeRequest r = selectedRequest();
        if (r == null) return;
        if (!r.getRequestStatus().equals("Pending")) { message("This request was already answered."); return; }
        Object viewer = viewAs.getSelectedItem();
        if (viewer != null && viewer != r.getReceiver()) { message("Only " + r.getReceiver().getName() + " can answer this request."); return; }
        if (accept) controller.acceptRequest(r); else controller.rejectRequest(r);
        refresh();
    }

    void createSession() {
        ExchangeRequest r = selectedRequest();
        if (r == null) return;
        if (!r.getRequestStatus().equals("Accepted")) { message("The request must be accepted first."); return; }
        for (ExchangeSession s : controller.getSessions())
            if (s.getRequest() == r && !s.getSessionStatus().equals("Cancelled")) { message("This request already has a session."); return; }
        controller.createSession(controller.getSessions().size() + 1, r);
        refresh();
        show("Sessions");
    }

    private ExchangeSession selectedSession() {
        int row = sessions.getSelectedRow();
        if (row < 0) { message("Select a session first."); return null; }
        ExchangeSession s = controller.getSessions().get(row);
        if (!s.getSessionStatus().equals("Scheduled")) { message("This session is already " + s.getSessionStatus().toLowerCase() + "."); return null; }
        return s;
    }

    void setDate() {
        ExchangeSession s = selectedSession();
        if (s == null) return;
        try {
            LocalDate day = LocalDate.parse(date.getText().trim(),
                    DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT));
            if (day.isBefore(LocalDate.now())) { message("Choose today or a later date."); return; }
        } catch (java.time.format.DateTimeParseException e) {
            message("Write the date as dd/mm/yyyy.");
            return;
        }
        controller.scheduleSession(s, date.getText().trim());
        refresh();
    }

    void finish(boolean done) {
        ExchangeSession s = selectedSession();
        if (s == null) return;
        if (done && s.getSessionDate().equals("Not Set")) { message("Set the session date first."); return; }
        if (done) controller.completeSession(s); else controller.cancelSession(s);
        refresh();
    }

    void rate() {
        ExchangeSession s = (ExchangeSession) completed.getSelectedItem();
        User from = (User) reviewer.getSelectedItem();
        if (s == null || from == null) { message("Complete a session before rating."); return; }
        ExchangeRequest r = s.getRequest();
        User to = from == r.getSender() ? r.getReceiver() : r.getSender();
        Rating rating = new Rating(controller.getRatings().size() + 1, from, to, s,
                (Integer) score.getValue(), review.getText().trim());
        if (!controller.addRating(rating)) { message(from.getName() + " already rated this session."); return; }
        review.setText("");
        refresh();
    }

    // ---------- Refresh ----------
    void refresh() {
        if (refreshing) return;
        refreshing = true;
        ArrayList<User> all = controller.getUsers();
        for (JComboBox<User> box : List.of(skillUser, matchUser, viewAs))
            fill(box, all, box == viewAs);

        clear(users);
        for (User u : all) row(users, u.getUserId(), u.getName(), u.getEmail(), names(u.getTeachingSkills()), names(u.getLearningSkills()), rating(u));
        clear(skills);
        for (Skill s : controller.getSkills()) row(skills, s.getSkillId(), s.getSkillName(), s.getSkillCategory());
        clear(matches);
        User me = (User) matchUser.getSelectedItem();
        if (me != null) {
            List<User> mutual = controller.findMutualMatches(me);
            for (User u : controller.findMatches(me))
                row(matches, u.getName(), mutual.contains(u) ? "Mutual" : "Potential", names(u.getTeachingSkills()), rating(u));
        }
        clear(requests);
        Object viewer = viewAs.getSelectedItem();
        int n = 1;
        for (ExchangeRequest r : controller.getRequests()) {
            if (viewer == null || viewer == r.getSender() || viewer == r.getReceiver())
                row(requests, n, r.getSender().getName(), r.getReceiver().getName(), r.getRequestStatus());
            n++;
        }
        clear(sessions);
        ArrayList<ExchangeSession> done = new ArrayList<>();
        n = 1;
        for (ExchangeSession s : controller.getSessions()) {
            row(sessions, n++, pair(s), s.getSessionDate(), s.getSessionStatus());
            if (s.getSessionStatus().equals("Completed")) done.add(s);
        }
        fill(completed, done, false);
        fillReviewers();
        clear(ratings);
        for (Rating r : controller.getRatings()) row(ratings, r.getReviewer().getName(), r.getReviewee().getName(), r.getScore() + " / 5", r.getReview());
        refreshing = false;
    }

    private void fillReviewers() {
        ExchangeSession s = (ExchangeSession) completed.getSelectedItem();
        fill(reviewer, s == null ? List.of() : List.of(s.getRequest().getSender(), s.getRequest().getReceiver()), false);
    }

    private static <T> void fill(JComboBox<T> box, List<T> items, boolean withAll) {
        Object old = box.getSelectedItem();
        box.removeAllItems();
        if (withAll) box.addItem(null);
        for (T item : items) box.addItem(item);
        if (old != null && items.contains(old)) box.setSelectedItem(old);
        else if (box.getItemCount() > 0) box.setSelectedIndex(0);
    }

    private User selectedUser() {
        int row = users.getSelectedRow();
        return row < 0 ? null : controller.getUsers().get(row);
    }

    private String rating(User u) {
        double avg = controller.getAverageRating(u);
        return avg == 0 ? "No ratings" : String.format("%.1f / 5", avg);
    }

    private static String names(List<Skill> list) {
        return String.join(", ", list.stream().map(Skill::getSkillName).toList());
    }

    private static String pair(ExchangeSession s) {
        return s.getRequest().getSender().getName() + " and " + s.getRequest().getReceiver().getName();
    }

    void message(String text) { JOptionPane.showMessageDialog(this, text, "Skill Exchange", JOptionPane.INFORMATION_MESSAGE); }

    // ---------- Building blocks ----------
    private void page(String title, String hint, JPanel form, JTable table) {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(MIST);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JLabel head = new JLabel("<html><span style='font-size:20px'><b>" + title + "</b></span><br>" + hint + "</html>");
        head.setFont(BODY);
        head.setForeground(INK);
        page.add(head, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        page.add(scroll);
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Color.WHITE);
        side.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        side.add(form, BorderLayout.NORTH);
        page.add(side, BorderLayout.EAST);
        content.add(page, title);
        JButton link = flat(title, INK);
        link.setHorizontalAlignment(SwingConstants.LEFT);
        link.addActionListener(e -> show(title));
        nav.add(link);
    }

    private void show(String title) {
        cards.show(content, title);
        for (Component c : nav.getComponents()) c.setBackground(((JButton) c).getText().equals(title) ? ACCENT : INK);
        refresh();
    }

    private static JPanel form(Object... parts) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.setOpaque(false);
        for (Object part : parts) {
            if (part instanceof String text) {
                JLabel l = new JLabel(text);
                l.setFont(BODY.deriveFont(Font.BOLD, 13f));
                l.setForeground(INK);
                p.add(l);
            } else {
                JComponent c = (JComponent) part;
                if (!(c instanceof JButton)) c.setPreferredSize(new Dimension(220, 32));
                p.add(c);
            }
        }
        return p;
    }

    private static JButton flat(String text, Color background) {
        JButton b = new JButton(text);
        b.setFont(BODY.deriveFont(Font.BOLD));
        b.setBackground(background);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false); // must come before setOpaque
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { b.setForeground(GOLD); }
            public void focusLost(java.awt.event.FocusEvent e) { b.setForeground(Color.WHITE); }
        });
        return b;
    }

    private static JButton button(String text, Runnable action) {
        JButton b = flat(text, ACCENT);
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(BODY);
        return f;
    }

    private static JComboBox<User> userBox(String emptyText) {
        JComboBox<User> box = new JComboBox<>();
        box.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                setText(v instanceof User u ? u.getName() : emptyText == null ? " " : emptyText);
                return this;
            }
        });
        return box;
    }

    private static JTable table(String... columns) {
        JTable t = new JTable(new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        t.setFont(BODY);
        t.setRowHeight(34);
        t.setShowVerticalLines(false);
        t.setGridColor(LINE);
        t.setSelectionBackground(new Color(0xCDEBE9));
        t.setSelectionForeground(INK);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(BODY.deriveFont(Font.BOLD));
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    private static void clear(JTable t) { ((DefaultTableModel) t.getModel()).setRowCount(0); }

    private static void row(JTable t, Object... values) { ((DefaultTableModel) t.getModel()).addRow(values); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SkillExchangeGUI().setVisible(true));
    }
}
