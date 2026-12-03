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
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Shared abstract base window for all role dashboards in SDAMS.
 * Subclasses call addMenuItem() in their constructor to register role-specific panels.
 */
public abstract class BaseDashboard extends JFrame {

    protected final User currentUser;
    private final JPanel sidebarPanel;
    private final JPanel contentPanel;
    private final CardLayout cardLayout;
    private boolean firstPanelAdded = false;

    protected BaseDashboard(String title, User currentUser) {
        this.currentUser = currentUser;

        setTitle("SDAMS — " + title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top header bar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        headerPanel.setBackground(new Color(45, 52, 64));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setOpaque(false);

        // Replace with currentUser.getName() if User.java exposes a name getter
        String userText = currentUser == null ? "Guest" : currentUser.getClass().getSimpleName();
        JLabel userLabel = new JLabel("Logged in: " + userText);
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> onLogout());

        userPanel.add(userLabel);
        userPanel.add(logoutButton);
        headerPanel.add(userPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Left navigation sidebar
        JPanel sidebarWrapper = new JPanel(new BorderLayout());
        sidebarWrapper.setPreferredSize(new Dimension(220, 0));
        sidebarWrapper.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        sidebarWrapper.setBackground(new Color(240, 242, 245));

        sidebarPanel = new JPanel(new GridLayout(0, 1, 0, 8));
        sidebarPanel.setOpaque(false);
        sidebarWrapper.add(sidebarPanel, BorderLayout.NORTH);

        add(sidebarWrapper, BorderLayout.WEST);

        // Center content area (switches panels via CardLayout)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * Adds a navigation button to the sidebar and links it to the given panel.
     */
    protected final void addMenuItem(String label, JPanel panel) {
        contentPanel.add(panel, label);

        JButton navButton = new JButton(label);
        navButton.setFocusPainted(false);
        navButton.addActionListener(e -> showPanel(label));
        sidebarPanel.add(navButton);

        if (!firstPanelAdded) {
            cardLayout.show(contentPanel, label);
            firstPanelAdded = true;
        }

        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    /**
     * Switches the active center view to the panel registered under the given label.
     */
    protected final void showPanel(String label) {
        cardLayout.show(contentPanel, label);
    }

    /**
     * Handles logout. Once LoginFrame is implemented, open new LoginFrame().setVisible(true) here.
     */
    protected void onLogout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
}
