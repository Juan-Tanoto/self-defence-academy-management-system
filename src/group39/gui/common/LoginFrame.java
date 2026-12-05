package group39.gui.common;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author User
 */
import group39.model.User;
import group39.service.UserService;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final UserService userService = new UserService();

    public LoginFrame() {
        setTitle("SDAMS — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 260);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Self Defence Academy Management System", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(16, 10, 4, 10));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0;
        form.add(new JLabel("Username:"), g);
        g.gridx = 1;
        form.add(usernameField, g);

        g.gridx = 0; g.gridy = 1;
        form.add(new JLabel("Password:"), g);
        g.gridx = 1;
        form.add(passwordField, g);

        add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> handleLogin());
        bottom.add(loginButton);
        add(bottom, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            Dialogs.error(this, "Please enter both username and password.");
            return;
        }

        try {
            // Check Person D's UserService.java for the exact method name (e.g., authenticate or login)
            User user = userService.authenticate(username, password);
            if (user == null) {
                Dialogs.error(this, "Invalid username or password.");
                return;
            }
            dispose();
            // Check Person D's User.java for the exact dashboard method name (e.g., openDashboard)
            user.openDashboard();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
