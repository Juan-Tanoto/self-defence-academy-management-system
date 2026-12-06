package group39.gui.attendance;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import group39.gui.common.Dialogs;
import group39.model.AttendanceRecord;
import group39.model.AttendanceStatus;
import group39.model.TrainingClass;
import group39.service.AttendanceService;
import group39.service.RosterEntry;

/**
 * Modal form used by Manage Class Attendance for both Add (record) and Update (correct).
 * The student and class are read-only; only status and remarks can be edited.
 * The dialog stays open when saving fails, so the officer can fix the input.
 */
public final class AttendanceFormDialog extends JDialog {

    private static final Font FONT = new Font("SansSerif", Font.PLAIN, 14);

    private final JComboBox<AttendanceStatus> statusCombo = new JComboBox<>(AttendanceStatus.values());
    private final JTextArea remarksArea = new JTextArea(4, 30);
    private final JLabel counterLabel = new JLabel();
    private final TrainingClass trainingClass;
    private final RosterEntry student;
    private final String officerId;
    private boolean saved;

    private AttendanceFormDialog(Window owner, TrainingClass trainingClass, RosterEntry student, String officerId) {
        super(owner, titleFor(student), ModalityType.APPLICATION_MODAL);
        this.trainingClass = trainingClass;
        this.student = student;
        this.officerId = officerId;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Start values: PRESENT for a new record, the saved values for an update
        AttendanceRecord existing = student.getRecord();
        if (existing == null) {
            statusCombo.setSelectedItem(AttendanceStatus.PRESENT);
        } else {
            statusCombo.setSelectedItem(existing.getStatus());
            remarksArea.setText(existing.getRemarks());
        }
        remarksArea.setLineWrap(true);
        remarksArea.setWrapStyleWord(true);
        remarksArea.setFont(FONT);
        // Anonymous class: Swing calls these three methods whenever the remarks text changes
        remarksArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateCounter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateCounter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateCounter();
            }
        });
        updateCounter();

        // Form fields
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.anchor = GridBagConstraints.WEST;
        String studentText = student.getStudentId() + AttendanceUi.SEP + student.getStudentName();
        addRow(form, constraints, 0, "Class:", new JLabel(AttendanceUi.classLabel(trainingClass)));
        addRow(form, constraints, 1, "Student:", new JLabel(studentText));
        addRow(form, constraints, 2, "Status:", statusCombo);
        addRow(form, constraints, 3, "Remarks (optional):", new JScrollPane(remarksArea));
        constraints.gridx = 1;
        constraints.gridy = 4;
        form.add(counterLabel, constraints);

        // Buttons
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(event -> onSave());
        cancelButton.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);
        AttendanceUi.applyStandardFont(this);
        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Shows the dialog and waits until it is closed.
     *
     * @return true when the attendance was saved successfully
     */
    public static boolean open(Component parent, TrainingClass trainingClass, RosterEntry student, String officerId) {
        Window owner = null;
        if (parent != null) {
            owner = SwingUtilities.getWindowAncestor(parent);
        }
        AttendanceFormDialog dialog = new AttendanceFormDialog(owner, trainingClass, student, officerId);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private void onSave() {
        String remarks = remarksArea.getText().trim();
        AttendanceStatus status = (AttendanceStatus) statusCombo.getSelectedItem();
        if (status == null) {
            Dialogs.error(this, "Attendance status is required.");
            return;
        }
        try {
            AttendanceService service = new AttendanceService();
            if (student.isRecorded()) {
                service.update(student.getRecord().getAttendanceId(), status, remarks, officerId);
            } else {
                service.record(trainingClass.getClassId(), student.getStudentId(), status, remarks, officerId);
            }
            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void updateCounter() {
        counterLabel.setText(remarksArea.getText().trim().length() + " / " + AttendanceService.MAX_REMARKS_LENGTH
                + " characters");
    }

    private static String titleFor(RosterEntry student) {
        if (student.isRecorded()) {
            return "Update Attendance";
        }
        return "Record Attendance";
    }

    /** One form row: the label in column 0 and the input in column 1. */
    private static void addRow(JPanel form, GridBagConstraints constraints, int row, String label, Component field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(FONT);
        form.add(labelComponent, constraints);
        constraints.gridx = 1;
        constraints.anchor = GridBagConstraints.WEST;
        field.setFont(FONT);
        form.add(field, constraints);
    }
}
