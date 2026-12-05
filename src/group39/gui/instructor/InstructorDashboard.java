/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.gui.instructor;

/**
 *
 * @author User
 */
import group39.gui.common.BaseDashboard;
import group39.model.Instructor;

public class InstructorDashboard extends BaseDashboard {

    public InstructorDashboard(Instructor user) {
        super(user);
        addMenuItem("Manage Class Schedule", () -> new ManageClassSchedulePanel(user));
        addMenuItem("Issue Facility Problem", () -> new IssueFacilityProblemPanel(user));
    }
}