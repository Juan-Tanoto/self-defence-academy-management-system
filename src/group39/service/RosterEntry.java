package group39.service;

import group39.model.AttendanceRecord;

/**
 * One student on the attendance list of a class (active and PAID booking), together with the
 * attendance record if it has already been recorded. Immutable (no setters).
 */
// OOP: composition - a RosterEntry HAS-A AttendanceRecord (or none yet)
public final class RosterEntry {

    private final String studentId;
    private final String studentName;
    private final String bookingId;
    private final AttendanceRecord record;   // null = not recorded yet

    public RosterEntry(String studentId, String studentName, String bookingId, AttendanceRecord record) {
        this.studentId = studentId;
        if (studentName == null) {
            this.studentName = "";
        } else {
            this.studentName = studentName;
        }
        this.bookingId = bookingId;
        this.record = record;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getBookingId() {
        return bookingId;
    }

    /** May be null when attendance has not been recorded yet. */
    public AttendanceRecord getRecord() {
        return record;
    }

    public boolean isRecorded() {
        return record != null;
    }
}
