package group39.service;

import group39.model.Booking;
import group39.model.Rating;
import group39.util.FileHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Run from a disposable working directory that contains a copy of the eight seed files. */
public final class RatingAndRosterCheck {
    public static void main(String[] args) throws Exception {
        if (!Files.isRegularFile(Path.of(".sdams-test-copy"))) {
            throw new IllegalStateException("Run this check on a marked, disposable copy of the data.");
        }
        RatingService ratings = new RatingService();
        BookingService bookings = new BookingService();
        reject(ratings, "STU002", "CLS001", 0, "", "score");
        reject(ratings, "STU002", "CLS001", 5, "a".repeat(201), "comment");
        Rating first = ratings.submitRating("STU002", "CLS001", 4, "Clear instructions.");
        check("RAT002".equals(first.getId()), "STU002 first rating saved");
        check(new RatingService().getRatingsByInstructor("INS001").size() == 2, "Saved rating persists");
        reject(ratings, "STU002", "CLS001", "already");
        reject(ratings, "STU003", "CLS001", "not been recorded");
        reject(ratings, "STU001", "CLS001", "already");
        reject(ratings, "STU005", "CLS002", "absent");
        check(ratings.submitRating("STU001", "CLS002", 5, "").getClassId().equals("CLS002"),
                "Present student may rate a different class");

        List<String> ids = bookings.getActivePaidBookingsByClass("CLS001").stream().map(Booking::getId).toList();
        check(ids.equals(List.of("BKG001", "BKG002", "BKG003")), "CLS001 roster, excluding BKG004");
        check(bookings.getActivePaidBookingsByClass("CLS005").isEmpty(), "Empty class roster");
        check(bookings.getActivePaidBookingsByClass("CLS003").isEmpty(), "Cancelled paid booking excluded");
        check(bookings.getActivePaidBookingsByClass("CLS006").stream()
                .anyMatch(b -> b.getId().equals("BKG011")), "Rescheduled paid booking included");
    }

    private static void reject(RatingService service, String student, String training, String reason) throws Exception {
        reject(service, student, training, 4, "", reason);
    }

    private static void reject(RatingService service, String student, String training,
                               int score, String comment, String reason) throws Exception {
        Path file = Path.of(FileHandler.DATA_DIR, RatingService.FILE);
        byte[] before = Files.readAllBytes(file);
        try {
            service.submitRating(student, training, score, comment);
        } catch (IllegalArgumentException ex) {
            check(ex.getMessage().toLowerCase(java.util.Locale.ROOT).contains(reason)
                    && Arrays.equals(before, Files.readAllBytes(file)), student + " rejected: " + reason);
            return;
        }
        throw new AssertionError("Unexpected rating accepted for " + student);
    }

    private static void check(boolean result, String message) {
        if (!result) throw new AssertionError(message);
        System.out.println("PASS " + message);
    }
}
