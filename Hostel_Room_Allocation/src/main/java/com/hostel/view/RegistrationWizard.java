package com.hostel.view;

import com.hostel.dao.UserDAO;
import com.hostel.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistrationWizard extends JPanel {

    private final MainApplication mainApp;
    private final CardLayout wizardLayout;
    private final JPanel wizardPanel;
    private final UserDAO userDAO;

    // Form fields
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField departmentField;
    private JTextArea addressArea;
    private JComboBox<String> roleCombo;
    private JTextField childUsernameField;

    public RegistrationWizard(MainApplication mainApp) {
        this.mainApp = mainApp;
        this.userDAO = new UserDAO();
        this.wizardLayout = new CardLayout();
        this.wizardPanel = new JPanel(wizardLayout);
        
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
        this.wizardPanel.setOpaque(false);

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
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Back button clicked from RegistrationWizard");
            mainApp.showPanel("LANDING");
        });
        headerPanel.add(backBtn);
        backgroundPanel.add(headerPanel, BorderLayout.NORTH);

        // Initialize Wizard Steps
        wizardPanel.add(createStep1(), "STEP_1");
        wizardPanel.add(createStep2(), "STEP_2");

        backgroundPanel.add(wizardPanel, BorderLayout.CENTER);
        add(backgroundPanel, BorderLayout.CENTER);
    }

    private JPanel createStep1() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230), 1, true),
                new EmptyBorder(30, 30, 30, 30)
        ));

        JLabel titleLbl = new JLabel("Step 1: Account Details");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(titleLbl);
        form.add(Box.createVerticalStrut(20));

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        emailField = new JTextField(20);
        roleCombo = new JComboBox<>(new String[]{"STUDENT", "PARENT"});
        childUsernameField = new JTextField(20);
        
        JPanel childPanel = new JPanel();
        childPanel.setLayout(new BoxLayout(childPanel, BoxLayout.Y_AXIS));
        childPanel.setOpaque(false);
        childPanel.setVisible(false);
        addField(childPanel, "Child's Username", childUsernameField);

        roleCombo.addActionListener(e -> {
            boolean isParent = "PARENT".equals(roleCombo.getSelectedItem());
            childPanel.setVisible(isParent);
            form.revalidate();
            form.repaint();
        });

        JPanel passWrapper = new JPanel(new BorderLayout());
        passWrapper.setOpaque(false);
        passWrapper.add(passwordField, BorderLayout.CENTER);
        
        JButton togglePassBtn = new JButton("👁");
        togglePassBtn.setFocusPainted(false);
        togglePassBtn.setBackground(Color.WHITE);
        togglePassBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            new EmptyBorder(0, 10, 0, 10)
        ));
        togglePassBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        char defaultEcho = passwordField.getEchoChar();
        togglePassBtn.addActionListener(e -> {
            if (passwordField.getEchoChar() == defaultEcho) {
                passwordField.setEchoChar((char) 0);
                togglePassBtn.setText("🙈");
            } else {
                passwordField.setEchoChar(defaultEcho);
                togglePassBtn.setText("👁");
            }
        });
        
        passWrapper.add(togglePassBtn, BorderLayout.EAST);

        addField(form, "Role", roleCombo);
        addField(form, "Your Username", usernameField);
        form.add(childPanel);
        addField(form, "Your Password", passWrapper);
        addField(form, "Your Email", emailField);

        JButton nextBtn = new JButton("Next →");
        nextBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Registration Step 1 Next button clicked");
            if (usernameField.getText().isEmpty() || passwordField.getPassword().length == 0 || emailField.getText().isEmpty()) {
                System.out.println("[DEBUG] Registration Step 1 failed: Empty fields");
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if ("PARENT".equals(roleCombo.getSelectedItem()) && childUsernameField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your child's username.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            wizardLayout.show(wizardPanel, "STEP_2");
        });
        
        form.add(Box.createVerticalStrut(20));
        form.add(nextBtn);

        panel.add(form);
        return panel;
    }

    private JPanel createStep2() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230), 1, true),
                new EmptyBorder(30, 30, 30, 30)
        ));

        JLabel titleLbl = new JLabel("Step 2: Personal Details");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(titleLbl);
        form.add(Box.createVerticalStrut(20));

        fullNameField = new JTextField(20);
        phoneField = new JTextField(20);
        departmentField = new JTextField(20);
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        addField(form, "Full Name", fullNameField);
        addField(form, "Phone", phoneField);
        addField(form, "Department / Course", departmentField);
        
        form.add(new JLabel("Address"));
        form.add(Box.createVerticalStrut(5));
        form.add(new JScrollPane(addressArea));
        form.add(Box.createVerticalStrut(15));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(Color.WHITE);
        
        JButton prevBtn = new JButton("← Previous");
        prevBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Registration Step 2 Previous button clicked");
            wizardLayout.show(wizardPanel, "STEP_1");
        });
        
        JButton submitBtn = new JButton("Submit Registration");
        submitBtn.setBackground(new Color(46, 204, 113));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Submit Registration button clicked");
            submitRegistration();
        });

        btnPanel.add(prevBtn);
        btnPanel.add(submitBtn);

        form.add(Box.createVerticalStrut(10));
        form.add(btnPanel);

        panel.add(form);
        return panel;
    }

    private void addField(JPanel panel, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(100, 100, 100));
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(5));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(field);
        panel.add(Box.createVerticalStrut(15));
    }

    private void submitRegistration() {
        if (fullNameField.getText().isEmpty() || phoneField.getText().isEmpty() || addressArea.getText().isEmpty()) {
            System.out.println("[DEBUG] Registration submit failed: Empty fields");
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = new User();
        user.setUsername(usernameField.getText());
        user.setPassword(new String(passwordField.getPassword()));
        user.setEmail(emailField.getText());
        user.setFullName(fullNameField.getText());
        user.setPhone(phoneField.getText());
        user.setDepartment(departmentField.getText());
        user.setAddress(addressArea.getText());
        
        boolean isParent = "PARENT".equals(roleCombo.getSelectedItem());
        if (isParent) {
            user.setLinkedStudentUsername(childUsernameField.getText().trim());
        }

        System.out.println("[DEBUG] Saving user to database: " + user.getUsername());
        
        try {
            boolean success = isParent ? userDAO.registerParent(user) : userDAO.registerStudent(user);
            if (success) {
                System.out.println("[DEBUG] Registration successful");
                JOptionPane.showMessageDialog(this, "Registration Successful! Waiting for Admin approval.", "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Reset fields
                usernameField.setText("");
                passwordField.setText("");
                emailField.setText("");
                childUsernameField.setText("");
                fullNameField.setText("");
                phoneField.setText("");
                departmentField.setText("");
                addressArea.setText("");
                roleCombo.setSelectedIndex(0);
                
                wizardLayout.show(wizardPanel, "STEP_1");
                mainApp.showPanel("LANDING");
            } else {
                System.out.println("[DEBUG] Registration failed: DB Insert Error (possibly duplicate username/email)");
                JOptionPane.showMessageDialog(this, "Registration Failed. Username or Email might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            System.err.println("[DEBUG] Exception during registration: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error. Please ensure MySQL is running.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
