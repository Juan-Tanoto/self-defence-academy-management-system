package group39.gui.student;

import group39.gui.common.Dialogs;
import group39.model.Booking;
import group39.model.BookingStatus;
import group39.model.Payment;
import group39.model.PaymentMethod;
import group39.model.PaymentStatus;
import group39.model.Student;
import group39.model.TrainingClass;
import group39.service.BookingService;
import group39.service.ClassService;
import group39.service.PaymentService;
import group39.util.FormatUtil;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

final class StudentPaymentsPanel extends StudentTable {
    private final Student student;

    StudentPaymentsPanel(Student student) {
        super("Manage Payment", "Payment ID", "Booking", "Date", "Amount", "Method", "Status");
        this.student = student;
        action("Pay for a booking", this::pay);
        refresh();
    }

    private void pay() {
        List<Choice> unpaid = new ArrayList<>();
        for (Booking b : new BookingService().getBookingsByStudent(student.getId())) {
            if (b.getStatus() != BookingStatus.CANCELLED && b.getPaymentStatus() == PaymentStatus.UNPAID) {
                TrainingClass c = new ClassService().findById(b.getClassId());
                if (c != null) unpaid.add(new Choice(b.getId(), b.getId() + " - " + choice(c).label()));
            }
        }
        Choice booking = choose("Make payment", "Select an unpaid booking.", unpaid);
        if (booking == null) return;
        PaymentMethod method = (PaymentMethod) JOptionPane.showInputDialog(this, "Payment method",
                "Pay " + booking.label(), JOptionPane.QUESTION_MESSAGE, null, PaymentMethod.values(), PaymentMethod.CARD);
        if (method != null) {
            Payment payment = new PaymentService().pay(student.getId(), booking.id(), method);
            Dialogs.success(this, "Payment " + payment.getId() + " recorded for " + FormatUtil.money(payment.getAmount()) + ".");
        }
    }

    @Override protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        for (Payment p : new PaymentService().getPaymentsByStudent(student.getId())) {
            Object[] row = {p.getId(), p.getBookingId(), p.getPaymentDate(), FormatUtil.money(p.getAmount()),
                    p.getMethod(), p.getStatus()};
            if (matches(row, keyword)) rows.add(row);
        }
        return rows;
    }
}
