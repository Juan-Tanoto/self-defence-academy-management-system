package group39.gui.attendance;

import group39.gui.common.BaseDashboard;
import group39.model.AttendanceOfficer;

/**
 * Dashboard opened by AttendanceOfficer.openDashboard(). Menu names = Function/Task names in the assignment.
 */
// OOP: inheritance - reuses the window frame, menu and logout of BaseDashboard (C)
public class AttendanceOfficerDashboard extends BaseDashboard {

    public AttendanceOfficerDashboard(AttendanceOfficer user) {
        super(user);
        // Menu items are added at the END of the constructor (team agreement 17.3).
        // "() -> new ...Panel()" tells BaseDashboard how to create a fresh panel each time the menu is clicked.
        addMenuItem("Manage Class Attendance", () -> new ManageAttendancePanel(user));
        addMenuItem("Attendance Records", () -> new AttendanceRecordsPanel());
        addMenuItem("Attendance Report", () -> new AttendanceReportPanel());
    }
}
