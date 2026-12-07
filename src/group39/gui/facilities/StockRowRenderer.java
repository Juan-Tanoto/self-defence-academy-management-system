package group39.gui.facilities;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import group39.model.StockStatus;

/**
 * Colours the whole row by its "Stock Status" column: LOW = yellow, OUT OF STOCK = pink.
 */
// OOP: inheritance + polymorphism - overrides DefaultTableCellRenderer.getTableCellRendererComponent()
final class StockRowRenderer extends DefaultTableCellRenderer {

    static final Color LOW_COLOR = new Color(255, 241, 168);
    static final Color OUT_COLOR = new Color(255, 205, 210);

    private final int statusColumn;

    private StockRowRenderer(int statusColumn) {
        this.statusColumn = statusColumn;
    }

    /** Installs the renderer for every column type the table may report. */
    static void install(JTable table, int statusColumn) {
        StockRowRenderer renderer = new StockRowRenderer(statusColumn);
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);
        table.setDefaultRenderer(Integer.class, renderer);
    }

    // Swing calls this method for every cell it draws
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
            int modelRow = table.convertRowIndexToModel(row);
            Object status = table.getModel().getValueAt(modelRow, statusColumn);
            if (StockStatus.OUT.getLabel().equals(status)) {
                cell.setBackground(OUT_COLOR);
            } else if (StockStatus.LOW.getLabel().equals(status)) {
                cell.setBackground(LOW_COLOR);
            } else {
                cell.setBackground(table.getBackground());
            }
        }
        return cell;
    }
}
