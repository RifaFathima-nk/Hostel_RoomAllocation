package com.hostel.view;

import com.formdev.flatlaf.FlatLightLaf;
import com.hostel.view.admin.AdminDashboard;
import com.hostel.view.student.StudentDashboard;
import com.hostel.view.parent.ParentDashboard;

import javax.swing.*;
import java.awt.*;

public class MainApplication extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    public MainApplication() {
        setTitle("Hostel Management System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize Panels
        LandingPagePanel landingPage = new LandingPagePanel(this);
        LoginPanel loginPanel = new LoginPanel(this);
        RegistrationWizard registrationWizard = new RegistrationWizard(this);

        // Add panels to CardLayout
        mainPanel.add(landingPage, "LANDING");
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(registrationWizard, "REGISTER");

        add(mainPanel);
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

    public void loadStudentDashboard() {
        StudentDashboard studentDashboard = new StudentDashboard(this);
        mainPanel.add(studentDashboard, "STUDENT_DASHBOARD");
        showPanel("STUDENT_DASHBOARD");
    }

    public void loadAdminDashboard() {
        AdminDashboard adminDashboard = new AdminDashboard(this);
        mainPanel.add(adminDashboard, "ADMIN_DASHBOARD");
        showPanel("ADMIN_DASHBOARD");
    }

    public void loadParentDashboard() {
        ParentDashboard parentDashboard = new ParentDashboard(this);
        mainPanel.add(parentDashboard, "PARENT_DASHBOARD");
        showPanel("PARENT_DASHBOARD");
    }

    public static void main(String[] args) {
        // Set modern UI using FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            
            // Customizing specific UI elements globally
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            
            // Global typography and tables
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("Table.rowHeight", 35);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.gridColor", new Color(230, 230, 230));
            UIManager.put("TableHeader.background", new Color(248, 249, 250));
            UIManager.put("TableHeader.foreground", new Color(44, 62, 80));
            UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 14));

        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        SwingUtilities.invokeLater(() -> {
            new MainApplication().setVisible(true);
        });
    }
}
