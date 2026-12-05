package group39.gui.student;

import group39.gui.common.Dialogs;
import group39.model.AttendanceStatus;
import group39.model.Booking;
import group39.model.BookingStatus;
import group39.model.PaymentStatus;
import group39.model.Rating;
import group39.model.Student;
import group39.model.TrainingClass;
import group39.service.AttendanceService;
import group39.service.BookingService;
import group39.service.ClassService;
import group39.service.RatingService;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

final class RateClassPanel extends StudentTable {
    private final Student student;

    RateClassPanel(Student student) {
        super("Rate a class", "Class ID", "Class", "Instructor", "Attendance", "My score", "My comment");
        this.student = student;
        action("Submit rating", this::submit);
        refresh();
    }

    private void submit() {
        String classId = selected();
        JComboBox<Integer> score = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        JTextField comment = new JTextField(28);
        JPanel form = new JPanel(new GridLayout(0, 1, 2, 4));
        form.add(new JLabel("Score (1 to 5)"));
        form.add(score);
        form.add(new JLabel("Comment (optional, up to 200 characters)"));
        form.add(comment);
        if (JOptionPane.showConfirmDialog(this, form, "Rate " + classLabel(classId),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            new RatingService().submitRating(student.getId(), classId, (Integer) score.getSelectedItem(), comment.getText());
            Dialogs.success(this, "Your rating has been saved.");
        }
    }

    @Override protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        AttendanceService attendance = new AttendanceService();
        RatingService ratings = new RatingService();
        ClassService classes = new ClassService();
        for (Booking b : new BookingService().getBookingsByStudent(student.getId())) {
            if (b.getStatus() == BookingStatus.CANCELLED || b.getPaymentStatus() != PaymentStatus.PAID) continue;
            TrainingClass c = classes.findById(b.getClassId());
            if (c == null) continue;
            AttendanceStatus status = attendance.getStatus(student.getId(), c.getId());
            Rating own = ratings.getRatingsByInstructor(c.getInstructorId()).stream()
                    .filter(r -> r.getClassId().equals(c.getId()) && r.getStudentId().equals(student.getId()))
                    .findFirst().orElse(null);
            Object[] row = {c.getId(), c.getClassName(), userLabel(c.getInstructorId()),
                    status == null ? "Not recorded" : status, own == null ? "-" : own.getScore(),
                    own == null || own.getComment().isEmpty() ? "-" : own.getComment()};
            if (matches(row, keyword)) rows.add(row);
        }
        return rows;
    }
}
