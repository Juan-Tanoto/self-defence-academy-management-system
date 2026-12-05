/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package group39.gui.common;

/**
 *
 * @author User
 */
import group39.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Shared abstract base window for all role dashboards in SDAMS.
 */
public abstract class BaseDashboard extends JFrame {

    private final User user;
    private final JPanel menuPanel = new JPanel();
    private final JPanel contentPanel = new JPanel(new BorderLayout());

    protected BaseDashboard(User user) {
        this.user = user;
        String role = user.getRole().getDisplayName();

        setTitle("SDAMS - " + role + " - " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header bar
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(45, 52, 64));
        top.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel heading = new JLabel("SDAMS  |  " + role + " Dashboard");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setForeground(Color.WHITE);
        top.add(heading, BorderLayout.WEST);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);

        JLabel userLabel = new JLabel(user.getFullName());
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(event -> onLogout());

        rightHeader.add(userLabel);
        rightHeader.add(logoutButton);
        top.add(rightHeader, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Sidebar menu
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        menuPanel.setPreferredSize(new Dimension(220, 0));
        menuPanel.setBackground(new Color(240, 242, 245));
        add(menuPanel, BorderLayout.WEST);

        // Center content area
        contentPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(contentPanel, BorderLayout.CENTER);
    }

    protected final void addMenuItem(String label, Supplier<? extends JPanel> panelFactory) {
        JButton button = new JButton(label);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setFocusPainted(false);
        button.addActionListener(event -> showPanel(panelFactory.get()));

        menuPanel.add(button);
        menuPanel.add(Box.createVerticalStrut(8));

        if (menuPanel.getComponentCount() == 2) {
            showPanel(panelFactory.get());
        }
    }

    private void showPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    protected final User getUser() {
        return user;
    }

    protected void onLogout() {
        if (Dialogs.confirm(this, "Are you sure you want to log out?")) {
            dispose();
        }
    }
}
