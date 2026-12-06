package group39.gui.attendance;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.AttendanceOfficer;
import group39.model.AttendanceRecord;
import group39.model.TrainingClass;
import group39.model.User;
import group39.service.AttendanceService;
import group39.service.ClassService;
import group39.service.RosterEntry;
import group39.service.UserService;
import group39.util.DateUtil;

/**
 * "Manage Class Attendance": pick a class that has taken place, see the registered students (active + PAID),
 * record their attendance (Add) or correct it (Update). Attendance cannot be deleted.
 */
// OOP: inheritance - table, search bar and Add/Update buttons come from BaseCrudPanel (C)
public class ManageAttendancePanel extends BaseCrudPanel {

    private static final String[] COLUMNS = {
        "Student ID", "Student Name", "Status", "Remarks", "Recorded By", "Recorded Date"
    };
    private static final int[] COLUMN_WIDTHS = {100, 160, 120, 200, 100, 120};
    static final String NOT_RECORDED = "NOT RECORDED";

    private final AttendanceOfficer officer;
    private final AttendanceService service = new AttendanceService();
    private final JComboBox<ComboOption> classCombo = new JComboBox<>();
    private final JTextArea infoLabel = new JTextArea(3, 1);
    private final JButton markAllButton = new JButton("Mark All Unrecorded as Present");
    /** Students currently shown in the table; Add/Update looks the selected student up by Student ID. */
    private final List<RosterEntry> shownRoster = new ArrayList<>();

    public ManageAttendancePanel(AttendanceOfficer officer) {
        super("Manage Class Attendance", COLUMNS, true, true, false);
        this.officer = officer;

        // Class selector: only classes whose attendance can be recorded
        for (TrainingClass trainingClass : service.getRecordableClasses()) {
            classCombo.addItem(new ComboOption(trainingClass.getClassId(),
                    AttendanceUi.classLabelWithRoom(trainingClass)));
        }
        classCombo.addActionListener(event -> refresh());
        markAllButton.addActionListener(event -> markAllPresent());

        JPanel classRow = new JPanel(new BorderLayout(6, 0));
        classRow.add(new JLabel("Class:"), BorderLayout.WEST);
        classRow.add(classCombo, BorderLayout.CENTER);
        getFilterBar().setLayout(new BorderLayout(0, 4));
        getFilterBar().add(classRow, BorderLayout.NORTH);
        getFilterBar().add(markAllButton, BorderLayout.SOUTH);

        // Class information under the table (wraps onto a new line when the window is narrow)
        infoLabel.setEditable(false);
        infoLabel.setLineWrap(true);
        infoLabel.setWrapStyleWord(true);
        infoLabel.setOpaque(false);
        getFooterBar().setLayout(new BorderLayout());
        getFooterBar().add(infoLabel);

        // Fixed column widths with a horizontal scroll bar
        getTable().setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            getTable().getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }

        AttendanceUi.applyStandardFont(this);
        refresh();   // last statement of the constructor (team agreement 17.3)
    }

    // OOP: polymorphism - BaseCrudPanel calls this override to fill the table
    @Override
    protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        shownRoster.clear();
        TrainingClass trainingClass = selectedClass();
        if (trainingClass == null) {
            infoLabel.setText("No classes available for attendance yet.");
            markAllButton.setEnabled(false);
            return rows;
        }
        try {
            List<RosterEntry> roster = service.getRoster(trainingClass.getClassId());
            int recordedCount = 0;
            for (RosterEntry entry : roster) {
                if (entry.isRecorded()) {
                    recordedCount++;
                }
            }
            infoLabel.setText("Instructor: " + instructorText(trainingClass)
                    + "   |   Discipline: " + trainingClass.getDiscipline()
                    + "   |   Room: " + trainingClass.getRoom()
                    + "   |   Registered: " + roster.size()
                    + "   |   Recorded: " + recordedCount);
            markAllButton.setEnabled(recordedCount < roster.size());

            String keywordLower = "";
            if (keyword != null) {
                keywordLower = keyword.trim().toLowerCase(Locale.ROOT);
            }
            for (RosterEntry entry : roster) {
                String status = statusText(entry);
                if (!keywordLower.isEmpty()
                        && !entry.getStudentId().toLowerCase(Locale.ROOT).contains(keywordLower)
                        && !entry.getStudentName().toLowerCase(Locale.ROOT).contains(keywordLower)
                        && !status.toLowerCase(Locale.ROOT).contains(keywordLower)) {
                    continue;
                }
                shownRoster.add(entry);
                rows.add(toRow(entry, status));
            }
            if (roster.isEmpty()) {
                infoLabel.setText(infoLabel.getText() + "   (no student with an active, paid booking)");
            }
        } catch (IllegalArgumentException ex) {
            markAllButton.setEnabled(false);
            infoLabel.setText("Unable to load attendance.");
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            markAllButton.setEnabled(false);
            infoLabel.setText("Unable to load attendance.");
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
        return rows;
    }

    /** Add = record the attendance of the selected student who has no record yet. */
    @Override
    protected void onAdd() {
        RosterEntry entry = selectedEntry();
        if (entry == null) {
            return;
        }
        if (entry.isRecorded()) {
            Dialogs.error(this, "Attendance for this student has already been recorded. Use Update instead.");
            return;
        }
        boolean saved = AttendanceFormDialog.open(this, selectedClass(), entry, officer.getId());
        if (saved) {
            Dialogs.success(this, "Attendance recorded successfully.");
            refresh();
        }
    }

    /** Update = correct an existing record (rule #20). */
    @Override
    protected void onUpdate(String selectedId) {
        RosterEntry entry = selectedEntry();
        if (entry == null) {
            return;
        }
        if (!entry.isRecorded()) {
            Dialogs.error(this, "Attendance for this student has not been recorded yet. Use Add instead.");
            return;
        }
        boolean saved = AttendanceFormDialog.open(this, selectedClass(), entry, officer.getId());
        if (saved) {
            Dialogs.success(this, "Attendance updated successfully.");
            refresh();
        }
    }

    /** Additional feature: record PRESENT for everyone who is still NOT RECORDED. */
    private void markAllPresent() {
        TrainingClass trainingClass = selectedClass();
        if (trainingClass == null) {
            return;
        }
        try {
            boolean allRecorded = true;
            for (RosterEntry entry : service.getRoster(trainingClass.getClassId())) {
                if (!entry.isRecorded()) {
                    allRecorded = false;
                    break;
                }
            }
            if (allRecorded) {
                Dialogs.error(this, "Every student in this class already has an attendance record.");
                return;
            }
            if (!Dialogs.confirm(this, "Mark every student without a record in " + trainingClass.getClassId()
                    + " as PRESENT?")) {
                return;
            }
            int count = service.markAllUnrecordedAsPresent(trainingClass.getClassId(), officer.getId());
            Dialogs.success(this, count + " student(s) marked as present.");
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
        refresh();
    }

    /** The class chosen in the combo box, or null when there is none. */
    private TrainingClass selectedClass() {
        String classId = ComboOption.selectedValue(classCombo);
        if (classId == null) {
            return null;
        }
        return new ClassService().findById(classId);
    }

    /** The roster entry of the selected table row; shows an error and returns null when there is none. */
    private RosterEntry selectedEntry() {
        if (selectedClass() == null) {
            Dialogs.error(this, "No classes available for attendance yet.");
            return null;
        }
        String studentId = getSelectedId();
        if (studentId == null) {
            Dialogs.error(this, "Please select a student first.");
            return null;
        }
        for (RosterEntry entry : shownRoster) {
            if (entry.getStudentId().equals(studentId)) {
                return entry;
            }
        }
        Dialogs.error(this, "The selected student is no longer on the list. Please refresh.");
        return null;
    }

    /** "INS001 - Kenji Tanaka", or only the ID when the instructor cannot be found. */
    private static String instructorText(TrainingClass trainingClass) {
        User instructor = new UserService().findById(trainingClass.getInstructorId());
        if (instructor == null) {
            return trainingClass.getInstructorId();
        }
        return AttendanceUi.userLabel(instructor);
    }

    /** The status name, or NOT RECORDED when the student has no record yet. */
    private static String statusText(RosterEntry entry) {
        if (entry.getRecord() == null) {
            return NOT_RECORDED;
        }
        return entry.getRecord().getStatus().name();
    }

    /** One table row; "-" is shown in the record columns when the student has no record yet. */
    private static Object[] toRow(RosterEntry entry, String status) {
        AttendanceRecord record = entry.getRecord();
        String remarks = "-";
        String recordedBy = "-";
        String recordedDate = "-";
        if (record != null) {
            remarks = AttendanceUi.orDash(record.getRemarks());
            recordedBy = record.getRecordedBy();
            recordedDate = DateUtil.formatDate(record.getRecordedDate());
        }
        return new Object[] {
            entry.getStudentId(),
            entry.getStudentName(),
            status,
            remarks,
            recordedBy,
            recordedDate
        };
    }
}
