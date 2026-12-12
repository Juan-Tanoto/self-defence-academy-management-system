package group39.gui.manager;

import group39.gui.common.Dialogs;
import group39.model.Administrator;
import group39.service.UserService;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.event.ActionEvent;
import javax.swing.JDialog;

// Reusable dialog for adding and updating administrator accounts
public class AdministratorEditorDialog extends JDialog {
    private final Administrator existing;
    private final UserService userService;
    private boolean saved;

    public AdministratorEditorDialog(Window owner, Administrator existing) {
        super(owner, existing == null ? "Add Administrator" : "Update Administrator",
                Dialog.ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        this.userService = new UserService();
        initComponents();
        getRootPane().setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 18, 14, 18));
        setResizable(false);

        // Fills the form with existing account details when updating
        if (existing != null) {
            usernameField.setText(existing.getUsername());
            fullNameField.setText(existing.getFullName());
            phoneField.setText(existing.getPhone());
            emailField.setText(existing.getEmail());
            passwordHintLabel.setText("Leave password blank to keep the current password.");
            lblDialogTitle.setText("Update Administrator");
        } else {
            passwordHintLabel.setText("Password must contain at least 6 characters.");
        }
        getRootPane().setDefaultButton(btnSave);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() { 
        return saved; 
    }

    // Collects form inputs and saves the account through UserService
    private void saveAdministrator(ActionEvent evt) {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String fullName = fullNameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        try {
            // Determines whether to create or update an administrator
            if (existing == null) {
                userService.addAdministrator(username, password, fullName, phone, email);
                Dialogs.success(this, "Administrator added successfully.");
            } else {
                userService.updateAdministrator(existing.getUserId(), username, password,
                        fullName, phone, email);
                Dialogs.success(this, "Administrator updated successfully.");
            }
            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblDialogTitle = new javax.swing.JLabel();
        fieldsPanel = new javax.swing.JPanel();
        lblUsername = new javax.swing.JLabel();
        usernameField = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        passwordField = new javax.swing.JPasswordField();
        lblFullName = new javax.swing.JLabel();
        fullNameField = new javax.swing.JTextField();
        lblPhone = new javax.swing.JLabel();
        phoneField = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        emailField = new javax.swing.JTextField();
        footerPanel = new javax.swing.JPanel();
        passwordHintLabel = new javax.swing.JLabel();
        buttonPanel = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setDefaultCloseOperation(2);
        getContentPane().setLayout(new java.awt.BorderLayout(0, 10));
        lblDialogTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        lblDialogTitle.setText("Add Administrator");
        getContentPane().add(lblDialogTitle, java.awt.BorderLayout.NORTH);
        fieldsPanel.setLayout(new java.awt.GridLayout(0, 2, 12, 8));
        getContentPane().add(fieldsPanel, java.awt.BorderLayout.CENTER);
        lblUsername.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblUsername.setText("Username:");
        fieldsPanel.add(lblUsername);
        usernameField.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        usernameField.setColumns(22);
        fieldsPanel.add(usernameField);
        lblPassword.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblPassword.setText("Password:");
        fieldsPanel.add(lblPassword);
        passwordField.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        passwordField.setColumns(22);
        fieldsPanel.add(passwordField);
        lblFullName.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblFullName.setText("Full Name:");
        fieldsPanel.add(lblFullName);
        fullNameField.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        fullNameField.setColumns(22);
        fieldsPanel.add(fullNameField);
        lblPhone.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblPhone.setText("Phone:");
        fieldsPanel.add(lblPhone);
        phoneField.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        phoneField.setColumns(22);
        fieldsPanel.add(phoneField);
        lblEmail.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblEmail.setText("Email:");
        fieldsPanel.add(lblEmail);
        emailField.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        emailField.setColumns(22);
        fieldsPanel.add(emailField);
        footerPanel.setLayout(new java.awt.BorderLayout(0, 6));
        getContentPane().add(footerPanel, java.awt.BorderLayout.SOUTH);
        passwordHintLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        passwordHintLabel.setText("Password must have at least 6 characters.");
        footerPanel.add(passwordHintLabel, java.awt.BorderLayout.NORTH);
        buttonPanel.setLayout(new java.awt.FlowLayout(2, 8, 0));
        footerPanel.add(buttonPanel, java.awt.BorderLayout.SOUTH);
        btnCancel.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        btnCancel.setText("Cancel");
        btnCancel.addActionListener(this::btnCancelActionPerformed);
        buttonPanel.add(btnCancel);
        btnSave.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        btnSave.setText("Save");
        btnSave.addActionListener(this::btnSaveActionPerformed);
        buttonPanel.add(btnSave);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        saveAdministrator(evt);
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JTextField emailField;
    private javax.swing.JPanel fieldsPanel;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JTextField fullNameField;
    private javax.swing.JLabel lblDialogTitle;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFullName;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JLabel passwordHintLabel;
    private javax.swing.JTextField phoneField;
    private javax.swing.JTextField usernameField;
    // End of variables declaration//GEN-END:variables
}
