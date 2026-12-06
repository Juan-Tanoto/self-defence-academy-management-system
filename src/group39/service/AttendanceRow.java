package group39.service;

import java.time.LocalDate;
import group39.model.AttendanceRecord;
import group39.model.Discipline;
import group39.model.TrainingClass;

/**
 * One row of the Attendance Records screen: an attendance record together with its class and the names
 * of the student and the instructor. Immutable (no setters).
 */
// OOP: composition - an AttendanceRow HAS-A AttendanceRecord and HAS-A TrainingClass
public final class AttendanceRow {

    private final AttendanceRecord record;
    private final TrainingClass trainingClass;   // null if the class no longer exists in classes.txt
    private final String studentName;
    private final String instructorName;

    public AttendanceRow(AttendanceRecord record, TrainingClass trainingClass, String studentName, String instructorName) {
        this.record = record;
        this.trainingClass = trainingClass;
        if (studentName == null) {
            this.studentName = "";
        } else {
            this.studentName = studentName;
        }
        if (instructorName == null) {
            this.instructorName = "";
        } else {
            this.instructorName = instructorName;
        }
    }

    public AttendanceRecord getRecord() {
        return record;
    }

    /** May be null when the class line is missing or broken. */
    public TrainingClass getTrainingClass() {
        return trainingClass;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public String getInstructorId() {
        if (trainingClass == null) {
            return "";
        }
        return trainingClass.getInstructorId();
    }

    public String getClassName() {
        if (trainingClass == null) {
            return "";
        }
        return trainingClass.getClassName();
    }

    public Discipline getDiscipline() {
        if (trainingClass == null) {
            return null;
        }
        return trainingClass.getDiscipline();
    }

    public LocalDate getClassDate() {
        if (trainingClass == null) {
            return null;
        }
        return trainingClass.getDate();
    }
}
