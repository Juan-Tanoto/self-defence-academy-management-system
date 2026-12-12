package group39.gui.instructor;

import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.FacilityIssue;
import group39.model.Instructor;
import group39.model.IssueCategory;
import group39.model.IssuePriority;
import group39.service.FacilityIssueService;
import group39.util.DateUtil;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// Instructor screen for reporting, editing, and deleting own OPEN facility issues
public class IssueFacilityProblemPanel extends BaseCrudPanel {

    private final Instructor currentUser;
    private final FacilityIssueService service = new FacilityIssueService();

    public IssueFacilityProblemPanel(Instructor user) {
        super(
                "Issue Facility Problem",
                new String[]{
                    "Issue ID", "Location", "Category", "Description",
                    "Priority", "Status", "Reported Date", "Resolution Note"
                },
                true, true, true
        );
        this.currentUser = user;
        refresh();
    }

    // OOP: polymorphism - displays only issues reported by the logged-in instructor
    @Override
    protected List<Object[]> loadRows(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        String instructorId = currentUser != null ? currentUser.getId() : "";
        List<Object[]> rows = new ArrayList<>();

        for (FacilityIssue issue : service.getIssuesByReporter(instructorId)) {
            boolean matches = kw.isEmpty()
                    || issue.getIssueId().toLowerCase().contains(kw)
                    || issue.getLocation().toLowerCase().contains(kw)
                    || issue.getCategory().name().toLowerCase().contains(kw)
                    || issue.getDescription().toLowerCase().contains(kw)
                    || issue.getPriority().name().toLowerCase().contains(kw)
                    || issue.getStatus().name().toLowerCase().contains(kw)
                    || issue.getResolutionNote().toLowerCase().contains(kw);

            if (matches) {
                rows.add(new Object[]{
                    issue.getIssueId(),
                    issue.getLocation(),
                    issue.getCategory().name(),
                    issue.getDescription(),
                    issue.getPriority().name(),
                    issue.getStatus().name(),
                    issue.getReportedDate() == null ? "-" : DateUtil.formatDate(issue.getReportedDate()),
                    issue.getResolutionNote().isEmpty() ? "-" : issue.getResolutionNote()
                });
            }
        }
        return rows;
    }

    @Override
    protected void onAdd() {
        JTextField locationField = new JTextField(20);
        JComboBox<IssueCategory> categoryBox = new JComboBox<>(IssueCategory.values());
        JComboBox<IssuePriority> priorityBox = new JComboBox<>(IssuePriority.values());
        JTextField descField = new JTextField(20);

        JPanel form = buildForm(locationField, categoryBox, priorityBox, descField);
        int result = JOptionPane.showConfirmDialog(
                this, form, "Report Facility Issue",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                String instructorId = currentUser != null ? currentUser.getId() : "";
                service.reportIssue(
                        instructorId,
                        locationField.getText(),
                        (IssueCategory) categoryBox.getSelectedItem(),
                        descField.getText(),
                        (IssuePriority) priorityBox.getSelectedItem()
                );
                Dialogs.success(this, "Facility issue reported.");
                refresh();
            } catch (IllegalArgumentException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }

    @Override
    protected void onUpdate(String selectedId) {
        FacilityIssue existing = service.findById(selectedId);
        if (existing == null) {
            Dialogs.error(this, "Selected facility issue was not found.");
            return;
        }

        JTextField locationField = new JTextField(existing.getLocation(), 20);
        JComboBox<IssueCategory> categoryBox = new JComboBox<>(IssueCategory.values());
        categoryBox.setSelectedItem(existing.getCategory());
        JComboBox<IssuePriority> priorityBox = new JComboBox<>(IssuePriority.values());
        priorityBox.setSelectedItem(existing.getPriority());
        JTextField descField = new JTextField(existing.getDescription(), 20);

        JPanel form = buildForm(locationField, categoryBox, priorityBox, descField);
        int result = JOptionPane.showConfirmDialog(
                this, form, "Update Reported Issue (" + selectedId + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                String instructorId = currentUser != null ? currentUser.getId() : "";
                service.updateIssueByInstructor(
                        selectedId,
                        instructorId,
                        locationField.getText(),
                        (IssueCategory) categoryBox.getSelectedItem(),
                        descField.getText(),
                        (IssuePriority) priorityBox.getSelectedItem()
                );
                Dialogs.success(this, "Facility issue updated.");
                refresh();
            } catch (IllegalArgumentException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }

    @Override
    protected void onDelete(String selectedId) {
        try {
            String instructorId = currentUser != null ? currentUser.getId() : "";
            service.deleteIssueByInstructor(selectedId, instructorId);
            Dialogs.success(this, "Facility issue deleted.");
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private static JPanel buildForm(JTextField locationField, JComboBox<IssueCategory> categoryBox,
                                    JComboBox<IssuePriority> priorityBox, JTextField descField) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Location:"));
        form.add(locationField);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Priority:"));
        form.add(priorityBox);
        form.add(new JLabel("Description:"));
        form.add(descField);
        return form;
    }
}