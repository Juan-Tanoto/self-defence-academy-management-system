package group39.gui.admin;

import javax.swing.JPanel;
import group39.gui.common.Dialogs;
import group39.model.Payment;
import group39.model.Role;
import group39.model.User;
import group39.service.PaymentService;
import group39.service.UserService;
import group39.util.DateUtil;
import group39.util.FormatUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JTable;

// Displays read-only payment records for administrators
public class PaymentRecordsPanel extends JPanel {
    private static final String ALL_STATUSES = "All";
    public PaymentRecordsPanel() {
        initComponents();
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        table.getTableHeader().setFont(table.getFont());
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {95, 90, 90, 150, 90, 115, 125, 100};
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

    private List<Object[]> loadRows(String keyword) {
        String query = keyword.trim().toLowerCase(Locale.ROOT);
        String selectedStatus = (String) statusFilter.getSelectedItem();
        List<Object[]> rows = new ArrayList<>();
        try {
            // Maps student IDs to names including inactive students
            Map<String, String> studentNames = new HashMap<>();
            for (User student : new UserService().findByRole(Role.STUDENT)) {
                studentNames.put(student.getUserId().toUpperCase(Locale.ROOT), student.getFullName());
            }
            // Retrieves payment records and applies the selected status filter
            for (Payment payment : new PaymentService().getAllPayments()) {
                String status = payment.getStatus().name();
                if (!ALL_STATUSES.equals(selectedStatus) && !status.equals(selectedStatus)) {
                    continue;
                }

                String studentId = payment.getStudentId();
                String studentName = studentNames.getOrDefault(studentId.toUpperCase(Locale.ROOT), "-");
                String[] row = {payment.getPaymentId(), payment.getBookingId(), studentId,
                    studentName, FormatUtil.money(payment.getAmount()), DateUtil.formatDate(payment.getPaymentDate()),
                    payment.getMethod().name().replace('_', ' '), status};
                // Includes records that match the search keyword
                for (String field : row) {
                    if (field.toLowerCase(Locale.ROOT).contains(query)) {
                        rows.add(row);
                        break;
                    }
                }
            }
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unable to load payment records: " + ex.getMessage());
        }
        return rows;
    }

    private void onReset() {
        statusFilter.setSelectedItem(ALL_STATUSES);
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
        statusFilter = new javax.swing.JComboBox<>();
        tableScrollPane = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout(0, 10));
        topPanel.setLayout(new java.awt.BorderLayout(0, 8));
        add(topPanel, java.awt.BorderLayout.NORTH);
        heading.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        heading.setText("Payment Records");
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
        filterLabel.setText("Status:");
        filterBar.add(filterLabel);
        statusFilter.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        statusFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"All", "PAID", "REFUNDED"}));
        statusFilter.addActionListener(this::statusFilterActionPerformed);
        filterBar.add(statusFilter);
        add(tableScrollPane, java.awt.BorderLayout.CENTER);
        table.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {},
                new String[] {"Payment ID", "Booking ID", "Student ID", "Student Name", "Amount", "Payment Date", "Method", "Status"}) {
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

    private void statusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_statusFilterActionPerformed
        refresh();
    }//GEN-LAST:event_statusFilterActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel filterBar;
    private javax.swing.JLabel filterLabel;
    private javax.swing.JLabel heading;
    private javax.swing.JButton resetButton;
    private javax.swing.JButton searchButton;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchLabel;
    private javax.swing.JComboBox<String> statusFilter;
    private javax.swing.JTable table;
    private javax.swing.JScrollPane tableScrollPane;
    private javax.swing.JPanel topPanel;
    // End of variables declaration//GEN-END:variables
}
