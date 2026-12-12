package group39.gui.facilities;

import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.FacilitiesOfficer;
import group39.model.FacilityIssue;
import group39.model.IssueStatus;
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

// Facilities Officer screen for tracking and updating all reported facility issues (update-only)
public class FacilityProblemPanel extends BaseCrudPanel {

    private final FacilitiesOfficer currentUser;
    private final FacilityIssueService service = new FacilityIssueService();

    public FacilityProblemPanel(FacilitiesOfficer user) {
        super(
                "Facility Problem Management",
                new String[]{
                    "Issue ID", "Reported By", "Location", "Category",
                    "Description", "Priority", "Status", "Reported Date",
                    "Updated By", "Updated Date", "Resolution Note"
                },
                false, true, false
        );
        this.currentUser = user;
        refresh();
    }

    @Override
    protected List<Object[]> loadRows(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Object[]> rows = new ArrayList<>();

        for (FacilityIssue issue : service.getAllIssues()) {
            boolean matches = kw.isEmpty()
                    || issue.getIssueId().toLowerCase().contains(kw)
                    || issue.getReportedBy().toLowerCase().contains(kw)
                    || issue.getLocation().toLowerCase().contains(kw)
                    || issue.getCategory().name().toLowerCase().contains(kw)
                    || issue.getDescription().toLowerCase().contains(kw)
                    || issue.getPriority().name().toLowerCase().contains(kw)
                    || issue.getStatus().name().toLowerCase().contains(kw)
                    || issue.getResolutionNote().toLowerCase().contains(kw);

            if (matches) {
                rows.add(new Object[]{
                    issue.getIssueId(),
                    issue.getReportedBy(),
                    issue.getLocation(),
                    issue.getCategory().name(),
                    issue.getDescription(),
                    issue.getPriority().name(),
                    issue.getStatus().name(),
                    issue.getReportedDate() == null ? "-" : DateUtil.formatDate(issue.getReportedDate()),
                    issue.getUpdatedBy().isEmpty() ? "-" : issue.getUpdatedBy(),
                    issue.getUpdatedDate() == null ? "-" : DateUtil.formatDate(issue.getUpdatedDate()),
                    issue.getResolutionNote().isEmpty() ? "-" : issue.getResolutionNote()
                });
            }
        }
        return rows;
    }

    // OOP: polymorphism - overrides BaseCrudPanel update hook to update status and resolution note
    @Override
    protected void onUpdate(String selectedId) {
        FacilityIssue existing = service.findById(selectedId);
        if (existing == null) {
            Dialogs.error(this, "Selected facility issue was not found.");
            return;
        }

        JComboBox<IssueStatus> statusBox = new JComboBox<>(IssueStatus.values());
        statusBox.setSelectedItem(existing.getStatus());
        JTextField noteField = new JTextField(existing.getResolutionNote(), 22);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Issue ID:"));
        form.add(new JLabel(existing.getIssueId()));
        form.add(new JLabel("Location:"));
        form.add(new JLabel(existing.getLocation()));
        form.add(new JLabel("Status:"));
        form.add(statusBox);
        form.add(new JLabel("Resolution Note:"));
        form.add(noteField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Update Issue Status (" + selectedId + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                String officerId = currentUser != null ? currentUser.getId() : "";
                service.updateIssueStatusByOfficer(
                        selectedId,
                        officerId,
                        (IssueStatus) statusBox.getSelectedItem(),
                        noteField.getText()
                );
                Dialogs.success(this, "Facility issue status updated.");
                refresh();
            } catch (IllegalArgumentException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }
}
