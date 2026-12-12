package group39.gui.manager;

import javax.swing.JPanel;
import group39.gui.common.Dialogs;
import group39.model.Administrator;
import group39.model.Role;
import group39.model.User;
import group39.service.UserService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.SwingUtilities;

// Allows the manager to manage administrator accounts
public class ManageAdministratorsPanel extends JPanel {
    private final UserService users = new UserService();

    public ManageAdministratorsPanel() {
        initComponents();
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        table.getTableHeader().setFont(table.getFont());
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        refresh();
    }

    // Reloads the table based on the current search keyword
    private void refresh() {
        List<Object[]> rows = loadRows(searchField.getText());
        javax.swing.table.DefaultTableModel model =
                (javax.swing.table.DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    private String getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            Dialogs.error(this, "Please select a record first.");
            return null;
        }
        // Converts the selected row index to account for table sorting
        int modelRow = table.convertRowIndexToModel(viewRow);
        return table.getModel().getValueAt(modelRow, 0).toString();
    }

    // Retrieves administrator accounts and filters them by keyword
    private List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        String search = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        try {
            List<User> accounts = users.findByRole(Role.ADMINISTRATOR);
            for (User account : accounts) {
                String[] row = {account.getUserId(), account.getFullName(), account.getUsername(),
                        account.getPhone(), account.getEmail(), account.getStatus().name()};
                for (String value : row) {
                    if (value.toLowerCase(Locale.ROOT).contains(search)) {
                        rows.add(row);
                        break;
                    }
                }
            }
            recordCount.setText("Showing " + rows.size() + " of " + accounts.size() + " administrator(s)");
        } catch (RuntimeException ex) {
            recordCount.setText("Unable to load administrators");
            Dialogs.error(this, "Unable to load administrators: " + ex.getMessage());
        }
        return rows;
    }

    private void onAdd() {
        openEditor(null);
    }

    private void onUpdate(String selectedId) {
        try {
            User user = users.findById(selectedId);
            if (user instanceof Administrator administrator) {
                openEditor(administrator);
            } else {
                Dialogs.error(this, "Administrator was not found.");
                refresh();
            }
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unable to open administrator: " + ex.getMessage());
        }
    }

    // Reuses the same editor dialog for adding and updating administrators
    private void openEditor(Administrator existing) {
        AdministratorEditorDialog editor = new AdministratorEditorDialog(
                SwingUtilities.getWindowAncestor(this), existing);
        editor.setVisible(true);
        if (editor.isSaved()) {
            refresh();
        }
    }
    
    // Deactivates the account without permanently removing its record
    private void onDelete(String selectedId) {
        try {
            users.deactivateAdministrator(selectedId);
            refresh();
            Dialogs.success(this, "Administrator account deactivated.");
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unable to deactivate administrator: " + ex.getMessage());
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        topPanel = new javax.swing.JPanel();
        heading = new javax.swing.JLabel();
        filterBar = new javax.swing.JPanel();
        searchLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        searchButton = new javax.swing.JButton();
        resetButton = new javax.swing.JButton();
        tableScrollPane = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        footerBar = new javax.swing.JPanel();
        recordCount = new javax.swing.JLabel();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(0, 10));
        topPanel.setLayout(new java.awt.BorderLayout(0, 8));
        add(topPanel, java.awt.BorderLayout.NORTH);
        heading.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        heading.setText("Manage Administrators");
        topPanel.add(heading, java.awt.BorderLayout.NORTH);
        filterBar.setLayout(new java.awt.FlowLayout(0, 6, 4));
        topPanel.add(filterBar, java.awt.BorderLayout.CENTER);
        searchLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        searchLabel.setText("Search:");
        filterBar.add(searchLabel);
        searchField.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        searchField.setColumns(18);
        searchField.addActionListener(this::searchFieldActionPerformed);
        filterBar.add(searchField);
        searchButton.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        searchButton.setText("Search");
        searchButton.addActionListener(this::searchButtonActionPerformed);
        filterBar.add(searchButton);
        resetButton.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        resetButton.setText("Reset");
        resetButton.addActionListener(this::resetButtonActionPerformed);
        filterBar.add(resetButton);
        add(tableScrollPane, java.awt.BorderLayout.CENTER);
        table.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Administrator ID", "Full Name", "Username", "Phone", "Email", "Status"}) {
            @Override
            public Class<?> getColumnClass(int column) {
                return String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tableScrollPane.setViewportView(table);
        footerBar.setLayout(new java.awt.FlowLayout(2, 8, 5));
        add(footerBar, java.awt.BorderLayout.SOUTH);
        recordCount.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        recordCount.setText("Administrator count");
        footerBar.add(recordCount);
        addButton.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        addButton.setText("Add");
        addButton.addActionListener(this::addButtonActionPerformed);
        footerBar.add(addButton);
        updateButton.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        updateButton.setText("Update");
        updateButton.addActionListener(this::updateButtonActionPerformed);
        footerBar.add(updateButton);
        deleteButton.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        deleteButton.setText("Delete");
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        footerBar.add(deleteButton);
    }// </editor-fold>//GEN-END:initComponents

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        refresh();
    }//GEN-LAST:event_searchFieldActionPerformed

    private void searchButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchButtonActionPerformed
        refresh();
    }//GEN-LAST:event_searchButtonActionPerformed

    private void resetButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetButtonActionPerformed
        searchField.setText("");
        refresh();
    }//GEN-LAST:event_resetButtonActionPerformed

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addButtonActionPerformed
        onAdd();
    }//GEN-LAST:event_addButtonActionPerformed

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateButtonActionPerformed
        String id = getSelectedId();
        if (id != null) {
            onUpdate(id);
        }
    }//GEN-LAST:event_updateButtonActionPerformed

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteButtonActionPerformed
        String id = getSelectedId();
        if (id != null && Dialogs.confirmDelete(this)) {
            onDelete(id);
        }
    }//GEN-LAST:event_deleteButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addButton;
    private javax.swing.JButton deleteButton;
    private javax.swing.JPanel filterBar;
    private javax.swing.JPanel footerBar;
    private javax.swing.JLabel heading;
    private javax.swing.JLabel recordCount;
    private javax.swing.JButton resetButton;
    private javax.swing.JButton searchButton;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JTable table;
    private javax.swing.JScrollPane tableScrollPane;
    private javax.swing.JPanel topPanel;
    private javax.swing.JButton updateButton;
    // End of variables declaration//GEN-END:variables
}
