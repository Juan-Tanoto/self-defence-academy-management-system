package group39.gui.admin;

import group39.gui.common.Dialogs;
import group39.model.Student;
import group39.service.UserService;
import java.awt.Dialog;
import java.awt.Window;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;

// Reusable form for adding and updating student accounts
final class StudentEditorForm extends JPanel {
    private final UserService users;
    private final Student existing;
    private JDialog dialog;
    private boolean saved;

    StudentEditorForm(UserService users, Student existing) {
        this.users = users;
        this.existing = existing;
        initComponents();
        setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        // Loads existing student details when updating an account  
        if (existing != null) {
            lblDialogTitle.setText("Update Student - " + existing.getUserId());
            passwordHintLabel.setText("Leave the password blank to keep the current password.");
            fullName.setText(existing.getFullName());
            username.setText(existing.getUsername());
            phone.setText(existing.getPhone());
            email.setText(existing.getEmail());
        }
    }
    // Displays the form in a modal dialog and returns the save result
    boolean showDialog(Window owner) {
        saved = false;
        dialog = new JDialog(owner, lblDialogTitle.getText(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(this);
        dialog.getRootPane().setDefaultButton(btnSave);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return saved;
    }

    private void save() {
        try {
            saveStudent();
            saved = true;
            Dialogs.success(dialog, existing == null ? "Student account added." : "Student account updated.");
            dialog.dispose();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(dialog, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(dialog, "Unable to save student: " + ex.getMessage());
        }
    }
    
    // Creates or updates a student account through UserService
    void saveStudent() {
        char[] entered = password.getPassword();
        try {
            if (existing == null) {
                users.addStudent(username.getText(), new String(entered), fullName.getText(),
                        phone.getText(), email.getText());
            } else {
                users.updateStudent(existing.getUserId(), username.getText(), new String(entered),
                        fullName.getText(), phone.getText(), email.getText());
            }
        } finally {
            Arrays.fill(entered, '\0');
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDialogTitle = new javax.swing.JLabel();
        fieldsPanel = new javax.swing.JPanel();
        lblFullName = new javax.swing.JLabel();
        fullName = new javax.swing.JTextField();
        lblUsername = new javax.swing.JLabel();
        username = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        password = new javax.swing.JPasswordField();
        lblPhone = new javax.swing.JLabel();
        phone = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        email = new javax.swing.JTextField();
        footerPanel = new javax.swing.JPanel();
        passwordHintLabel = new javax.swing.JLabel();
        buttonPanel = new javax.swing.JPanel();
        btnCancel = new javax.swing.JButton();
        btnSave = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(0, 10));

        lblDialogTitle.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        lblDialogTitle.setText("Add Student");
        add(lblDialogTitle, java.awt.BorderLayout.NORTH);

        fieldsPanel.setLayout(new java.awt.GridLayout(0, 2, 12, 8));

        lblFullName.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        lblFullName.setText("Full Name:");
        fieldsPanel.add(lblFullName);

        fullName.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        fullName.setColumns(22);
        fieldsPanel.add(fullName);

        lblUsername.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        lblUsername.setText("Username:");
        fieldsPanel.add(lblUsername);

        username.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        username.setColumns(22);
        fieldsPanel.add(username);

        lblPassword.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        lblPassword.setText("Password:");
        fieldsPanel.add(lblPassword);

        password.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        password.setColumns(22);
        fieldsPanel.add(password);

        lblPhone.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        lblPhone.setText("Phone:");
        fieldsPanel.add(lblPhone);

        phone.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        phone.setColumns(22);
        fieldsPanel.add(phone);

        lblEmail.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        lblEmail.setText("Email:");
        fieldsPanel.add(lblEmail);

        email.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        email.setColumns(22);
        fieldsPanel.add(email);

        add(fieldsPanel, java.awt.BorderLayout.CENTER);

        footerPanel.setLayout(new java.awt.BorderLayout(0, 6));

        passwordHintLabel.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        passwordHintLabel.setText("Password must have at least 6 characters.");
        footerPanel.add(passwordHintLabel, java.awt.BorderLayout.NORTH);

        buttonPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnCancel.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnCancel.setText("Cancel");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });
        buttonPanel.add(btnCancel);

        btnSave.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnSave.setText("Save");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });
        buttonPanel.add(btnSave);

        footerPanel.add(buttonPanel, java.awt.BorderLayout.SOUTH);

        add(footerPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dialog.dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        save();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JTextField email;
    private javax.swing.JPanel fieldsPanel;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JTextField fullName;
    private javax.swing.JLabel lblDialogTitle;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFullName;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPasswordField password;
    private javax.swing.JLabel passwordHintLabel;
    private javax.swing.JTextField phone;
    private javax.swing.JTextField username;
    // End of variables declaration//GEN-END:variables
}
