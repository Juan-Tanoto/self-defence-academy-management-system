package group39.model;

import java.time.LocalDate;

public class RatingFileLineCheck {
    public static void main(String[] args) {
        Rating rating = new Rating(
                "RAT001", "STU001", "INS001", "CLS001",
                5, "Very clear teaching", LocalDate.of(2026, 11, 4));

        String expected = "RAT001|STU001|INS001|CLS001|5|Very clear teaching|2026-11-04";
        String actual = rating.toFileLine();

        if (!expected.equals(actual)) {
            throw new AssertionError("Expected: " + expected + "\nActual:   " + actual);
        }

        System.out.println("PASS: RAT001 matches the expected file format.");
    }
}