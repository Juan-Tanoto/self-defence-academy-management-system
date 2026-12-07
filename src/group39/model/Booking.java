package group39.model;

import group39.util.DateUtil;
import java.time.LocalDate;

public class Booking extends BaseRecord {

    private String studentId;
    private String classId;
    private LocalDate bookingDate;
    private BookingStatus status;
    private PaymentStatus paymentStatus;

    public Booking(String bookingId, String studentId, String classId,
                   LocalDate bookingDate, BookingStatus status,
                   PaymentStatus paymentStatus) {
        super(requireId(bookingId, "BKG", "Booking ID"));
        this.studentId = requireId(studentId, "STU", "Student ID");
        setClassId(classId);
        if (bookingDate == null) {
            throw new IllegalArgumentException("Booking date is required.");
        }
        this.bookingDate = bookingDate;
        setStatus(status);
        setPaymentStatus(paymentStatus);
    }

    public String getBookingId() {
        return getId();
    }
    
    public String getStudentId() {
        return studentId;
    }

    public String getClassId() {
        return classId;
    }
    
    public final void setClassId(String classId) {
        this.classId = requireId(classId, "CLS", "Class ID");
    }

    private static String requireId(String value, String prefix, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }

        String cleanId = value.trim();
        if (!cleanId.matches(prefix + "[0-9]{3,}")) {
            throw new IllegalArgumentException(
                    label + " must start with " + prefix + " followed by at least three digits.");
        }

        return cleanId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public BookingStatus getStatus() {
        return status;
    }
    
    public final void setStatus(BookingStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Booking status is required.");
    }
        this.status = status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }
    
    public final void setPaymentStatus(PaymentStatus paymentStatus) {
    if (paymentStatus == null) {
        throw new IllegalArgumentException("Payment status is required.");
    }
    this.paymentStatus = paymentStatus;
}
    
    public static Booking fromFileLine(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Booking line is required.");
        }

        String[] columns = line.split("\\|", -1);
        if (columns.length != 6) {
            throw new IllegalArgumentException("Booking line must contain 6 columns.");
        }

        for (int i = 0; i < columns.length; i++) {
            columns[i] = columns[i].trim();
            if (columns[i].isEmpty() || columns[i].equals("-")) {
                throw new IllegalArgumentException("Booking column " + (i + 1) + " is required.");
            }
        }

        return new Booking(
                columns[0],
                columns[1],
                columns[2],
                DateUtil.parseDate(columns[3]),
                BookingStatus.valueOf(columns[4]),
                PaymentStatus.valueOf(columns[5])
        );
    }
    @Override
    public String toFileLine() {
        return getId() + "|"
                + studentId + "|"
                + classId + "|"
                + DateUtil.formatDate(bookingDate) + "|"
                + status.name() + "|"
                + paymentStatus.name();
    }
}