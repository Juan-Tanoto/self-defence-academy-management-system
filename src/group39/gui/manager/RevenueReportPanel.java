package group39.gui.manager;

import group39.gui.common.BaseCrudPanel;
import group39.model.Manager;
import group39.service.RevenueService;
import group39.util.FormatUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;

public class RevenueReportPanel extends BaseCrudPanel {
    private final JComboBox<String> period = new JComboBox<>(new String[]{"Monthly", "Yearly"});
    private final JLabel summary = new JLabel();

    public RevenueReportPanel(Manager user) {
        super("Revenue Report", new String[]{"Period", "Paid registrations", "Revenue"}, false, false, false);
        getFilterBar().add(new JLabel("Group by"));
        getFilterBar().add(period);
        getFooterBar().add(summary);
        period.addActionListener(event -> refresh());
        refresh();
    }

    @Override protected List<Object[]> loadRows(String keyword) {
        List<Object[]> result = new ArrayList<>();
        BigDecimal revenue = BigDecimal.ZERO;
        int count = 0;
        for (RevenueService.Total row : new RevenueService().summarize(period.getSelectedIndex() == 1, keyword)) {
            result.add(new Object[]{row.period(), row.registrations(), FormatUtil.money(row.amount().doubleValue())});
            count += row.registrations();
            revenue = revenue.add(row.amount());
        }
        summary.setText(count + " paid registrations     Total revenue: " + FormatUtil.money(revenue.doubleValue()));
        return result;
    }

    @Override protected void onReset() { period.setSelectedIndex(0); }
}
