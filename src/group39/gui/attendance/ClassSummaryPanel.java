package group39.gui.attendance;

import java.util.List;
import group39.service.AttendanceFilter;
import group39.service.AttendanceSummary;
import group39.util.DateUtil;

/**
 * Attendance Report, tab "By Class". Includes classes that have taken place but have no record yet.
 */
// OOP: inheritance - concrete subclass of AbstractSummaryPanel
public class ClassSummaryPanel extends AbstractSummaryPanel {

    private static final String[] COLUMNS = {
        "Class ID", "Class Name", "Class Date", "Instructor", "Registered",
        "Present", "Late", "Absent", "Not Recorded", "Attendance Rate (%)"
    };

    public ClassSummaryPanel() {
        super("Attendance Report - By Class", COLUMNS);
        refresh();   // last statement of the constructor (team agreement 17.3)
    }

    // OOP: polymorphism - this subclass decides WHICH summaries are loaded
    @Override
    protected List<AttendanceSummary> fetchSummaries(AttendanceFilter filter) {
        return service.summarizeByClass(filter);
    }

    // OOP: polymorphism - this subclass decides HOW one summary becomes a table row
    @Override
    protected Object[] toRow(AttendanceSummary summary) {
        return new Object[] {
            summary.getId(), summary.getName(), DateUtil.formatDate(summary.getClassDate()),
            summary.getInstructorName(), summary.getRegistered(), summary.getPresent(), summary.getLate(),
            summary.getAbsent(), summary.getNotRecorded(), rateText(summary)
        };
    }

    // OOP: polymorphism - adds class-only numbers to the totals inherited from AbstractSummaryPanel
    @Override
    protected String describeTotals(List<AttendanceSummary> summaries) {
        int registered = 0;
        int notRecorded = 0;
        for (AttendanceSummary summary : summaries) {
            registered += summary.getRegistered();
            notRecorded += summary.getNotRecorded();
        }
        return super.describeTotals(summaries) + "  |  Registered: " + registered + "  |  Not recorded: " + notRecorded;
    }
}
