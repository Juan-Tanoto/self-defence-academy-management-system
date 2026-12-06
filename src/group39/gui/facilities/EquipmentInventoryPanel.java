package group39.gui.facilities;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JTable;
import group39.gui.attendance.AttendanceUi;
import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.Equipment;
import group39.service.EquipmentService;
import group39.util.DateUtil;

/**
 * "Equipment Inventory Management": add, view, search, update and delete equipment.
 */
// OOP: inheritance - full CRUD use of BaseCrudPanel (C)
public class EquipmentInventoryPanel extends BaseCrudPanel {

    private static final String[] COLUMNS = {
        "Equipment ID", "Name", "Category", "Quantity", "Min Stock", "Condition", "Location",
        "Last Updated", "Stock Status"
    };
    private static final int STATUS_COLUMN = 8;

    private final EquipmentService service = new EquipmentService();
    private final JLabel countLabel = new JLabel(" ");

    public EquipmentInventoryPanel() {
        super("Equipment Inventory Management", COLUMNS, true, true, true);
        StockRowRenderer.install(getTable(), STATUS_COLUMN);

        // Fixed column widths with a horizontal scroll bar
        getTable().setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < COLUMNS.length; i++) {
            getTable().getColumnModel().getColumn(i).setPreferredWidth(135);
        }
        getFooterBar().setLayout(new GridLayout(2, 1));
        getFooterBar().add(countLabel);
        getFooterBar().add(new JLabel("   Yellow = low stock, pink = out of stock."));

        AttendanceUi.applyStandardFont(this);
        refresh();   // last statement of the constructor (team agreement 17.3)
    }

    // OOP: polymorphism - BaseCrudPanel calls this override to fill the table
    @Override
    protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        try {
            for (Equipment equipment : service.search(keyword)) {
                rows.add(toRow(equipment));
            }
            countLabel.setText(rows.size() + " item(s).");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
        return rows;
    }

    @Override
    protected void onAdd() {
        boolean saved = EquipmentFormDialog.open(this, "Add Equipment", null);
        if (saved) {
            Dialogs.success(this, "Equipment added successfully.");
            refresh();
        }
    }

    @Override
    protected void onUpdate(String selectedId) {
        if (selectedId == null) {
            Dialogs.error(this, "Please select an equipment item first.");
            return;
        }
        Equipment existing = service.findById(selectedId);
        if (existing == null) {
            Dialogs.error(this, "Equipment " + selectedId + " was not found.");
            refresh();
            return;
        }
        boolean saved = EquipmentFormDialog.open(this, "Update Equipment", existing);
        if (saved) {
            Dialogs.success(this, "Equipment updated successfully.");
            refresh();
        }
    }

    /** The base class has already asked "Are you sure you want to delete this record?". */
    @Override
    protected void onDelete(String selectedId) {
        if (selectedId == null) {
            Dialogs.error(this, "Please select an equipment item first.");
            return;
        }
        try {
            service.delete(selectedId);
            Dialogs.success(this, "Equipment deleted successfully.");
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
        refresh();
    }

    /** One table row. */
    static Object[] toRow(Equipment equipment) {
        return new Object[] {
            equipment.getId(),
            equipment.getName(),
            equipment.getCategory().getDisplayName(),
            equipment.getQuantity(),
            equipment.getMinStock(),
            equipment.getCondition().getDisplayName(),
            equipment.getLocation(),
            DateUtil.formatDate(equipment.getLastUpdated()),
            equipment.getStockStatus().getLabel()
        };
    }
}
