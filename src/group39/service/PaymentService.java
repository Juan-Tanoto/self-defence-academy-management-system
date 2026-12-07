package group39.service;

import group39.model.Booking;
import group39.model.Payment;
import group39.model.PaymentMethod;
import group39.model.PaymentRecordStatus;
import group39.model.PaymentStatus;
import group39.model.TrainingClass;
import group39.util.DateUtil;
import group39.util.FileHandler;
import group39.util.IdGenerator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PaymentService {
    public static final String FILE = "payments.txt";
    public static final String HEADER = "paymentId|bookingId|studentId|amount|paymentDate|method|status";

    public PaymentService() {
        FileHandler.ensureFile(FILE, HEADER);
    }

    private List<Payment> read() {
        return StudentRecords.read(FILE, Payment::fromFileLine);
    }

    public List<Payment> getAllPayments() {
        List<Payment> payments = read();
        payments.sort(Comparator.comparing(Payment::getPaymentDate).reversed()
                .thenComparing(Payment::getPaymentId));
        return payments;
    }

    public List<Payment> getPaymentsByStudent(String studentId) {
        List<Payment> payments = getAllPayments();
        payments.removeIf(p -> !p.getStudentId().equals(studentId));
        return payments;
    }

    public Payment pay(String studentId, String bookingId, PaymentMethod method) {
        synchronized (FileHandler.class) {
            BookingService bookings = new BookingService();
            Booking booking = bookings.requireOwned(studentId, bookingId);
            if (!BookingService.isActive(booking)) throw new IllegalArgumentException("This booking was cancelled.");
            if (booking.getPaymentStatus() == PaymentStatus.PAID) {
                throw new IllegalArgumentException("This booking has already been paid.");
            }
            if (method == null) throw new IllegalArgumentException("Select a payment method.");
            List<Payment> payments = read();
            // Finish a payment interrupted after the payment record reached disk.
            for (Payment previous : payments) {
                if (previous.getBookingId().equals(bookingId) && previous.getStatus() == PaymentRecordStatus.PAID) {
                    bookings.markPaid(studentId, bookingId);
                    return previous;
                }
            }
            TrainingClass training = new ClassService().findById(booking.getClassId());
            if (training == null || training.getStatus() == group39.model.ClassStatus.CANCELLED) {
                throw new IllegalArgumentException("The booked class is unavailable.");
            }
            Payment payment = new Payment(IdGenerator.next(FILE, "PAY"), bookingId, studentId,
                    training.getFee(), DateUtil.today(), method, PaymentRecordStatus.PAID);
            List<Payment> updated = new ArrayList<>(payments);
            updated.add(payment);
            commitWithBookings(payments, updated, () -> bookings.markPaid(studentId, bookingId));
            return payment;
        }
    }

    void refundAndSaveBookings(Collection<String> bookingIds, Runnable saveBookings) {
        List<Payment> payments = read();
        List<Payment> updated = new ArrayList<>(payments.size());
        for (Payment payment : payments) {
            if (bookingIds.contains(payment.getBookingId()) && payment.getStatus() == PaymentRecordStatus.PAID) {
                Payment refund = new Payment(payment.getId(), payment.getBookingId(), payment.getStudentId(),
                        payment.getAmount(), payment.getPaymentDate(), payment.getMethod(), PaymentRecordStatus.REFUNDED);
                updated.add(refund);
            } else {
                updated.add(payment);
            }
        }
        if (updated.equals(payments)) {
            saveBookings.run();
        } else {
            commitWithBookings(payments, updated, saveBookings);
        }
    }

    private void commitWithBookings(List<Payment> before, List<Payment> after, Runnable saveBookings) {
        StudentRecords.save(FILE, HEADER, after);
        try {
            saveBookings.run();
        } catch (RuntimeException failure) {
            try {
                StudentRecords.save(FILE, HEADER, before);
            } catch (RuntimeException rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
            }
            throw failure;
        }
    }
}
