package group39.model;

import java.time.LocalDate;
import group39.util.DateUtil;
import group39.util.Validator;

/**
 * One line of attendance.txt: the attendance of one student in one class.
 * Columns: attendanceId|classId|studentId|status|recordedBy|recordedDate|remarks
 */
// OOP: inheritance - AttendanceRecord is a BaseRecord (inherits the id and the toFileLine() contract)
public class AttendanceRecord extends BaseRecord {

    public static final int COLUMN_COUNT = 7;
    public static final int MAX_REMARKS_LENGTH = 100;

    // OOP: encapsulation - all fields are private; classId and studentId never change after creation
    private final String classId;
    private final String studentId;
    private AttendanceStatus status;
    private String recordedBy;
    private LocalDate recordedDate;
    private String remarks;

    public AttendanceRecord(String id, String classId, String studentId, AttendanceStatus status,
                            String recordedBy, LocalDate recordedDate, String remarks) {
        super(requireId(id, "Attendance ID"));
        this.classId = requireId(classId, "Class ID");
        this.studentId = requireId(studentId, "Student ID");
        setStatus(status);
        setRecordedBy(recordedBy);
        setRecordedDate(recordedDate);
        setRemarks(remarks);
    }

    // ----- getters -----

    public String getAttendanceId() {
        return getId();
    }

    public String getClassId() {
        return classId;
    }

    public String getStudentId() {
        return studentId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    /** Returns an empty string when there are no remarks (never "-"). */
    public String getRemarks() {
        return remarks;
    }

    // ----- setters with validation -----

    public final void setStatus(AttendanceStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Attendance status is required.");
        }
        this.status = status;
    }

    public final void setRecordedBy(String recordedBy) {
        this.recordedBy = requireId(recordedBy, "Recorded by");
    }

    public final void setRecordedDate(LocalDate recordedDate) {
        if (recordedDate == null) {
            throw new IllegalArgumentException("Recorded date is required.");
        }
        this.recordedDate = recordedDate;
    }

    public final void setRemarks(String remarks) {
        String value = "";
        if (remarks != null) {
            value = remarks.trim();
        }
        if (value.equals("-")) {
            value = "";
        }
        if (value.indexOf('|') >= 0) {
            throw new IllegalArgumentException("Remarks must not contain the '|' character.");
        }
        if (value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException("Remarks must be on one line.");
        }
        if (value.length() > MAX_REMARKS_LENGTH) {
            throw new IllegalArgumentException("Remarks must be at most " + MAX_REMARKS_LENGTH + " characters.");
        }
        this.remarks = value;
    }

    // ----- file conversion -----

    // OOP: polymorphism - overrides the abstract toFileLine() declared in BaseRecord
    @Override
    public String toFileLine() {
        String remarksText = remarks;
        if (remarksText.isEmpty()) {
            remarksText = "-";
        }
        return String.join("|", getId(), classId, studentId, status.name(), recordedBy,
                DateUtil.formatDate(recordedDate), remarksText);
    }

    /** Turns one line of attendance.txt back into an AttendanceRecord. */
    public static AttendanceRecord fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Line is empty.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != COLUMN_COUNT) {
            throw new IllegalArgumentException("Expected " + COLUMN_COUNT + " columns but found " + parts.length + ".");
        }
        AttendanceStatus status;
        try {
            status = AttendanceStatus.valueOf(parts[3].trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown attendance status: " + parts[3].trim());
        }
        return new AttendanceRecord(parts[0].trim(), parts[1].trim(), parts[2].trim(), status, parts[4].trim(),
                DateUtil.parseDate(parts[5].trim()), parts[6].trim());
    }

    // ----- helpers -----

    /** Validator (D) already rejects empty text, '|' and line breaks. "-" is refused because files use it for "empty". */
    private static String requireId(String value, String label) {
        String text = Validator.requireText(label, value, 1, 50);
        if (text.equals("-")) {
            throw new IllegalArgumentException(label + " must be a valid ID.");
        }
        return text;
    }
}
