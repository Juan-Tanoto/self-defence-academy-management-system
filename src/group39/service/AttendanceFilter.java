package group39.service;

import java.time.LocalDate;
import group39.model.Discipline;

/**
 * Search criteria for attendance records and reports.
 * Every criterion is optional (null or empty = no restriction) and all criteria are combined with AND.
 * The date range applies to the CLASS date and includes both ends.
 */
public class AttendanceFilter {

    private String studentId;
    private String classId;
    private String instructorId;
    private Discipline discipline;
    private LocalDate from;
    private LocalDate to;
    private String keyword = "";

    public AttendanceFilter() {
    }

    // ----- getters -----

    public String getStudentId() {
        return studentId;
    }

    public String getClassId() {
        return classId;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    /** Never null; an empty string means "no keyword". */
    public String getKeyword() {
        return keyword;
    }

    // ----- setters -----

    public void setStudentId(String studentId) {
        this.studentId = emptyToNull(studentId);
    }

    public void setClassId(String classId) {
        this.classId = emptyToNull(classId);
    }

    public void setInstructorId(String instructorId) {
        this.instructorId = emptyToNull(instructorId);
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public void setKeyword(String keyword) {
        if (keyword == null) {
            this.keyword = "";
        } else {
            this.keyword = keyword.trim();
        }
    }

    /** Copy of this filter with every criterion except the keyword. */
    public AttendanceFilter copyWithoutKeyword() {
        AttendanceFilter copy = new AttendanceFilter();
        copy.setStudentId(studentId);
        copy.setClassId(classId);
        copy.setInstructorId(instructorId);
        copy.setDiscipline(discipline);
        copy.setFrom(from);
        copy.setTo(to);
        return copy;
    }

    // ----- helpers -----

    /** Turns null or blank text into null; otherwise returns the trimmed text. */
    private static String emptyToNull(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return text.trim();
    }
}
