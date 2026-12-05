package group39.model;

import group39.util.DateUtil;
import java.time.LocalDate;

public class Rating extends BaseRecord {
    private String studentId;
    private String instructorId;
    private String classId;
    private int score;
    private String comment = "";
    private LocalDate ratingDate;
    
    public Rating(String ratingId, String studentId, String instructorId, String classId,
                int score, String comment, LocalDate ratingDate) {
        super(requireId(ratingId, "RAT", "Rating ID"));
        this.studentId = requireId(studentId, "STU", "Student ID");
        this.instructorId = requireId(instructorId, "INS", "Instructor ID");
        this.classId = requireId(classId, "CLS", "Class ID");

        if (ratingDate == null) {
            throw new IllegalArgumentException("Rating date is required.");
        }
        this.ratingDate = ratingDate;

        setScore(score);
        setComment(comment);
    }

    private static String requireId(String value, String prefix, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }

        String id = value.strip();
        if (!id.matches(prefix + "[0-9]{3,}")) {
            throw new IllegalArgumentException(
                    label + " must start with " + prefix + " followed by at least three digits.");
        }
        return id;
    }

    public String getRatingId() {
        return getId();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getClassId() {
        return classId;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public LocalDate getRatingDate() {
        return ratingDate;
    }

    public static Rating fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Rating line is required.");
        }
        String[] fields = line.split("\\|", -1);
        if (fields.length != 7) {
            throw new IllegalArgumentException("Rating line must contain 7 columns.");
        }
        return new Rating(fields[0], fields[1], fields[2], fields[3],
                Integer.parseInt(fields[4]), fields[5], DateUtil.parseDate(fields[6]));
    }

    @Override
    public String toFileLine() {
        String fileComment = comment.isEmpty() ? "-" : comment;
        return String.join("|", getRatingId(), studentId, instructorId, classId,
                Integer.toString(score), fileComment, DateUtil.formatDate(ratingDate));
    }
    
    public String getComment() {
        return comment;
    }

    public final void setComment(String comment) {
        String text = comment == null ? "" : comment.strip();

        if (text.length() > 200) {
            throw new IllegalArgumentException("Rating comment must be at most 200 characters.");
        }
        if (text.contains("|") || text.contains("\n") || text.contains("\r")) {
            throw new IllegalArgumentException("Rating comment must be one line and cannot contain '|'.");
        }

        this.comment = text.equals("-") ? "" : text;
    }
    
    public int getScore() {
        return score;
    }

    public final void setScore(int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5.");
        }
        this.score = score;
    }
}
