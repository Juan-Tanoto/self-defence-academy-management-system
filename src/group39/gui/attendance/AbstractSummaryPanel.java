package group39.gui.attendance;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.Discipline;
import group39.service.AttendanceFilter;
import group39.service.AttendanceService;
import group39.service.AttendanceSummary;
import group39.util.FormatUtil;

/**
 * Common part of the two Attendance Report tabs: discipline and class date filters, the loading steps
 * and the totals line. Subclasses decide WHICH summaries to load and HOW one row looks.
 */
// OOP: abstraction - abstract class; loadRows() is a TEMPLATE METHOD whose steps are filled in by subclasses
public abstract class AbstractSummaryPanel extends BaseCrudPanel {

    protected final AttendanceService service = new AttendanceService();
    private final JComboBox<ComboOption> disciplineCombo = new JComboBox<>();
    private final JTextField fromField = new JTextField(9);
    private final JTextField toField = new JTextField(9);
    private final JTextArea totalLabel = new JTextArea(3, 1);

    protected AbstractSummaryPanel(String title, String[] columns) {
        super(title, columns, false, false, false);

        // Filter: discipline
        disciplineCombo.addItem(ComboOption.all());
        for (Discipline discipline : Discipline.values()) {
            disciplineCombo.addItem(new ComboOption(discipline.name(), discipline.name()));
        }
        JPanel disciplineRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        disciplineRow.add(new JLabel("Discipline:"));
        disciplineRow.add(disciplineCombo);

        // Filter: class date range
        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dateRow.add(new JLabel("Class date from:"));
        dateRow.add(fromField);
        dateRow.add(new JLabel("to:"));
        dateRow.add(toField);
        dateRow.add(new JLabel("(yyyy-MM-dd)"));

        getFilterBar().setLayout(new GridLayout(2, 1));
        getFilterBar().add(disciplineRow);
        getFilterBar().add(dateRow);

        // Totals under the table (wraps onto a new line when the window is narrow)
        totalLabel.setEditable(false);
        totalLabel.setLineWrap(true);
        totalLabel.setWrapStyleWord(true);
        totalLabel.setOpaque(false);
        getFooterBar().setLayout(new BorderLayout());
        getFooterBar().add(totalLabel, BorderLayout.CENTER);

        // Fixed column widths with a horizontal scroll bar
        getTable().setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < columns.length; i++) {
            getTable().getColumnModel().getColumn(i).setPreferredWidth(145);
        }
        AttendanceUi.applyStandardFont(this);
        // NOTE: refresh() is called by the concrete subclass at the end of ITS constructor (team agreement 17.3)
    }

    /** Step 1 (subclass): which summaries to show. */
    protected abstract List<AttendanceSummary> fetchSummaries(AttendanceFilter filter);

    /** Step 2 (subclass): how one summary becomes a table row. */
    protected abstract Object[] toRow(AttendanceSummary summary);

    /** Step 3 (subclass may extend): the totals text shown under the table. */
    protected String describeTotals(List<AttendanceSummary> summaries) {
        int present = 0;
        int late = 0;
        int absent = 0;
        for (AttendanceSummary summary : summaries) {
            present += summary.getPresent();
            late += summary.getLate();
            absent += summary.getAbsent();
        }
        int attended = present + late;
        int recorded = present + late + absent;
        String rate = "-";
        if (recorded != 0) {
            rate = FormatUtil.percent(attended * 100.0 / recorded);
        }
        return "TOTAL  Present: " + present + "  |  Late: " + late + "  |  Absent: " + absent
                + "  |  Attended: " + attended + "  |  Recorded: " + recorded + "  |  Overall rate: " + rate;
    }

    // OOP: polymorphism - final template method; fetchSummaries/toRow/describeTotals are chosen at run time
    @Override
    protected final List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        try {
            LocalDate from = AttendanceUi.parseOptionalDate(fromField.getText(), "From");
            LocalDate to = AttendanceUi.parseOptionalDate(toField.getText(), "To");
            AttendanceUi.checkRange(from, to);

            AttendanceFilter filter = new AttendanceFilter();
            String discipline = ComboOption.selectedValue(disciplineCombo);
            if (discipline != null) {
                filter.setDiscipline(Discipline.valueOf(discipline));
            }
            filter.setFrom(from);
            filter.setTo(to);
            filter.setKeyword(keyword);

            List<AttendanceSummary> summaries = fetchSummaries(filter);
            for (AttendanceSummary summary : summaries) {
                rows.add(toRow(summary));
            }
            totalLabel.setText(rows.size() + " row(s).   " + describeTotals(summaries));
        } catch (IllegalArgumentException ex) {
            totalLabel.setText(" ");
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            totalLabel.setText(" ");
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
        return rows;
    }

    @Override
    protected void onReset() {
        disciplineCombo.setSelectedIndex(0);
        fromField.setText("");
        toField.setText("");
    }

    /** "Attendance Rate (%)" column: 1 decimal, or "-" when nothing is recorded. */
    protected static String rateText(AttendanceSummary summary) {
        if (!summary.hasRecords()) {
            return "-";
        }
        return FormatUtil.decimal(summary.getRate(), 1);
    }
}
