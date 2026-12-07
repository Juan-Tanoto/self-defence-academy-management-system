package group39.service;

import group39.model.Payment;
import group39.model.PaymentRecordStatus;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class RevenueService {
    public record Total(String period, int registrations, BigDecimal amount) { }

    public List<Total> summarize(boolean yearly, String search) {
        Map<String, Total> totals = new TreeMap<>(Comparator.reverseOrder());
        for (Payment payment : new PaymentService().getAllPayments()) {
            if (payment.getStatus() != PaymentRecordStatus.PAID) continue;
            String period = yearly ? Integer.toString(payment.getPaymentDate().getYear())
                    : YearMonth.from(payment.getPaymentDate()).toString();
            if (!period.contains(search.trim())) continue;
            Total old = totals.getOrDefault(period, new Total(period, 0, BigDecimal.ZERO));
            totals.put(period, new Total(period, old.registrations() + 1,
                    old.amount().add(BigDecimal.valueOf(payment.getAmount()))));
        }
        return new ArrayList<>(totals.values());
    }
}
