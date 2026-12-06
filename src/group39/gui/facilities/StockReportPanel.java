package group39.gui.facilities;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import group39.gui.attendance.AttendanceUi;
import group39.gui.attendance.ComboOption;
import group39.gui.common.BaseCrudPanel;
import group39.gui.common.Dialogs;
import group39.model.Equipment;
import group39.model.EquipmentCategory;
import group39.service.EquipmentService;

/**
 * "Equipment Inventory Stock Reports": read-only stock overview, filtered by equipment ID, name, category
 * and "needs restock". Totals are shown under the table.
 */
// OOP: inheritance - read-only use of BaseCrudPanel
public class StockReportPanel extends BaseCrudPanel {

    private static final String[] COLUMNS = {
        "Equipment ID", "Name", "Category", "Quantity", "Min Stock", "Condition", "Stock Status"
    };
    private static final int STATUS_COLUMN = 6;

    private final EquipmentService service = new EquipmentService();
    private final JTextField idField = new JTextField(8);
    private final JTextField nameField = new JTextField(12);
    private final JComboBox<ComboOption> categoryCombo = new JComboBox<>();
    private final JCheckBox restockOnly = new JCheckBox("Needs restock only");
    private final JLabel summaryLabel = new JLabel(" ");

    public StockReportPanel() {
        super("Equipment Inventory Stock Reports", COLUMNS, false, false, false);
        categoryCombo.addItem(ComboOption.all());
        for (EquipmentCategory category : EquipmentCategory.values()) {
            categoryCombo.addItem(new ComboOption(category.name(), category.getDisplayName()));
        }

        // Filters: two rows
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        firstRow.add(new JLabel("Equipment ID:"));
        firstRow.add(idField);
        firstRow.add(new JLabel("Name:"));
        firstRow.add(nameField);
        JPanel secondRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        secondRow.add(new JLabel("Category:"));
        secondRow.add(categoryCombo);
        secondRow.add(restockOnly);
        getFilterBar().setLayout(new GridLayout(2, 1));
        getFilterBar().add(firstRow);
        getFilterBar().add(secondRow);
        getFooterBar().setLayout(new BorderLayout());
        getFooterBar().add(summaryLabel);

        // Row colours and fixed column widths with a horizontal scroll bar
        StockRowRenderer.install(getTable(), STATUS_COLUMN);
        getTable().setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < COLUMNS.length; i++) {
            getTable().getColumnModel().getColumn(i).setPreferredWidth(130);
        }

        AttendanceUi.applyStandardFont(this);
        refresh();   // last statement of the constructor (team agreement 17.3)
    }

    // OOP: polymorphism - BaseCrudPanel calls this override to fill the table
    @Override
    protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        try {
            if (idField.getText().indexOf('|') >= 0 || nameField.getText().indexOf('|') >= 0) {
                throw new IllegalArgumentException("Filters must not contain the '|' character.");
            }
            String keywordLower = "";
            if (keyword != null) {
                keywordLower = keyword.trim().toLowerCase(Locale.ROOT);
            }
            EquipmentCategory category = null;
            String selectedCategory = ComboOption.selectedValue(categoryCombo);
            if (selectedCategory != null) {
                category = EquipmentCategory.valueOf(selectedCategory);
            }

            // Step 1: apply the filters, then the search keyword
            List<Equipment> items = new ArrayList<>();
            for (Equipment equipment : service.filterStock(idField.getText(), nameField.getText(),
                    category, restockOnly.isSelected())) {
                String searchText = equipment.getId() + " " + equipment.getName() + " "
                        + equipment.getCategory().getDisplayName() + " " + equipment.getLocation();
                if (keywordLower.isEmpty() || searchText.toLowerCase(Locale.ROOT).contains(keywordLower)) {
                    items.add(equipment);
                }
            }

            // Step 2: turn the items into table rows and show the totals
            for (Equipment equipment : items) {
                rows.add(toRow(equipment));
            }
            summaryLabel.setText(service.summarize(items).toString());
        } catch (IllegalArgumentException ex) {
            summaryLabel.setText(" ");
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            summaryLabel.setText(" ");
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
        return rows;
    }

    @Override
    protected void onReset() {
        idField.setText("");
        nameField.setText("");
        categoryCombo.setSelectedIndex(0);
        restockOnly.setSelected(false);
    }

    /** One table row. */
    private static Object[] toRow(Equipment equipment) {
        return new Object[] {
            equipment.getId(),
            equipment.getName(),
            equipment.getCategory().getDisplayName(),
            equipment.getQuantity(),
            equipment.getMinStock(),
            equipment.getCondition().getDisplayName(),
            equipment.getStockStatus().getLabel()
        };
    }
}
