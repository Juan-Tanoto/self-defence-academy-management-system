package group39.gui.attendance;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * "Attendance Report": a container with two tabs. Each tab is its own read-only BaseCrudPanel
 * (through AbstractSummaryPanel), so this class only holds the JTabbedPane.
 */
public class AttendanceReportPanel extends JPanel {

    public AttendanceReportPanel() {
        super(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));
        // OOP: polymorphism - both tabs are used through the same AbstractSummaryPanel type
        AbstractSummaryPanel byStudent = new StudentSummaryPanel();
        AbstractSummaryPanel byClass = new ClassSummaryPanel();
        tabs.addTab("By Student", byStudent);
        tabs.addTab("By Class", byClass);
        add(tabs, BorderLayout.CENTER);
    }
}
