package group39.gui.manager;

import group39.gui.common.Dialogs;
import group39.gui.common.LoginFrame;
import group39.model.Manager;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

// Provides navigation between manager features
public class ManagerDashboard extends JFrame {
    private final Manager user;

    public ManagerDashboard(Manager user) {
        this.user = user;
        initComponents();
        setTitle("SDAMS - " + user.getRole().getDisplayName() + " - " + user.getFullName());
        userLabel.setText(user.getFullName());
        setSize(1000, 650);
        setLocationRelativeTo(null);

        // Displays Manage Administrators as the default page
        showPanel(new ManageAdministratorsPanel());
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
        btnManageAdministrators = new javax.swing.JButton();
        btnStaffReport = new javax.swing.JButton();
        btnRevenueReport = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(850, 550));
        setPreferredSize(new java.awt.Dimension(1000, 650));
        getContentPane().setLayout(new java.awt.BorderLayout(0, 10));

        headerPanel.setBackground(new java.awt.Color(45, 52, 64));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));
        headerPanel.setLayout(new java.awt.BorderLayout(12, 0));

        heading.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        heading.setText("SDAMS  |  Manager Dashboard");
        heading.setForeground(new java.awt.Color(255, 255, 255));
        headerPanel.add(heading, java.awt.BorderLayout.CENTER);

        accountPanel.setOpaque(false);
        accountPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        userLabel.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        userLabel.setText("Manager");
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

        btnManageAdministrators.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnManageAdministrators.setText("Manage Administrators");
        btnManageAdministrators.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageAdministratorsActionPerformed(evt);
            }
        });
        menuPanel.add(btnManageAdministrators);

        btnStaffReport.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnStaffReport.setText("Staff Report");
        btnStaffReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStaffReportActionPerformed(evt);
            }
        });
        menuPanel.add(btnStaffReport);

        btnRevenueReport.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnRevenueReport.setText("Revenue Report");
        btnRevenueReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRevenueReportActionPerformed(evt);
            }
        });
        menuPanel.add(btnRevenueReport);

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

    private void btnManageAdministratorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageAdministratorsActionPerformed
        showPanel(new ManageAdministratorsPanel());
    }//GEN-LAST:event_btnManageAdministratorsActionPerformed

    private void btnStaffReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffReportActionPerformed
        showPanel(new StaffReportPanel());
    }//GEN-LAST:event_btnStaffReportActionPerformed

    private void btnRevenueReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevenueReportActionPerformed
        showPanel(new RevenueReportPanel(user));
    }//GEN-LAST:event_btnRevenueReportActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel accountPanel;
    private javax.swing.JButton btnManageAdministrators;
    private javax.swing.JButton btnRevenueReport;
    private javax.swing.JButton btnStaffReport;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel heading;
    private javax.swing.JButton logoutButton;
    private javax.swing.JPanel menuPanel;
    private javax.swing.JPanel sidebar;
    private javax.swing.JLabel userLabel;
    // End of variables declaration//GEN-END:variables
}
