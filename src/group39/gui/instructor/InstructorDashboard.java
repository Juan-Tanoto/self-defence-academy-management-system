package group39.gui.instructor;

import group39.gui.common.BaseDashboard;
import group39.model.Instructor;

// OOP: inheritance - reuses BaseDashboard header, sidebar, and logout confirmation
public class InstructorDashboard extends BaseDashboard {
    // Registers Instructor screens using lambda expressions
    public InstructorDashboard(Instructor user) {
        super(user);
        addMenuItem("Manage Class Schedule", () -> new ManageClassSchedulePanel(user));
        addMenuItem("Issue Facility Problem", () -> new IssueFacilityProblemPanel(user));
        addMenuItem("View Instructor Rating", () -> new ViewInstructorRatingPanel(user));
    }
}