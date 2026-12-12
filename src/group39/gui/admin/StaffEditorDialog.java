package group39.gui.admin;

import group39.gui.common.Dialogs;
import group39.model.Discipline;
import group39.model.Instructor;
import group39.model.Role;
import group39.model.Staff;
import group39.service.UserService;
import java.awt.Window;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.DefaultListCellRenderer;

// Reusable dialog for adding and updating staff accounts
final class StaffEditorDialog extends JDialog {
    private final UserService users;
    private final Staff existing;
    private boolean saved;

    StaffEditorDialog(Window owner, UserService users, Staff existing) {
        super(owner, existing == null ? "Add Staff" : "Update Staff - " + existing.getUserId(),
                ModalityType.APPLICATION_MODAL);
        this.users = users;
        this.existing = existing;
        initComponents();
        getRootPane().setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        lblDialogTitle.setText(getTitle());
        roleBox.setModel(new javax.swing.DefaultComboBoxModel<>(
                ManageStaffPanel.STAFF_ROLES.toArray(Role[]::new)));
        disciplineBox.setModel(new javax.swing.DefaultComboBoxModel<>(Discipline.values()));
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        roleBox.setRenderer((list, role, index, selected, focused) -> renderer.getListCellRendererComponent(
                        list, role == null ? "" : role.getDisplayName(), index, selected, focused));
        
        // Loads existing account details and prevents role changes during updates
        if (existing != null) {
            name.setText(existing.getFullName());
            username.setText(existing.getUsername());
            phone.setText(existing.getPhone());
            email.setText(existing.getEmail());
            roleBox.setSelectedItem(existing.getRole());
            roleBox.setEnabled(false);
        }
        disciplineBox.setSelectedItem(existing instanceof Instructor instructor
                ? instructor.getDiscipline() : null);
        updateDisciplineField();
        roleBox.addActionListener(event -> updateDisciplineField());

        if (existing != null) {
            passwordHintLabel.setText("Leave the password blank to keep the current password.");
        }
        getRootPane().setDefaultButton(btnSave);
        pack();
        setLocationRelativeTo(owner);
    }
    // Enables discipline selection only for instructor accounts
    private void updateDisciplineField() {
        boolean instructor = roleBox.getSelectedItem() == Role.INSTRUCTOR;
        disciplineBox.setEnabled(instructor);
        if (!instructor) {
            disciplineBox.setSelectedItem(null);
        }
    }

    boolean isSaved() {
        return saved;
    }

    // Saves a new or existing staff account through UserService
    private void save() {
        Role role = (Role) roleBox.getSelectedItem();
        Discipline discipline = (Discipline) disciplineBox.getSelectedItem();
        char[] entered = password.getPassword();
        try {
            if (existing == null) {
                users.addStaff(role, username.getText(), new String(entered), name.getText(),
                        phone.getText(), email.getText(), discipline);
            } else {
                users.updateStaff(existing.getUserId(), username.getText(), new String(entered),
                        name.getText(), phone.getText(), email.getText(), discipline);
            }
            saved = true;
            Dialogs.success(this, existing == null ? "Staff account added." : "Staff account updated.");
            dispose();
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Unable to save staff: " + ex.getMessage());
        } finally {
            // Clears the temporary password array from memory
            Arrays.fill(entered, '\0');
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblDialogTitle = new javax.swing.JLabel();
        fieldsPanel = new javax.swing.JPanel();
        lblFullName = new javax.swing.JLabel();
        name = new javax.swing.JTextField();
        lblRole = new javax.swing.JLabel();
        roleBox = new javax.swing.JComboBox<>();
        lblDiscipline = new javax.swing.JLabel();
        disciplineBox = new javax.swing.JComboBox<>();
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

        setDefaultCloseOperation(2);
        getContentPane().setLayout(new java.awt.BorderLayout(0, 10));
        lblDialogTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 20));
        lblDialogTitle.setText("Add Staff");
        getContentPane().add(lblDialogTitle, java.awt.BorderLayout.NORTH);
        fieldsPanel.setLayout(new java.awt.GridLayout(0, 2, 12, 8));
        getContentPane().add(fieldsPanel, java.awt.BorderLayout.CENTER);
        lblFullName.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblFullName.setText("Full Name:");
        fieldsPanel.add(lblFullName);
        name.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        name.setColumns(22);
        fieldsPanel.add(name);
        lblRole.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblRole.setText("Role:");
        fieldsPanel.add(lblRole);
        roleBox.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        fieldsPanel.add(roleBox);
        lblDiscipline.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblDiscipline.setText("Discipline:");
        fieldsPanel.add(lblDiscipline);
        disciplineBox.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        fieldsPanel.add(disciplineBox);
        lblUsername.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblUsername.setText("Username:");
        fieldsPanel.add(lblUsername);
        username.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        username.setColumns(22);
        fieldsPanel.add(username);
        lblPassword.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblPassword.setText("Password:");
        fieldsPanel.add(lblPassword);
        password.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        password.setColumns(22);
        fieldsPanel.add(password);
        lblPhone.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblPhone.setText("Phone:");
        fieldsPanel.add(lblPhone);
        phone.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        phone.setColumns(22);
        fieldsPanel.add(phone);
        lblEmail.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        lblEmail.setText("Email:");
        fieldsPanel.add(lblEmail);
        email.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        email.setColumns(22);
        fieldsPanel.add(email);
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
        save();
    }//GEN-LAST:event_btnSaveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnSave;
    private javax.swing.JPanel buttonPanel;
    private javax.swing.JComboBox<group39.model.Discipline> disciplineBox;
    private javax.swing.JTextField email;
    private javax.swing.JPanel fieldsPanel;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JLabel lblDialogTitle;
    private javax.swing.JLabel lblDiscipline;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFullName;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JTextField name;
    private javax.swing.JPasswordField password;
    private javax.swing.JLabel passwordHintLabel;
    private javax.swing.JTextField phone;
    private javax.swing.JComboBox<group39.model.Role> roleBox;
    private javax.swing.JTextField username;
    // End of variables declaration//GEN-END:variables
}
