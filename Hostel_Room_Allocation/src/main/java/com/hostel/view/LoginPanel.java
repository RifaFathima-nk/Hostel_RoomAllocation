package com.hostel.view;

import com.hostel.dao.UserDAO;
import com.hostel.model.User;
import com.hostel.util.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPanel extends JPanel {

    private final MainApplication mainApp;
    private final UserDAO userDAO;

    public LoginPanel(MainApplication mainApp) {
        this.mainApp = mainApp;
        this.userDAO = new UserDAO();
        
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Full gradient background
        JPanel backgroundPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(41, 128, 185, 200); // Blue with overlay
                Color color2 = new Color(142, 68, 173, 200); // Purple with overlay
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        backgroundPanel.setOpaque(false);

        // Header with Back button
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JButton backBtn = new JButton("← Back to Home");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setForeground(Color.WHITE);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Back button clicked from LoginPanel");
            mainApp.showPanel("LANDING");
        });
        headerPanel.add(backBtn);
        backgroundPanel.add(headerPanel, BorderLayout.NORTH);

        // Login Form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230), 1, true),
                new EmptyBorder(40, 40, 40, 40)
        ));

        JLabel titleLbl = new JLabel("Welcome Back");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLbl.setBorder(new EmptyBorder(0, 0, 30, 0));

        JTextField userField = new JTextField(20);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JPasswordField passField = new JPasswordField(20);
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(41, 128, 185));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Login button clicked");
            String username = userField.getText();
            String password = new String(passField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                System.out.println("[DEBUG] Login failed: Empty fields");
                JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                System.out.println("[DEBUG] Authenticating user: " + username);
                User user = userDAO.authenticate(username, password);
                if (user != null) {
                    System.out.println("[DEBUG] Authentication successful. Role: " + user.getRole() + ", Status: " + user.getStatus());
                    if ("PENDING".equals(user.getStatus())) {
                        JOptionPane.showMessageDialog(this, "Your account is pending approval by the admin.", "Pending Approval", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    
                    SessionManager.login(user);
                    userField.setText("");
                    passField.setText("");
                    
                    if ("ADMIN".equals(user.getRole())) {
                        System.out.println("[DEBUG] Loading Admin Dashboard");
                        mainApp.loadAdminDashboard();
                    } else if ("PARENT".equals(user.getRole())) {
                        System.out.println("[DEBUG] Loading Parent Dashboard");
                        mainApp.loadParentDashboard();
                    } else {
                        System.out.println("[DEBUG] Loading Student Dashboard");
                        mainApp.loadStudentDashboard();
                    }
                } else {
                    System.out.println("[DEBUG] Authentication failed: Invalid credentials");
                    JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                System.err.println("[DEBUG] Exception during login: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database connection error. Please ensure MySQL is running.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        formPanel.add(titleLbl);
        
        JLabel userLbl = new JLabel("Username");
        userLbl.setForeground(new Color(100, 100, 100));
        formPanel.add(userLbl);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(userField);
        formPanel.add(Box.createVerticalStrut(15));
        
        JLabel passLbl = new JLabel("Password");
        passLbl.setForeground(new Color(100, 100, 100));
        formPanel.add(passLbl);
        formPanel.add(Box.createVerticalStrut(5));
        JPanel passWrapper = new JPanel(new BorderLayout());
        passWrapper.setOpaque(false);
        passWrapper.add(passField, BorderLayout.CENTER);
        
        JButton togglePassBtn = new JButton("👁");
        togglePassBtn.setFocusPainted(false);
        togglePassBtn.setBackground(Color.WHITE);
        togglePassBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            new EmptyBorder(0, 10, 0, 10)
        ));
        togglePassBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        char defaultEcho = passField.getEchoChar();
        togglePassBtn.addActionListener(e -> {
            if (passField.getEchoChar() == defaultEcho) {
                passField.setEchoChar((char) 0);
                togglePassBtn.setText("🙈");
            } else {
                passField.setEchoChar(defaultEcho);
                togglePassBtn.setText("👁");
            }
        });
        
        passWrapper.add(togglePassBtn, BorderLayout.EAST);
        passWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        formPanel.add(passWrapper);
        formPanel.add(Box.createVerticalStrut(30));
        formPanel.add(loginBtn);

        centerPanel.add(formPanel);
        backgroundPanel.add(centerPanel, BorderLayout.CENTER);
        
        add(backgroundPanel, BorderLayout.CENTER);
    }
}
