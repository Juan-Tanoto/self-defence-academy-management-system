package group39.gui.student;

import group39.gui.common.BaseDashboard;
import group39.model.Student;
import javax.swing.JTabbedPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;

public class StudentDashboard extends BaseDashboard {
    public StudentDashboard(Student user) {
        super(user);
        addMenuItem("Book Classes", () -> {
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Available classes", new AvailableClassesPanel(user));
            tabs.addTab("My bookings", new BookingsPanel(user));
            return wrap(tabs);
        });
        addMenuItem("Manage Payment", () -> new StudentPaymentsPanel(user));
        addMenuItem("Instructor Rating", () -> {
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Rate a class", new RateClassPanel(user));
            tabs.addTab("Instructor scores", new InstructorScoresPanel());
            return wrap(tabs);
        });
    }

    private JPanel wrap(JTabbedPane tabs) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(tabs);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() instanceof StudentTable table) table.reload();
        });
        return panel;
    }
}
