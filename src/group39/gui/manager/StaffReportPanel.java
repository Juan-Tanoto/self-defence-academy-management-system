package group39.gui.manager;

import group39.model.AccountStatus;
import group39.model.Role;
import group39.model.User;
import group39.service.UserService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;

// Displays staff records and active staff totals
public class StaffReportPanel extends JPanel {
    private static final Role[] STAFF_ROLES = {
        Role.ADMINISTRATOR, Role.INSTRUCTOR, Role.FACILITIES_OFFICER, Role.ATTENDANCE_OFFICER
    };

    private final UserService userService;

    public StaffReportPanel() {
        userService = new UserService();
        initComponents();
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        table.getTableHeader().setFont(table.getFont());
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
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

    // Retrieves staff records and filters them by role and keyword
    private List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        String search = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        Role selectedRole = selectedRole();
        int[] activeTotals = new int[STAFF_ROLES.length];

        for (int i = 0; i < STAFF_ROLES.length; i++) {
            Role role = STAFF_ROLES[i];
            List<User> users = userService.findByRole(role);
            for (User user : users) {
                // Counts active staff independently of the selected filters
                if (user.getStatus() == AccountStatus.ACTIVE) activeTotals[i]++;
                if (selectedRole != null && user.getRole() != selectedRole) continue;
                String roleName = role.getDisplayName();
                String[] values = {user.getUserId(), user.getFullName(), roleName,
                        user.getPhone(), user.getEmail(), user.getStatus().name()};
                boolean matches = search.isEmpty();
                for (String value : values) {
                    if (value != null && value.toLowerCase(Locale.ROOT).contains(search)) matches = true;
                }
                if (matches) rows.add(new Object[]{values[0], values[1], values[2], values[3], values[4], values[5]});
            }
        }

        totalsLabel.setText("ACTIVE — Administrators: " + activeTotals[0]
                + "   |   Instructors: " + activeTotals[1]
                + "   |   Facilities Officers: " + activeTotals[2]
                + "   |   Attendance Officers: " + activeTotals[3]);
        return rows;
    }
    
    // Converts the selected filter into a role or null for all roles
    private Role selectedRole() {
        int index = roleFilter.getSelectedIndex();
        return index <= 0 ? null : STAFF_ROLES[index - 1];
    }
    
    private void onReset() {
        roleFilter.setSelectedIndex(0);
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
        filterLabel = new javax.swing.JLabel();
        roleFilter = new javax.swing.JComboBox<>();
        tableScrollPane = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        footerBar = new javax.swing.JPanel();
        totalsLabel = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout(0, 10));
        topPanel.setLayout(new java.awt.BorderLayout(0, 8));
        add(topPanel, java.awt.BorderLayout.NORTH);
        heading.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        heading.setText("Staff Report");
        topPanel.add(heading, java.awt.BorderLayout.NORTH);
        filterBar.setLayout(new java.awt.FlowLayout(0, 6, 4));
        topPanel.add(filterBar, java.awt.BorderLayout.CENTER);
        searchLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        searchLabel.setText("Search:");
        filterBar.add(searchLabel);
        searchField.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        searchField.setColumns(12);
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
        filterLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        filterLabel.setText("Role:");
        filterBar.add(filterLabel);
        roleFilter.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        roleFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"All Staff Roles", "Administrator", "Instructor", "Facilities Officer", "Attendance Officer"}));
        roleFilter.addActionListener(this::roleFilterActionPerformed);
        filterBar.add(roleFilter);
        add(tableScrollPane, java.awt.BorderLayout.CENTER);
        table.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Staff ID", "Full Name", "Role", "Phone", "Email", "Status"}) {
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
        footerBar.setLayout(new java.awt.FlowLayout(0, 8, 5));
        add(footerBar, java.awt.BorderLayout.SOUTH);
        totalsLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        totalsLabel.setText("Active staff totals");
        footerBar.add(totalsLabel);
    }// </editor-fold>//GEN-END:initComponents

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        refresh();
    }//GEN-LAST:event_searchFieldActionPerformed

    private void searchButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchButtonActionPerformed
        refresh();
    }//GEN-LAST:event_searchButtonActionPerformed

    private void resetButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetButtonActionPerformed
        searchField.setText("");
        onReset();
        refresh();
    }//GEN-LAST:event_resetButtonActionPerformed

    private void roleFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_roleFilterActionPerformed
        refresh();
    }//GEN-LAST:event_roleFilterActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel filterBar;
    private javax.swing.JLabel filterLabel;
    private javax.swing.JPanel footerBar;
    private javax.swing.JLabel heading;
    private javax.swing.JButton resetButton;
    private javax.swing.JComboBox<String> roleFilter;
    private javax.swing.JButton searchButton;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JTable table;
    private javax.swing.JScrollPane tableScrollPane;
    private javax.swing.JPanel topPanel;
    private javax.swing.JLabel totalsLabel;
    // End of variables declaration//GEN-END:variables
}
