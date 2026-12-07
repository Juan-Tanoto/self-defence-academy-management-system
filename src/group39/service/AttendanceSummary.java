package group39.service;

import java.time.LocalDate;

/**
 * One row of the Attendance Report, either per student or per class. Immutable (no setters).
 * attended = present + late; recorded = present + late + absent; rate = attended / recorded * 100.
 */
public final class AttendanceSummary {

    private final String id;
    private final String name;
    private final LocalDate classDate;      // class summaries only
    private final String instructorName;    // class summaries only
    private final boolean classSummary;     // true = one class, false = one student
    private final int registered;           // class summaries only; 0 for student summaries
    private final int notRecorded;          // class summaries only
    private final int present;
    private final int late;
    private final int absent;

    private AttendanceSummary(boolean classSummary, String id, String name, LocalDate classDate, String instructorName,
                              int registered, int notRecorded, int present, int late, int absent) {
        this.classSummary = classSummary;
        this.id = id;
        if (name == null) {
            this.name = "";
        } else {
            this.name = name;
        }
        this.classDate = classDate;
        if (instructorName == null) {
            this.instructorName = "";
        } else {
            this.instructorName = instructorName;
        }
        this.registered = registered;
        this.notRecorded = notRecorded;
        this.present = present;
        this.late = late;
        this.absent = absent;
    }

    /** Creates the summary of one student. */
    public static AttendanceSummary forStudent(String studentId, String studentName, int present, int late, int absent) {
        return new AttendanceSummary(false, studentId, studentName, null, "", 0, 0, present, late, absent);
    }

    /** Creates the summary of one class. */
    public static AttendanceSummary forClass(String classId, String className, LocalDate classDate, String instructorName,
                                             int registered, int notRecorded, int present, int late, int absent) {
        return new AttendanceSummary(true, classId, className, classDate, instructorName,
                registered, notRecorded, present, late, absent);
    }

    /** Student ID or class ID. */
    public String getId() {
        return id;
    }

    /** Student name or class name. */
    public String getName() {
        return name;
    }

    public LocalDate getClassDate() {
        return classDate;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public boolean isClassSummary() {
        return classSummary;
    }

    /** Number of registered students; 0 for a student summary. */
    public int getRegistered() {
        return registered;
    }

    public int getNotRecorded() {
        return notRecorded;
    }

    public int getPresent() {
        return present;
    }

    public int getLate() {
        return late;
    }

    public int getAbsent() {
        return absent;
    }

    public int getAttended() {
        return present + late;
    }

    public int getRecorded() {
        return present + late + absent;
    }

    public boolean hasRecords() {
        return getRecorded() > 0;
    }

    /** Percentage from 0 to 100; 0.0 when nothing is recorded (screens then show "-", see hasRecords()). */
    public double getRate() {
        if (!hasRecords()) {
            return 0.0;
        }
        return getAttended() * 100.0 / getRecorded();
    }
}
