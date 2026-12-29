package youth;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private final PlatformManager pm;
    private User user;
    private SearchFilter filter = new SearchFilter("", "", "", "", "");

    public MainFrame(PlatformManager pm) {
        super("Youth Internship and Opportunity Discovery Platform");
        this.pm = pm;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        refresh();
    }

    // ---------- screens ----------
    private void refresh() {
        int tab = getContentPane().getComponentCount() > 0 && getContentPane().getComponent(0) instanceof JTabbedPane t ? t.getSelectedIndex() : 0;
        getContentPane().removeAll();
        if (user == null) add(loginScreen(), BorderLayout.CENTER);
        else {
            JTabbedPane tabs = new JTabbedPane();
            if (user instanceof Applicant a) applicantTabs(tabs, a); else organizationTabs(tabs, (Organization) user);
            tabs.setSelectedIndex(Math.max(0, tab));
            add(tabs, BorderLayout.CENTER);
            add(button(user.getFullName() + ": Log out", () -> { user = null; refresh(); }), BorderLayout.SOUTH);
        }
        revalidate();
        repaint();
    }

    private JPanel loginScreen() {
        JTextField email = new JTextField(22);
        JPasswordField pass = new JPasswordField(22);
        JPanel p = new JPanel(new GridBagLayout()), box = new JPanel(new GridLayout(0, 1, 4, 4));
        box.add(new JLabel("Email")); box.add(email);
        box.add(new JLabel("Password")); box.add(pass);
        box.add(button("Log in", () -> { user = pm.login(email.getText(), new String(pass.getPassword())); refresh(); }));
        box.add(button("Register", () -> {
            JTextField name = new JTextField(), mail = new JTextField();
            JPasswordField pw = new JPasswordField();
            JCheckBox org = new JCheckBox("I am an organization");
            Object[] form = {"Name", name, "Email", mail, "Password (8+ characters)", pw, org};
            if (JOptionPane.showConfirmDialog(this, form, "Register", JOptionPane.OK_CANCEL_OPTION) != 0) return;
            user = pm.register(org.isSelected(), name.getText(), mail.getText(), new String(pw.getPassword()));
            refresh();
        }));
        p.add(box);
        return p;
    }

    private void applicantTabs(JTabbedPane tabs, Applicant a) {
        List<Opportunity> found = pm.search(filter);
        JTable t = opportunityTable(found);
        JPanel search = panel(t,
            button("Search / filter", () -> {
                String[] v = form("Search (leave blank for any)", new String[]{"Keyword", "Type", "Field", "Location", "Skill"},
                    filter.keyword(), filter.type(), filter.field(), filter.location(), filter.skill());
                if (v == null) return;
                filter = new SearchFilter(v[0], v[1], v[2], v[3], v[4]);
                refresh();
                if (pm.search(filter).isEmpty()) show("No results. Try different filters.");
            }),
            button("Details", () -> show(found.get(row(t)).getDetails())),
            button("Save", () -> { a.saveOpportunity(found.get(row(t)).getId()); pm.save(); refresh(); }),
            button("Apply", () -> apply(a, found.get(row(t)))),
            button("AI recommend", () -> background(() -> pm.recommend(a), r -> {
                StringBuilder s = new StringBuilder(r.note() + "\n\n");
                r.items().forEach(o -> s.append("• ").append(o.getTitle()).append(" (").append(o.getType()).append(")\n"));
                show(r.items().isEmpty() ? s + "No matches. Add skills to your profile." : s.toString());
            })));
        tabs.add("Opportunities", search);

        List<Opportunity> saved = a.getSaved().stream().map(pm::opportunity).toList();
        JTable st = opportunityTable(saved);
        tabs.add("Saved", panel(st,
            button("Details", () -> show(saved.get(row(st)).getDetails())),
            button("Apply", () -> apply(a, saved.get(row(st)))),
            button("Remove", () -> { a.removeSaved(saved.get(row(st)).getId()); pm.save(); refresh(); })));

        List<Application> mine = pm.data.applications.stream().filter(x -> x.getApplicantId().equals(a.getUserId())).toList();
        JTable at = table(new String[]{"Opportunity", "Submitted", "Status"}, mine.stream().map(x ->
            new Object[]{pm.opportunity(x.getOpportunityId()).getTitle(), x.getSubmittedOn(), x.getStatus()}).toList());
        tabs.add("My applications", panel(at, button("Withdraw", () -> {
            Application x = mine.get(row(at));
            if (confirm("Withdraw this application?")) { pm.changeStatus(x, ApplicationStatus.WITHDRAWN); refresh(); }
        })));

        JTextField name = new JTextField(a.getFullName()), edu = new JTextField(a.getEducation()),
            skills = new JTextField(String.join(", ", a.getSkills()));
        JTextArea cv = new JTextArea(a.getCvText(), 8, 40);
        cv.setLineWrap(true); cv.setWrapStyleWord(true);
        tabs.add("Profile", profile(new Object[]{"Name", name, "Education", edu, "Skills (comma-separated)", skills, "CV description", new JScrollPane(cv)},
            button("Save profile", () -> { a.setFullName(name.getText()); a.updateProfile(edu.getText(), skills.getText(), cv.getText()); pm.save(); show("Saved."); }),
            button("Improve CV with AI", () -> background(() -> pm.improveCv(cv.getText()), better -> {
                if (confirm(better + "\n\nUse this text? (Save profile afterwards)")) cv.setText(better);
            }))));
    }

    private void organizationTabs(JTabbedPane tabs, Organization org) {
        List<Opportunity> mine = pm.opportunities().stream().filter(o -> o.getOrganizationId().equals(org.getUserId())).toList();
        JTable t = opportunityTable(mine);
        tabs.add("My opportunities", panel(t,
            button("Publish", () -> {
                String[] types = {"Internship", "Volunteering", "Entry-level job"};
                int i = JOptionPane.showOptionDialog(this, "Type?", "Publish", 0, 3, null, types, types[0]);
                if (i < 0) return;
                edit(org, i == 0 ? new Internship() : i == 1 ? new VolunteeringOpportunity() : new EntryLevelJob(), true);
            }),
            button("Edit", () -> edit(org, mine.get(row(t)), false)),
            button("Close", () -> { Opportunity o = mine.get(row(t)); if (confirm("Close it?")) { o.close(); pm.save(); refresh(); } })));

        Set<String> ids = new HashSet<>();
        mine.forEach(o -> ids.add(o.getId()));
        List<Application> apps = pm.data.applications.stream().filter(x -> ids.contains(x.getOpportunityId())).toList();
        JTable at = table(new String[]{"Opportunity", "Applicant", "Submitted", "Status"}, apps.stream().map(x -> new Object[]{
            pm.opportunity(x.getOpportunityId()).getTitle(), pm.user(x.getApplicantId()).getFullName(), x.getSubmittedOn(), x.getStatus()}).toList());
        tabs.add("Applications", panel(at,
            button("View", () -> {
                Application x = apps.get(row(at));
                Applicant p = (Applicant) pm.user(x.getApplicantId());
                show(p.getFullName() + " <" + p.getEmail() + ">\n" + p.getEducation() + "\nSkills: " + p.getSkills()
                    + "\n\nCV: " + p.getCvText() + "\n\nCover note: " + x.getCoverNote());
            }),
            button("Update status", () -> {
                Application x = apps.get(row(at));
                Object[] choices = {ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SHORTLISTED, ApplicationStatus.ACCEPTED, ApplicationStatus.REJECTED};
                Object s = JOptionPane.showInputDialog(this, "New status", "Status", 3, null, choices, choices[0]);
                if (s != null) { pm.changeStatus(x, (ApplicationStatus) s); refresh(); }
            })));

        JTextField name = new JTextField(org.getFullName()), sector = new JTextField(org.getSector()), about = new JTextField(org.getDescription());
        tabs.add("Profile", profile(new Object[]{"Name", name, "Sector", sector, "Description", about},
            button("Save profile", () -> { org.setFullName(name.getText()); org.updateProfile(sector.getText(), about.getText()); pm.save(); show("Saved."); })));
    }

    // ---------- helpers ----------
    private void apply(Applicant a, Opportunity o) {
        String note = JOptionPane.showInputDialog(this, "Cover note for " + o.getTitle());
        if (note != null) { pm.submitApplication(a, o, note); refresh(); show("Application submitted."); }
    }
    private void edit(Organization org, Opportunity o, boolean isNew) {
        String[] x = o.extraLabels();
        String[] labels = {"Title", "Description", "Field", "Location", "Skills (comma-separated)", "Deadline (YYYY-MM-DD)", x[0], x[1]};
        String[] now = isNew ? new String[]{"", "", "", "", "", "", "", ""} : new String[]{o.getTitle(), o.getDescription(), o.getField(),
            o.getLocation(), String.join(", ", o.getSkills()), o.getDeadline(), o.extraValues()[0], o.extraValues()[1]};
        String[] v = form("Opportunity", labels, now);
        while (v != null) { // ask again after invalid input
            try {
                String[] common = Arrays.copyOf(v, 6);
                if (isNew) pm.publish(org, o, common, v[6], v[7]);
                else { o.setExtra(v[6], v[7]); o.update(org.getUserId(), common); pm.save(); }
                refresh();
                return;
            } catch (RuntimeException e) {
                show(e instanceof NumberFormatException ? "Enter a whole number for " + x[0] : e.getMessage());
                v = form("Opportunity", labels, v);
            }
        }
    }
    private String[] form(String title, String[] labels, String... values) {
        Object[] parts = new Object[labels.length * 2];
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) { parts[2 * i] = labels[i]; parts[2 * i + 1] = fields[i] = new JTextField(values[i], 30); }
        if (JOptionPane.showConfirmDialog(this, parts, title, JOptionPane.OK_CANCEL_OPTION) != 0) return null;
        return Arrays.stream(fields).map(JTextField::getText).toArray(String[]::new);
    }
    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> { try { action.run(); } catch (RuntimeException ex) { show(ex.getMessage()); } });
        return b;
    }
    private JTable table(String[] columns, List<Object[]> rows) {
        DefaultTableModel m = new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        rows.forEach(m::addRow);
        JTable t = new JTable(m);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }
    private JTable opportunityTable(List<Opportunity> list) {
        return table(new String[]{"Title", "Type", "Field", "Location", "Deadline", "Open"}, list.stream().map(o ->
            new Object[]{o.getTitle(), o.getType(), o.getField(), o.getLocation(), o.getDeadline(), o.isAvailable() ? "Yes" : "No"}).toList());
    }
    private int row(JTable t) {
        if (t.getSelectedRow() < 0) throw new IllegalStateException("Select a row first.");
        return t.getSelectedRow();
    }
    private JPanel panel(JTable t, JButton... buttons) {
        JPanel p = new JPanel(new BorderLayout()), bar = new JPanel();
        for (JButton b : buttons) bar.add(b);
        p.add(new JScrollPane(t)); p.add(bar, BorderLayout.SOUTH);
        return p;
    }
    private JPanel profile(Object[] items, JButton... buttons) {
        JPanel p = new JPanel(new BorderLayout()), fields = new JPanel(), bar = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        for (Object o : items) {
            JComponent c = o instanceof JComponent j ? j : new JLabel(o.toString());
            c.setAlignmentX(LEFT_ALIGNMENT);
            if (c instanceof JTextField f) f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            fields.add(c);
        }
        for (JButton b : buttons) bar.add(b);
        p.add(fields); p.add(bar, BorderLayout.SOUTH);
        return p;
    }
    private <T> void background(Callable<T> job, Consumer<T> done) { // keeps the window responsive
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception { return job.call(); }
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try { done.accept(get()); } catch (Exception e) { show(e.getMessage()); }
            }
        }.execute();
    }
    private void show(String message) {
        JTextArea a = new JTextArea(message, 12, 45);
        a.setEditable(false); a.setLineWrap(true); a.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(a));
    }
    private boolean confirm(String q) {
        JTextArea a = new JTextArea(q, 8, 45);
        a.setEditable(false); a.setLineWrap(true); a.setWrapStyleWord(true);
        return JOptionPane.showConfirmDialog(this, new JScrollPane(a), "Confirm", JOptionPane.YES_NO_OPTION) == 0;
    }
}
