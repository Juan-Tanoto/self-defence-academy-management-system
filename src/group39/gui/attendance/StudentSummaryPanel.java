package group39.gui.attendance;

import java.util.List;
import group39.service.AttendanceFilter;
import group39.service.AttendanceSummary;

/**
 * Attendance Report, tab "By Student".
 */
// OOP: inheritance - concrete subclass of AbstractSummaryPanel
public class StudentSummaryPanel extends AbstractSummaryPanel {

    private static final String[] COLUMNS = {
        "Student ID", "Student Name", "Present", "Late", "Absent",
        "Total Attended", "Total Recorded", "Attendance Rate (%)"
    };

    public StudentSummaryPanel() {
        super("Attendance Report - By Student", COLUMNS);
        refresh();   // last statement of the constructor (team agreement 17.3)
    }

    // OOP: polymorphism - this subclass decides WHICH summaries are loaded
    @Override
    protected List<AttendanceSummary> fetchSummaries(AttendanceFilter filter) {
        return service.summarizeByStudent(filter);
    }

    // OOP: polymorphism - this subclass decides HOW one summary becomes a table row
    @Override
    protected Object[] toRow(AttendanceSummary summary) {
        return new Object[] {
            summary.getId(), summary.getName(), summary.getPresent(), summary.getLate(), summary.getAbsent(),
            summary.getAttended(), summary.getRecorded(), rateText(summary)
        };
    }
}
