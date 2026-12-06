package group39.gui.attendance;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.AttendanceRecord;
import group39.model.Discipline;
import group39.model.Role;
import group39.model.TrainingClass;
import group39.model.User;
import group39.service.AttendanceFilter;
import group39.service.AttendanceRow;
import group39.service.AttendanceService;
import group39.service.ClassService;
import group39.service.UserService;
import group39.util.DateUtil;

/**
 * "Attendance Records": view and search all attendance records by student, class, instructor, discipline
 * and class date range (plus a free keyword). Read-only.
 */
// OOP: inheritance - read-only use of BaseCrudPanel (canAdd = canUpdate = canDelete = false)
public class AttendanceRecordsPanel extends BaseCrudPanel {

    private static final String[] COLUMNS = {
        "Attendance ID", "Class ID", "Class Name", "Discipline", "Instructor", "Class Date",
        "Student ID", "Student Name", "Status", "Recorded By", "Recorded Date", "Remarks"
    };

    private final AttendanceService service = new AttendanceService();
    private final JComboBox<ComboOption> studentCombo = new JComboBox<>();
    private final JComboBox<ComboOption> classCombo = new JComboBox<>();
    private final JComboBox<ComboOption> instructorCombo = new JComboBox<>();
    private final JComboBox<ComboOption> disciplineCombo = new JComboBox<>();
    private final JTextField fromField = new JTextField(9);
    private final JTextField toField = new JTextField(9);
    private final JLabel countLabel = new JLabel(" ");

    public AttendanceRecordsPanel() {
        super("Attendance Records", COLUMNS, false, false, false);
        fillCombos();

        // Filters: 3 rows x 2 columns
        JPanel filters = new JPanel(new GridLayout(3, 2, 8, 4));
        addFilter(filters, "Student:", studentCombo);
        addFilter(filters, "Class:", classCombo);
        addFilter(filters, "Instructor:", instructorCombo);
        addFilter(filters, "Discipline:", disciplineCombo);
        addFilter(filters, "From (yyyy-MM-dd):", fromField);
        addFilter(filters, "To (yyyy-MM-dd):", toField);
        getFilterBar().setLayout(new BorderLayout());
        getFilterBar().add(filters, BorderLayout.CENTER);
        getFooterBar().add(countLabel);

        // Fixed column widths with a horizontal scroll bar
        getTable().setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < COLUMNS.length; i++) {
            getTable().getColumnModel().getColumn(i).setPreferredWidth(130);
        }

        AttendanceUi.applyStandardFont(this);
        refresh();   // last statement of the constructor (team agreement 17.3)
    }

    // OOP: polymorphism - BaseCrudPanel calls this override to fill the table
    @Override
    protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        try {
            LocalDate from = AttendanceUi.parseOptionalDate(fromField.getText(), "From");
            LocalDate to = AttendanceUi.parseOptionalDate(toField.getText(), "To");
            AttendanceUi.checkRange(from, to);

            AttendanceFilter filter = new AttendanceFilter();
            filter.setStudentId(ComboOption.selectedValue(studentCombo));
            filter.setClassId(ComboOption.selectedValue(classCombo));
            filter.setInstructorId(ComboOption.selectedValue(instructorCombo));
            String discipline = ComboOption.selectedValue(disciplineCombo);
            if (discipline != null) {
                filter.setDiscipline(Discipline.valueOf(discipline));
            }
            filter.setFrom(from);
            filter.setTo(to);
            filter.setKeyword(keyword);

            for (AttendanceRow row : service.search(filter)) {
                rows.add(toRow(row));
            }
            countLabel.setText(rows.size() + " record(s) found.");
        } catch (IllegalArgumentException ex) {
            countLabel.setText(" ");
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            countLabel.setText(" ");
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
        return rows;
    }

    @Override
    protected void onReset() {
        studentCombo.setSelectedIndex(0);
        classCombo.setSelectedIndex(0);
        instructorCombo.setSelectedIndex(0);
        disciplineCombo.setSelectedIndex(0);
        fromField.setText("");
        toField.setText("");
    }

    private void fillCombos() {
        UserService userService = new UserService();
        studentCombo.addItem(ComboOption.all());
        // INACTIVE students are kept so their history can still be searched (rule #3)
        for (User student : userService.findByRole(Role.STUDENT)) {
            studentCombo.addItem(new ComboOption(student.getId(), AttendanceUi.userLabel(student)));
        }
        instructorCombo.addItem(ComboOption.all());
        for (User instructor : userService.findByRole(Role.INSTRUCTOR)) {
            instructorCombo.addItem(new ComboOption(instructor.getId(), AttendanceUi.userLabel(instructor)));
        }
        classCombo.addItem(ComboOption.all());
        for (TrainingClass trainingClass : new ClassService().getAllClasses()) {
            classCombo.addItem(new ComboOption(trainingClass.getClassId(), AttendanceUi.classLabel(trainingClass)));
        }
        disciplineCombo.addItem(ComboOption.all());
        for (Discipline discipline : Discipline.values()) {
            disciplineCombo.addItem(new ComboOption(discipline.name(), discipline.name()));
        }
    }

    /** One filter = a label on the left and the input on the right. */
    private static void addFilter(JPanel panel, String label, JComponent field) {
        JPanel pair = new JPanel(new BorderLayout(6, 0));
        pair.add(new JLabel(label), BorderLayout.WEST);
        pair.add(field, BorderLayout.CENTER);
        panel.add(pair);
    }

    /** One table row; "-" is shown when the class no longer exists. */
    private static Object[] toRow(AttendanceRow row) {
        AttendanceRecord record = row.getRecord();
        String disciplineText = "-";
        if (row.getDiscipline() != null) {
            disciplineText = row.getDiscipline().name();
        }
        String classDateText = "-";
        if (row.getClassDate() != null) {
            classDateText = DateUtil.formatDate(row.getClassDate());
        }
        return new Object[] {
            record.getAttendanceId(),
            record.getClassId(),
            AttendanceUi.orDash(row.getClassName()),
            disciplineText,
            AttendanceUi.orDash(row.getInstructorName()),
            classDateText,
            record.getStudentId(),
            row.getStudentName(),
            record.getStatus().name(),
            record.getRecordedBy(),
            DateUtil.formatDate(record.getRecordedDate()),
            AttendanceUi.orDash(record.getRemarks())
        };
    }
}
