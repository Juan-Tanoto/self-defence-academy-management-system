package group39.service;

import group39.model.Booking;
import group39.model.BookingStatus;
import group39.model.PaymentStatus;
import group39.model.ClassStatus;
import group39.model.TrainingClass;
import group39.model.Student;
import group39.model.AccountStatus;
import group39.model.User;
import group39.util.DateUtil;
import group39.util.IdGenerator;
import group39.util.FileHandler;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookingService {
    public static final String FILE = "bookings.txt";
    public static final String HEADER = "bookingId|studentId|classId|bookingDate|status|paymentStatus";

    public BookingService() {
        FileHandler.ensureFile(FILE, HEADER);
    }

    private List<Booking> read() {
        return StudentRecords.read(FILE, Booking::fromFileLine);
    }

    static boolean isActive(Booking booking) {
        return booking.getStatus() == BookingStatus.BOOKED || booking.getStatus() == BookingStatus.RESCHEDULED;
    }

    public List<Booking> getActivePaidBookingsByClass(String classId) {
        List<Booking> bookings = read();
        bookings.removeIf(b -> !b.getClassId().equals(classId) || !isActive(b)
                || b.getPaymentStatus() != PaymentStatus.PAID);
        return bookings;
    }

    public int countActiveBookings(String classId) {
        return (int) read().stream().filter(b -> b.getClassId().equals(classId) && isActive(b)).count();
    }

    public List<Booking> getBookingsByStudent(String studentId) {
        List<Booking> bookings = read();
        bookings.removeIf(b -> !b.getStudentId().equals(studentId));
        return bookings;
    }

    private static Booking owned(List<Booking> rows, String studentId, String bookingId) {
        return rows.stream().filter(b -> b.getId().equals(bookingId) && b.getStudentId().equals(studentId))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Select one of your bookings."));
    }

    Booking requireOwned(String studentId, String bookingId) {
        return owned(read(), studentId, bookingId);
    }

    private void save(List<Booking> bookings) {
        StudentRecords.save(FILE, HEADER, bookings);
    }

    void markPaid(String studentId, String bookingId) {
        List<Booking> rows = read();
        owned(rows, studentId, bookingId).setPaymentStatus(PaymentStatus.PAID);
        save(rows);
    }

    private static TrainingClass training(String classId) {
        TrainingClass training = new ClassService().findById(classId);
        if (training == null) throw new IllegalArgumentException("The selected class could not be found.");
        return training;
    }

    private void checkAvailability(TrainingClass target, String studentId, String skipBooking, List<Booking> rows) {
        LocalDateTime start = target.getDate().atTime(target.getStartTime());
        if (target.getStatus() != ClassStatus.AVAILABLE || !start.isAfter(DateUtil.now())) {
            throw new IllegalArgumentException("Select an available class that has not started.");
        }
        int occupied = 0;
        for (Booking booking : rows) {
            if (!isActive(booking) || booking.getId().equals(skipBooking)) continue;
            boolean sameClass = target.getId().equals(booking.getClassId());
            if (sameClass) occupied++;
            if (!studentId.equals(booking.getStudentId())) continue;
            if (sameClass) throw new IllegalArgumentException("You have already booked this class.");
            TrainingClass other = training(booking.getClassId());
            if (target.getDate().equals(other.getDate()) && target.getStartTime().isBefore(other.getEndTime())
                    && other.getStartTime().isBefore(target.getEndTime())) {
                throw new IllegalArgumentException("This class overlaps another active booking.");
            }
        }
        if (occupied >= target.getCapacity()) throw new IllegalArgumentException("This class is full.");
    }

    public Booking book(String studentId, String classId) {
        synchronized (FileHandler.class) {
            User student = new UserService().findById(studentId);
            if (!(student instanceof Student) || student.getStatus() != AccountStatus.ACTIVE) {
                throw new IllegalArgumentException("An active student account is required.");
            }
            List<Booking> rows = read();
            checkAvailability(training(classId), studentId, null, rows);
            Booking booking = new Booking(IdGenerator.next(FILE, "BKG"), studentId, classId,
                    DateUtil.today(), BookingStatus.BOOKED, PaymentStatus.UNPAID);
            rows.add(booking);
            save(rows);
            return booking;
        }
    }

    private static TrainingClass checkChangeAllowed(Booking booking) {
        if (!isActive(booking)) throw new IllegalArgumentException("This booking has been cancelled.");
        TrainingClass old = training(booking.getClassId());
        if (DateUtil.now().isAfter(old.getDate().atTime(old.getStartTime()).minusHours(24))) {
            throw new IllegalArgumentException("Booking changes require at least 24 hours before the class.");
        }
        return old;
    }

    public Booking reschedule(String studentId, String bookingId, String targetId) {
        synchronized (FileHandler.class) {
            List<Booking> rows = read();
            Booking booking = owned(rows, studentId, bookingId);
            TrainingClass old = checkChangeAllowed(booking);
            TrainingClass target = training(targetId);
            if (target.getId().equals(old.getId())) throw new IllegalArgumentException("Select a different class.");
            if (old.getDiscipline() != target.getDiscipline() || Double.compare(old.getFee(), target.getFee()) != 0) {
                throw new IllegalArgumentException("The new class must have the same discipline and fee.");
            }
            checkAvailability(target, studentId, bookingId, rows);
            booking.setClassId(targetId);
            booking.setStatus(BookingStatus.RESCHEDULED);
            save(rows);
            return booking;
        }
    }

    public void cancel(String studentId, String bookingId) {
        synchronized (FileHandler.class) {
            List<Booking> rows = read();
            Booking booking = owned(rows, studentId, bookingId);
            checkChangeAllowed(booking);
            booking.setStatus(BookingStatus.CANCELLED);
            new PaymentService().refundAndSaveBookings(Set.of(bookingId), () -> save(rows));
        }
    }

    public void cancelAllByClass(String classId) {
        synchronized (FileHandler.class) {
            List<Booking> rows = read();
            Set<String> ids = new HashSet<>();
            for (Booking booking : rows) {
                if (classId.equals(booking.getClassId()) && isActive(booking)) {
                    ids.add(booking.getId());
                    booking.setStatus(BookingStatus.CANCELLED);
                }
            }
            if (ids.isEmpty()) return;
            new PaymentService().refundAndSaveBookings(ids, () -> save(rows));
        }
    }
}
