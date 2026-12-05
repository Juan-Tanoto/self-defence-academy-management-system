package group39.service;

import group39.model.AttendanceStatus;
import group39.model.Rating;
import group39.model.TrainingClass;
import group39.util.DateUtil;
import group39.util.FileHandler;
import group39.util.IdGenerator;
import java.util.List;

public class RatingService {
    public static final String FILE = "ratings.txt";
    public static final String HEADER = "ratingId|studentId|instructorId|classId|score|comment|ratingDate";

    public RatingService() {
        FileHandler.ensureFile(FILE, HEADER);
    }

    public List<Rating> getRatingsByInstructor(String instructorId) {
        List<Rating> ratings = StudentRecords.read(FILE, Rating::fromFileLine);
        ratings.removeIf(rating -> !rating.getInstructorId().equals(instructorId));
        return ratings;
    }

    public double getAverageScore(String instructorId) {
        return getRatingsByInstructor(instructorId).stream().mapToInt(Rating::getScore).average().orElse(0.0);
    }

    public Rating submitRating(String studentId, String classId, int score, String comment) {
        synchronized (FileHandler.class) {
            AttendanceStatus status = new AttendanceService().getStatus(studentId, classId);
            if (status == null) {
                throw new IllegalArgumentException("Attendance has not been recorded for this class.");
            }
            if (status != AttendanceStatus.PRESENT && status != AttendanceStatus.LATE) {
                throw new IllegalArgumentException("You cannot rate this class because you were absent.");
            }
            List<Rating> ratings = StudentRecords.read(FILE, Rating::fromFileLine);
            for (Rating rating : ratings) {
                if (rating.getStudentId().equals(studentId) && rating.getClassId().equals(classId)) {
                    throw new IllegalArgumentException("You have already rated this class.");
                }
            }
            TrainingClass training = new ClassService().findById(classId);
            if (training == null) {
                throw new IllegalArgumentException("The selected class could not be found.");
            }
            Rating rating = new Rating(IdGenerator.next(FILE, "RAT"), studentId, training.getInstructorId(),
                    classId, score, comment, DateUtil.today());
            ratings.add(rating);
            StudentRecords.save(FILE, HEADER, ratings);
            return rating;
        }
    }
}
