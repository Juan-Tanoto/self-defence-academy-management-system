package group39.gui.student;

import group39.gui.common.Dialogs;
import group39.model.Booking;
import group39.model.Student;
import group39.model.TrainingClass;
import group39.service.BookingService;
import group39.service.ClassService;
import java.util.ArrayList;
import java.util.List;

final class BookingsPanel extends StudentTable {
    private final Student student;

    BookingsPanel(Student student) {
        super("My bookings", "Booking ID", "Class", "Date booked", "Status", "Payment");
        this.student = student;
        action("Reschedule", this::reschedule);
        action("Cancel booking", () -> {
            String id = selected();
            if (Dialogs.confirm(this, "Cancel booking " + id + " and refund any payment?")) {
                new BookingService().cancel(student.getId(), id);
                Dialogs.success(this, "Booking cancelled.");
            }
        });
        refresh();
    }

    private void reschedule() {
        String id = selected();
        BookingService service = new BookingService();
        Booking booking = service.getBookingsByStudent(student.getId()).stream().filter(b -> b.getId().equals(id))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Booking could not be found."));
        ClassService classes = new ClassService();
        TrainingClass old = classes.findById(booking.getClassId());
        if (old == null) throw new IllegalArgumentException("The original class could not be found.");
        List<Choice> targets = classes.getBookableClasses().stream().filter(c -> !c.getId().equals(old.getId())
                && c.getDiscipline() == old.getDiscipline() && Double.compare(c.getFee(), old.getFee()) == 0)
                .map(this::choice).toList();
        Choice next = choose("Reschedule booking", "Choose a class with the same discipline and fee.", targets);
        if (next != null) {
            service.reschedule(student.getId(), id, next.id());
            Dialogs.success(this, "Booking rescheduled.");
        }
    }

    @Override protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        for (Booking b : new BookingService().getBookingsByStudent(student.getId())) {
            Object[] row = {b.getId(), classLabel(b.getClassId()), b.getBookingDate(), b.getStatus(), b.getPaymentStatus()};
            if (matches(row, keyword)) rows.add(row);
        }
        return rows;
    }
}
