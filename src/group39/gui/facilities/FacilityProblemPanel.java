/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.gui.facilities;

/**
 *
 * @author User
 */
import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.FacilitiesOfficer;
import group39.model.FacilityProblem;
import group39.model.ProblemStatus;
import group39.service.FacilityProblemService;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class FacilityProblemPanel extends BaseCrudPanel {

    private final FacilitiesOfficer currentUser;
    private final FacilityProblemService service = new FacilityProblemService();

    public FacilityProblemPanel(FacilitiesOfficer user) {
        super(
                "Facility Problem Management",
                new String[]{"Problem ID", "Facility", "Description", "Reported By", "Date", "Status"},
                true, true, true
        );
        this.currentUser = user;
        refresh();
    }

    @Override
    protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        for (FacilityProblem fp : service.search(keyword)) {
            rows.add(new Object[]{
                fp.getProblemId(),
                fp.getFacilityName(),
                fp.getDescription(),
                fp.getReportedBy(),
                fp.getReportedDate().toString(),
                fp.getStatus().name()
            });
        }
        return rows;
    }

    @Override
    protected void onAdd() {
        JTextField facilityField = new JTextField(20);
        JTextField descField = new JTextField(20);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Facility / Equipment:"));
        form.add(facilityField);
        form.add(new JLabel("Problem Description:"));
        form.add(descField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add Facility Problem",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                String reporter = currentUser != null ? currentUser.getId() : "UNKNOWN";
                service.addProblem(facilityField.getText(), descField.getText(), reporter);
                Dialogs.success(this, "Facility problem recorded.");
                refresh();
            } catch (IllegalArgumentException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }

    @Override
    protected void onUpdate(String selectedId) {
        FacilityProblem existing = service.findById(selectedId);
        if (existing == null) {
            Dialogs.error(this, "Selected record not found.");
            return;
        }

        JTextField facilityField = new JTextField(existing.getFacilityName(), 20);
        JTextField descField = new JTextField(existing.getDescription(), 20);
        JComboBox<ProblemStatus> statusBox = new JComboBox<>(ProblemStatus.values());
        statusBox.setSelectedItem(existing.getStatus());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Facility / Equipment:"));
        form.add(facilityField);
        form.add(new JLabel("Problem Description:"));
        form.add(descField);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Update Facility Problem (" + selectedId + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                service.updateProblem(
                        selectedId,
                        facilityField.getText(),
                        descField.getText(),
                        (ProblemStatus) statusBox.getSelectedItem()
                );
                Dialogs.success(this, "Facility problem updated.");
                refresh();
            } catch (IllegalArgumentException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }

    @Override
    protected void onDelete(String selectedId) {
        try {
            service.deleteProblem(selectedId);
            Dialogs.success(this, "Facility problem deleted.");
            refresh();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
