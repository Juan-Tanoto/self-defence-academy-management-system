package group39.model;

import group39.util.DateUtil;
import group39.util.FormatUtil;
import java.time.LocalDate;

public class Payment extends BaseRecord {
    private final String bookingId;
    private final String studentId;
    private final double amount;
    private final LocalDate paymentDate;
    private final PaymentMethod method;
    private PaymentRecordStatus status;

    public Payment(String paymentId, String bookingId, String studentId, double amount,
                   LocalDate paymentDate, PaymentMethod method, PaymentRecordStatus status) {
        super(requireId(paymentId, "PAY"));
        this.bookingId = requireId(bookingId, "BKG");
        this.studentId = requireId(studentId, "STU");
        if (!Double.isFinite(amount) || amount <= 0 || java.math.BigDecimal.valueOf(amount).stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Payment amount must be positive with at most two decimal places.");
        }
        if (paymentDate == null || method == null || status == null) {
            throw new IllegalArgumentException("Payment date, method and status are required.");
        }
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.method = method;
        this.status = status;
    }

    private static String requireId(String value, String prefix) {
        if (value == null || !value.strip().matches(prefix + "[0-9]{3,}")) {
            throw new IllegalArgumentException("Invalid " + prefix + " identifier.");
        }
        return value.strip();
    }

    public String getPaymentId() { return getId(); }
    public String getBookingId() { return bookingId; }
    public String getStudentId() { return studentId; }
    public double getAmount() { return amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public PaymentMethod getMethod() { return method; }
    public PaymentRecordStatus getStatus() { return status; }
    public void setStatus(PaymentRecordStatus status) {
        if (status == null) throw new IllegalArgumentException("Payment status is required.");
        this.status = status;
    }

    @Override
    public String toFileLine() {
        return String.join("|", getId(), bookingId, studentId, FormatUtil.decimal(amount, 2),
                DateUtil.formatDate(paymentDate), method.name(), status.name());
    }

    public static Payment fromFileLine(String line) {
        String[] values = line == null ? new String[0] : line.split("\\|", -1);
        if (values.length != 7) throw new IllegalArgumentException("Payment line must contain 7 columns.");
        return new Payment(values[0], values[1], values[2], Double.parseDouble(values[3]),
                DateUtil.parseDate(values[4]), PaymentMethod.valueOf(values[5]), PaymentRecordStatus.valueOf(values[6]));
    }
}
