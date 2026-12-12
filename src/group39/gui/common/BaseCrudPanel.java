/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.gui.common;

/**
 *
 * @author User
 */
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Shared abstract base panel for CRUD and report tables across SDAMS.
 */

// OOP: abstraction - reusable CRUD table layout with search bar, table, and action buttons

public abstract class BaseCrudPanel extends JPanel {

    private final JTextField searchField = new JTextField(24);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final JPanel footerBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));

    protected BaseCrudPanel(String title, String[] columnNames,
                            boolean canAdd, boolean canUpdate, boolean canDelete) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.add(heading, BorderLayout.NORTH);

        filterBar.add(new JLabel("Search:"));
        filterBar.add(searchField);
        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");
        filterBar.add(searchButton);
        filterBar.add(resetButton);
        north.add(filterBar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (canAdd) {
            JButton addButton = new JButton("Add");
            addButton.addActionListener(event -> onAdd());
            footerBar.add(addButton);
        }
        if (canUpdate) {
            JButton updateButton = new JButton("Update");
            updateButton.addActionListener(event -> {
                String id = getSelectedId();
                if (id == null) {
                    Dialogs.error(this, "Please select a record first.");
                } else {
                    onUpdate(id);
                }
            });
            footerBar.add(updateButton);
        }
        if (canDelete) {
            JButton deleteButton = new JButton("Delete");
            deleteButton.addActionListener(event -> {
                String id = getSelectedId();
                if (id == null) {
                    Dialogs.error(this, "Please select a record first.");
                } else if (Dialogs.confirmDelete(this)) {
                    onDelete(id);
                }
            });
            footerBar.add(deleteButton);
        }
        add(footerBar, BorderLayout.SOUTH);

        searchButton.addActionListener(event -> refresh());
        searchField.addActionListener(event -> refresh());
        resetButton.addActionListener(event -> {
            searchField.setText("");
            onReset();
            refresh();
        });
    }

    
    // Subclasses supply their own filtered table rows
    
    protected abstract List<Object[]> loadRows(String keyword);

    protected void onAdd() {
    }

    protected void onUpdate(String selectedId) {
    }

    protected void onDelete(String selectedId) {
    }

    protected void onReset() {
    }

    
    // Template method: reloads the table using the subclass implementation of loadRows()
    
    protected final void refresh() {
        List<Object[]> rows = loadRows(searchField.getText());
        tableModel.setRowCount(0);
        if (rows != null) {
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        }
    }

    protected final String getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object value = tableModel.getValueAt(modelRow, 0);
        return value == null ? null : value.toString();
    }

    protected final JPanel getFilterBar() {
        return filterBar;
    }

    protected final JPanel getFooterBar() {
        return footerBar;
    }

    protected final JTable getTable() {
        return table;
    }
}
