package group39.model;

import group39.model.Booking;

public class BookingRoundTripCheck {

    public static void main(String[] args) {
        String expected = "BKG001|STU001|CLS001|2026-10-28|BOOKED|PAID";

        Booking booking = Booking.fromFileLine(expected);
        String actual = booking.toFileLine();

        if (!expected.equals(actual)) {
            throw new AssertionError("Expected: " + expected + "\nActual: " + actual);
        }

        System.out.println("PASS: BKG001 was read and written correctly.");
        String missingPaymentStatus = "BKG001|STU001|CLS001|2026-10-28|BOOKED|";

        try {
            Booking.fromFileLine(missingPaymentStatus);
            throw new AssertionError("Expected an empty payment status to be rejected.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Rejected: " + ex.getMessage());
        }
        try {
            new Booking(booking.getBookingId(), booking.getStudentId(),
                    booking.getClassId(), booking.getBookingDate(),
                    booking.getStatus(), null);
            throw new AssertionError("Expected the constructor to reject a null payment status.");
        } catch (IllegalArgumentException ex) {
            if (!"Payment status is required.".equals(ex.getMessage())) {
                throw ex;
            }
            System.out.println("PASS: The constructor rejected a null payment status.");
        }
        try {
            new Booking(booking.getBookingId(), booking.getStudentId(),
                    booking.getClassId(), booking.getBookingDate(),
                    null, PaymentStatus.PAID);
            throw new AssertionError("Expected the constructor to reject a null booking status.");
        } catch (IllegalArgumentException ex) {
            if (!"Booking status is required.".equals(ex.getMessage())) {
                throw ex;
            }
            System.out.println("PASS: The constructor rejected a null booking status.");
        }
        String originalClassId = booking.getClassId();

        try {
            booking.setClassId("STU004");
            throw new AssertionError("Expected a student ID to be rejected as a class ID.");
        } catch (IllegalArgumentException ex) {
            if (!originalClassId.equals(booking.getClassId())) {
                throw new AssertionError("The original class ID was changed.");
            }
            System.out.println("PASS: Invalid class ID rejected; booking still uses "
                    + booking.getClassId() + ".");
        }
        try {
            new Booking(booking.getBookingId(), booking.getStudentId(),
                    booking.getClassId(), null,
                    booking.getStatus(), booking.getPaymentStatus());
            throw new AssertionError("Expected the constructor to reject a null booking date.");
        } catch (IllegalArgumentException ex) {
            if (!"Booking date is required.".equals(ex.getMessage())) {
                throw ex;
            }
            System.out.println("PASS: The constructor rejected a null booking date.");
        }
    }
}