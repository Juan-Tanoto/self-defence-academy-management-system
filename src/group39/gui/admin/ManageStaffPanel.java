package group39.gui.admin;

import javax.swing.JPanel;
import group39.gui.common.Dialogs;
import group39.model.Instructor;
import group39.model.Role;
import group39.model.Staff;
import group39.model.User;
import group39.service.UserService;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

// Allows the administrator to manage staff accounts
public class ManageStaffPanel extends JPanel {
    static final List<Role> STAFF_ROLES = List.of(
            Role.INSTRUCTOR, Role.FACILITIES_OFFICER, Role.ATTENDANCE_OFFICER);
    private final UserService users = new UserService();

    public ManageStaffPanel() {
        initComponents();
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        table.getTableHeader().setFont(table.getFont());
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {80, 165, 145, 115, 115, 200, 105, 85};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        refresh();
    }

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
        int modelRow = table.convertRowIndexToModel(viewRow);
        return table.getModel().getValueAt(modelRow, 0).toString();
    }

    // Retrieves manageable staff accounts and filters them by keyword
    private List<Object[]> loadRows(String keyword) {
        String query = keyword.trim().toLowerCase(Locale.ROOT);
        List<Object[]> rows = new ArrayList<>();
        try {
            for (Role role : STAFF_ROLES) {
                for (User user : users.findByRole(role)) {
                    // Displays discipline only for instructor accounts
                    String discipline = user instanceof Instructor instructor
                            ? instructor.getDiscipline().name().replace('_', ' ') : "-";
                    String[] row = { user.getUserId(), user.getFullName(), role.getDisplayName(),
                            user.getUsername(), user.getPhone(), user.getEmail(), discipline,
                            user.getStatus().name() };
                    for (String field : row) {
                        if (field.toLowerCase(Locale.ROOT).contains(query)) {
                            rows.add(row);
                            break;
                        }
                    }
                }
            }
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unable to load staff: " + ex.getMessage());
            return new ArrayList<>();
        }
        return rows;
    }

    private void onAdd() {
        openEditor(null);
    }

    private void onUpdate(String selectedId) {
        try {
            User user = users.findById(selectedId);
            if (user instanceof Staff staff && STAFF_ROLES.contains(staff.getRole())) {
                openEditor(staff);
            } else {
                Dialogs.error(this, "Staff account was not found.");
                refresh();
            }
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unable to open staff account: " + ex.getMessage());
        }
    }
    // Reuses the same editor dialog for adding and updating staff
    private void openEditor(Staff staff) {
        StaffEditorDialog editor = new StaffEditorDialog(
                SwingUtilities.getWindowAncestor(this), users, staff);
        editor.setVisible(true);
        if (editor.isSaved()) {
            refresh();
        }
    }

    // Deactivates the staff account without removing its record
    private void onDelete(String selectedId) {
        try {
            users.deactivateStaff(selectedId);
            refresh();
            Dialogs.success(this, "Staff account deactivated.");
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unable to deactivate staff: " + ex.getMessage());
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
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(0, 10));
        topPanel.setLayout(new java.awt.BorderLayout(0, 8));
        add(topPanel, java.awt.BorderLayout.NORTH);
        heading.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        heading.setText("Manage Staff");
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
                new String[] {"Staff ID", "Full Name", "Role", "Username", "Phone", "Email", "Discipline", "Status"}) {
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
