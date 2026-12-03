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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Shared abstract base panel for CRUD and report tables across SDAMS.
 * Subclasses implement loadRows() and override onAdd/onUpdate/onDelete/onReset as needed.
 */
public abstract class BaseCrudPanel extends JPanel {

    protected final JTable table;
    protected final DefaultTableModel tableModel;
    protected final JTextField searchField;
    protected final JPanel filterPanel;
    protected final JPanel buttonPanel;
    protected final JLabel statusLabel;

    protected BaseCrudPanel(String title, String[] columns) {
        this(title, columns, true, true, true);
    }

    protected BaseCrudPanel(String title, String[] columns,
                            boolean allowAdd, boolean allowUpdate, boolean allowDelete) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Top section: title + search/filter bar
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");

        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(resetButton);
        topPanel.add(filterPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Center section: read-only JTable
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom section: status label + action buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        statusLabel = new JLabel(" ");
        bottomPanel.add(statusLabel, BorderLayout.WEST);

        buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        if (allowAdd) {
            JButton addButton = new JButton("Add");
            addButton.addActionListener(e -> onAdd());
            buttonPanel.add(addButton);
        }
        if (allowUpdate) {
            JButton updateButton = new JButton("Update");
            updateButton.addActionListener(e -> handleUpdate());
            buttonPanel.add(updateButton);
        }
        if (allowDelete) {
            JButton deleteButton = new JButton("Delete");
            deleteButton.addActionListener(e -> handleDelete());
            buttonPanel.add(deleteButton);
        }
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Search and Reset listeners
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        resetButton.addActionListener(e -> onReset());
    }

    /**
     * Subclasses fetch and return table rows matching the search keyword.
     */
    protected abstract List<Object[]> loadRows(String keyword);

    /**
     * Reloads the table using the current search text.
     * Call this at the end of each subclass constructor (not inside BaseCrudPanel).
     */
    public final void refreshTable() {
        tableModel.setRowCount(0);
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();
        List<Object[]> rows = loadRows(keyword);
        if (rows != null) {
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        }
    }

    /**
     * Returns the ID in column 0 of the selected row, or null if nothing is selected.
     */
    protected String getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object value = tableModel.getValueAt(modelRow, 0);
        return value == null ? null : value.toString();
    }

    private void handleUpdate() {
        String id = getSelectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Please select a record to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        onUpdate(id);
    }

    private void handleDelete() {
        String id = getSelectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Please select a record to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        onDelete(id);
    }

    protected void onAdd() {
        // Override in subclasses that support adding records
    }

    protected void onUpdate(String selectedId) {
        // Override in subclasses that support updating records
    }

    protected void onDelete(String selectedId) {
        // Override in subclasses that support deleting records
    }

    protected void onReset() {
        searchField.setText("");
        refreshTable();
    }
}
