/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.gui.instructor;

/**
 *
 * @author User
 */
import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.Discipline;
import group39.model.Instructor;
import group39.model.TrainingClass;
import group39.service.ClassService;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ManageClassSchedulePanel extends BaseCrudPanel {
    // OOP: association (external logged-in Instructor) and composition (owned ClassService)
    private final Instructor currentUser;
    private final ClassService classService = new ClassService();

    public ManageClassSchedulePanel(Instructor user) {
        super(
                "Manage Class Schedule",
                new String[]{"Class ID", "Class Name", "Discipline", "Date", "Start", "End", "Room", "Capacity", "Fee", "Status"},
                true, true, false
        );
        this.currentUser = user;
        // Adds custom Cancel Class action to the shared BaseCrudPanel footer bar
        JButton cancelButton = new JButton("Cancel Class");
        cancelButton.addActionListener(event -> onCancelClass());
        getFooterBar().add(cancelButton);

        refresh();
    }

    // OOP: polymorphism - loads and filters only the logged-in instructor's classes
    @Override
    protected List<Object[]> loadRows(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        String instructorId = currentUser != null ? currentUser.getId() : null;
        List<Object[]> rows = new ArrayList<>();

        for (TrainingClass tc : classService.getAllClasses()) {
            if (instructorId != null && !tc.getInstructorId().equalsIgnoreCase(instructorId)) {
                continue;
            }
            boolean matches = kw.isEmpty()
                    || tc.getClassId().toLowerCase().contains(kw)
                    || tc.getClassName().toLowerCase().contains(kw)
                    || tc.getDiscipline().name().toLowerCase().contains(kw)
                    || tc.getRoom().toLowerCase().contains(kw)
                    || tc.getDate().toString().contains(kw)
                    || tc.getStatus().name().toLowerCase().contains(kw);

            if (matches) {
                rows.add(new Object[]{
                    tc.getClassId(),
                    tc.getClassName(),
                    tc.getDiscipline().name(),
                    tc.getDate().toString(),
                    tc.getStartTime().toString(),
                    tc.getEndTime().toString(),
                    tc.getRoom(),
                    tc.getCapacity(),
                    String.format("%.2f", tc.getFee()),
                    tc.getStatus().name()
                });
            }
        }
        return rows;
    }

    @Override
    protected void onAdd() {
        JTextField nameField = new JTextField(18);
        JComboBox<Discipline> disciplineBox = new JComboBox<>(Discipline.values());
        JTextField dateField = new JTextField(LocalDate.now().plusDays(1).toString(), 18);
        JTextField startField = new JTextField("10:00", 18);
        JTextField endField = new JTextField("11:30", 18);
        JTextField roomField = new JTextField(18);
        JTextField capacityField = new JTextField("20", 18);
        JTextField feeField = new JTextField("50.00", 18);

        JPanel form = buildForm(nameField, disciplineBox, dateField, startField, endField, roomField, capacityField, feeField);
        int result = JOptionPane.showConfirmDialog(
                this, form, "Add Training Class",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                String instructorId = currentUser != null ? currentUser.getId() : "INS001";
                classService.addClass(
                        nameField.getText(),
                        (Discipline) disciplineBox.getSelectedItem(),
                        instructorId,
                        LocalDate.parse(dateField.getText().trim()),
                        LocalTime.parse(startField.getText().trim()),
                        LocalTime.parse(endField.getText().trim()),
                        roomField.getText(),
                        Integer.parseInt(capacityField.getText().trim()),
                        Double.parseDouble(feeField.getText().trim())
                );
                Dialogs.success(this, "Training class added.");
                refresh();
            } catch (DateTimeParseException ex) {
                Dialogs.error(this, "Invalid date or time format. Use YYYY-MM-DD and HH:MM.");
            } catch (NumberFormatException ex) {
                Dialogs.error(this, "Capacity must be a whole number and Fee must be a valid number.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }

    @Override
    protected void onUpdate(String selectedId) {
        TrainingClass existing = classService.findById(selectedId);
        if (existing == null) {
            Dialogs.error(this, "Selected class not found.");
            return;
        }

        JTextField nameField = new JTextField(existing.getClassName(), 18);
        JComboBox<Discipline> disciplineBox = new JComboBox<>(Discipline.values());
        disciplineBox.setSelectedItem(existing.getDiscipline());
        JTextField dateField = new JTextField(existing.getDate().toString(), 18);
        JTextField startField = new JTextField(existing.getStartTime().toString(), 18);
        JTextField endField = new JTextField(existing.getEndTime().toString(), 18);
        JTextField roomField = new JTextField(existing.getRoom(), 18);
        JTextField capacityField = new JTextField(String.valueOf(existing.getCapacity()), 18);
        JTextField feeField = new JTextField(String.valueOf(existing.getFee()), 18);

        JPanel form = buildForm(nameField, disciplineBox, dateField, startField, endField, roomField, capacityField, feeField);
        int result = JOptionPane.showConfirmDialog(
                this, form, "Update Class (" + selectedId + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            try {
                classService.updateClass(
                        selectedId,
                        nameField.getText(),
                        (Discipline) disciplineBox.getSelectedItem(),
                        existing.getInstructorId(),
                        LocalDate.parse(dateField.getText().trim()),
                        LocalTime.parse(startField.getText().trim()),
                        LocalTime.parse(endField.getText().trim()),
                        roomField.getText(),
                        Integer.parseInt(capacityField.getText().trim()),
                        Double.parseDouble(feeField.getText().trim())
                );
                Dialogs.success(this, "Training class updated.");
                refresh();
            } catch (DateTimeParseException ex) {
                Dialogs.error(this, "Invalid date or time format. Use YYYY-MM-DD and HH:MM.");
            } catch (NumberFormatException ex) {
                Dialogs.error(this, "Capacity must be a whole number and Fee must be a valid number.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }

    private void onCancelClass() {
        String id = getSelectedId();
        if (id == null) {
            Dialogs.error(this, "Please select a class first.");
            return;
        }
        if (Dialogs.confirm(this, "Cancel class " + id + "? Active bookings will also be cancelled.")) {
            try {
                classService.cancelClass(id);
                Dialogs.success(this, "Class " + id + " has been cancelled.");
                refresh();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        }
    }

    private static JPanel buildForm(JTextField nameField, JComboBox<Discipline> disciplineBox,
                                    JTextField dateField, JTextField startField, JTextField endField,
                                    JTextField roomField, JTextField capacityField, JTextField feeField) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Class Name:"));
        form.add(nameField);
        form.add(new JLabel("Discipline:"));
        form.add(disciplineBox);
        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);
        form.add(new JLabel("Start Time (HH:MM):"));
        form.add(startField);
        form.add(new JLabel("End Time (HH:MM):"));
        form.add(endField);
        form.add(new JLabel("Room:"));
        form.add(roomField);
        form.add(new JLabel("Capacity:"));
        form.add(capacityField);
        form.add(new JLabel("Fee (RM):"));
        form.add(feeField);
        return form;
    }
}
