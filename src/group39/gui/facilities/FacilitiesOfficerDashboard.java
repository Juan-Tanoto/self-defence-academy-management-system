package group39.gui.facilities;

import group39.gui.common.BaseDashboard;
import group39.model.FacilitiesOfficer;

/**
 * Dashboard opened by FacilitiesOfficer.openDashboard(). Owned by B; "Facility Problem Management" is C's panel.
 */
// OOP: inheritance - reuses the window frame, menu and logout of BaseDashboard (C)
public class FacilitiesOfficerDashboard extends BaseDashboard {

    public FacilitiesOfficerDashboard(FacilitiesOfficer user) {
        super(user);
        // Menu items are added at the END of the constructor (team agreement 17.3).
        // "() -> new ...Panel()" tells BaseDashboard how to create a fresh panel each time the menu is clicked.
        addMenuItem("Equipment Inventory Management", () -> new EquipmentInventoryPanel());
        addMenuItem("Facility Problem Management", () -> new FacilityProblemPanel(user));   // C
        addMenuItem("Equipment Inventory Stock Reports", () -> new StockReportPanel());
    }
}
