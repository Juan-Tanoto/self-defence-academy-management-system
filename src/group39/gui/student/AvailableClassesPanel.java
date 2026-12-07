package group39.gui.student;

import group39.gui.common.Dialogs;
import group39.model.Booking;
import group39.model.Student;
import group39.model.TrainingClass;
import group39.service.BookingService;
import group39.service.ClassService;
import group39.util.FormatUtil;
import java.util.ArrayList;
import java.util.List;

final class AvailableClassesPanel extends StudentTable {
    AvailableClassesPanel(Student student) {
        super("Available classes", "Class ID", "Name", "Discipline", "Instructor", "Date", "Time", "Room", "Seats left", "Fee");
        action("Book selected class", () -> {
            String id = selected();
            if (Dialogs.confirm(this, "Book " + classLabel(id) + "?")) {
                Booking result = new BookingService().book(student.getId(), id);
                Dialogs.success(this, "Booking " + result.getId() + " created. Open Manage Payment to pay.");
            }
        });
        refresh();
    }

    @Override protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        BookingService bookings = new BookingService();
        for (TrainingClass c : new ClassService().getBookableClasses()) {
            Object[] row = {c.getId(), c.getClassName(), c.getDiscipline(), userLabel(c.getInstructorId()),
                    c.getDate(), c.getStartTime() + " - " + c.getEndTime(), c.getRoom(),
                    c.getCapacity() - bookings.countActiveBookings(c.getId()), FormatUtil.money(c.getFee())};
            if (matches(row, keyword)) rows.add(row);
        }
        return rows;
    }
}
