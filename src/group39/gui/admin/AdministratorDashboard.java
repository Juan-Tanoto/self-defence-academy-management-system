package group39.gui.admin;

import group39.gui.common.Dialogs;
import group39.gui.common.LoginFrame;
import group39.model.Administrator;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

// Provides navigation between administrator features
public class AdministratorDashboard extends JFrame {
    private final Administrator user;

    public AdministratorDashboard(Administrator user) {
        this.user = user;
        initComponents();
        setTitle("SDAMS - " + user.getRole().getDisplayName() + " - " + user.getFullName());
        userLabel.setText(user.getFullName());
        setSize(1000, 650);
        setLocationRelativeTo(null);
        // Displays Manage Staff as the default page
        showPanel(new ManageStaffPanel());
    }
    
    // Replaces the current content panel without reopening the dashboard
    private void showPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        heading = new javax.swing.JLabel();
        accountPanel = new javax.swing.JPanel();
        userLabel = new javax.swing.JLabel();
        logoutButton = new javax.swing.JButton();
        sidebar = new javax.swing.JPanel();
        menuPanel = new javax.swing.JPanel();
        btnManageStaff = new javax.swing.JButton();
        btnManageStudents = new javax.swing.JButton();
        btnPaymentRecords = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(850, 550));
        setPreferredSize(new java.awt.Dimension(1000, 650));
        getContentPane().setLayout(new java.awt.BorderLayout(0, 10));

        headerPanel.setBackground(new java.awt.Color(45, 52, 64));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));
        headerPanel.setLayout(new java.awt.BorderLayout(12, 0));

        heading.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        heading.setText("SDAMS  |  Administrator Dashboard");
        heading.setForeground(new java.awt.Color(255, 255, 255));
        headerPanel.add(heading, java.awt.BorderLayout.CENTER);

        accountPanel.setOpaque(false);
        accountPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        userLabel.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        userLabel.setText("Administrator");
        userLabel.setForeground(new java.awt.Color(255, 255, 255));
        accountPanel.add(userLabel);

        logoutButton.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        logoutButton.setText("Logout");
        logoutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutButtonActionPerformed(evt);
            }
        });
        accountPanel.add(logoutButton);

        headerPanel.add(accountPanel, java.awt.BorderLayout.EAST);

        getContentPane().add(headerPanel, java.awt.BorderLayout.NORTH);

        sidebar.setBackground(new java.awt.Color(240, 242, 245));
        sidebar.setPreferredSize(new java.awt.Dimension(220, 0));
        sidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 10, 12, 10));
        sidebar.setLayout(new java.awt.BorderLayout(0, 0));

        menuPanel.setPreferredSize(new java.awt.Dimension(200, 142));
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new java.awt.GridLayout(0, 1, 0, 8));

        btnManageStaff.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnManageStaff.setText("Manage Staff");
        btnManageStaff.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageStaffActionPerformed(evt);
            }
        });
        menuPanel.add(btnManageStaff);

        btnManageStudents.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnManageStudents.setText("Manage Students");
        btnManageStudents.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageStudentsActionPerformed(evt);
            }
        });
        menuPanel.add(btnManageStudents);

        btnPaymentRecords.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnPaymentRecords.setText("Payment Records");
        btnPaymentRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPaymentRecordsActionPerformed(evt);
            }
        });
        menuPanel.add(btnPaymentRecords);

        sidebar.add(menuPanel, java.awt.BorderLayout.NORTH);

        getContentPane().add(sidebar, java.awt.BorderLayout.WEST);

        contentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contentPanel.setLayout(new java.awt.BorderLayout(0, 0));
        getContentPane().add(contentPanel, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void logoutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutButtonActionPerformed
        if (Dialogs.confirm(this, "Are you sure you want to log out?")) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }//GEN-LAST:event_logoutButtonActionPerformed

    private void btnManageStaffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageStaffActionPerformed
        showPanel(new ManageStaffPanel());
    }//GEN-LAST:event_btnManageStaffActionPerformed

    private void btnManageStudentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageStudentsActionPerformed
        showPanel(new ManageStudentsPanel());
    }//GEN-LAST:event_btnManageStudentsActionPerformed

    private void btnPaymentRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaymentRecordsActionPerformed
        showPanel(new PaymentRecordsPanel());
    }//GEN-LAST:event_btnPaymentRecordsActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel accountPanel;
    private javax.swing.JButton btnManageStaff;
    private javax.swing.JButton btnManageStudents;
    private javax.swing.JButton btnPaymentRecords;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel heading;
    private javax.swing.JButton logoutButton;
    private javax.swing.JPanel menuPanel;
    private javax.swing.JPanel sidebar;
    private javax.swing.JLabel userLabel;
    // End of variables declaration//GEN-END:variables
}
