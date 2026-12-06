package group39.model;

/**
 * Attendance result of one student in one class. Stored in attendance.txt exactly as the constant name.
 */
public enum AttendanceStatus {
    PRESENT,
    ABSENT,
    LATE;

    /** PRESENT and LATE count as "attended" (used by reports and by A's rating rule #21). */
    public boolean isAttended() {
        return this == PRESENT || this == LATE;
    }
}
