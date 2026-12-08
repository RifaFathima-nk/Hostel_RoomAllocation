package com.hostel.view.student;

import com.hostel.dao.*;
import com.hostel.model.*;
import com.hostel.util.SessionManager;
import com.hostel.view.MainApplication;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JPanel {

    private final MainApplication mainApp;
    private final User currentUser;
    private final CardLayout contentLayout;
    private final JPanel contentPanel;
    
    // DAOs
    private final RoomDAO roomDAO = new RoomDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final AllocationDAO allocationDAO = new AllocationDAO();
    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final LeaveDAO leaveDAO = new LeaveDAO();
    private final AlertDAO alertDAO = new AlertDAO();

    // Table Models
    private DefaultTableModel requestsTableModel;
    private DefaultTableModel complaintsTableModel;
    private DefaultTableModel feesTableModel;
    private DefaultTableModel leavesTableModel;
    private DefaultTableModel alertsTableModel;

    public StudentDashboard(MainApplication mainApp) {
        this.mainApp = mainApp;
        this.currentUser = SessionManager.getCurrentUser();
        System.out.println("[DEBUG] Initializing StudentDashboard for user: " + currentUser.getUsername());
        
        setLayout(new BorderLayout());
        
        // Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);
        
        // Main Content Area
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(new Color(244, 246, 249));
        
        contentPanel.add(createProfilePanel(), "PROFILE");
        contentPanel.add(createRoomsPanel(), "ROOMS");
        contentPanel.add(createComplaintsPanel(), "COMPLAINTS");
        contentPanel.add(createFeesPanel(), "FEES");
        contentPanel.add(createLeavePanel(), "LEAVES");
        contentPanel.add(createAlertsPanel(), "ALERTS");
        
        add(contentPanel, BorderLayout.CENTER);

        // Load initial data
        loadRequestsData();
        loadComplaintsData();
        loadFeesData();
        loadLeavesData();
        loadAlertsData();
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setPreferredSize(new Dimension(250, 0));
        
        JLabel logo = new JLabel(" Student Panel");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setBorder(new EmptyBorder(20, 20, 40, 20));
        sidebar.add(logo);
        
        sidebar.add(createSidebarButton("Profile", "PROFILE"));
        sidebar.add(createSidebarButton("Rooms & Allocation", "ROOMS"));
        sidebar.add(createSidebarButton("Complaints", "COMPLAINTS"));
        sidebar.add(createSidebarButton("Fee Management", "FEES"));
        sidebar.add(createSidebarButton("Leave Application", "LEAVES"));
        sidebar.add(createSidebarButton("Notifications & Alerts", "ALERTS"));
        
        sidebar.add(Box.createVerticalGlue());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(231, 76, 60));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Student Logout button clicked");
            SessionManager.logout();
            mainApp.showPanel("LOGIN");
        });
        sidebar.add(logoutBtn);
        
        return sidebar;
    }
    
    private JButton createSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setForeground(new Color(189, 195, 199));
        btn.setBackground(new Color(44, 62, 80));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(52, 73, 94));
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(44, 62, 80));
                btn.setForeground(new Color(189, 195, 199));
            }
        });
        
        btn.addActionListener(e -> {
            System.out.println("[DEBUG] Sidebar clicked: " + text + " -> " + cardName);
            contentLayout.show(contentPanel, cardName);
            // Refresh data on tab switch
            if ("ROOMS".equals(cardName)) loadRequestsData();
            if ("COMPLAINTS".equals(cardName)) loadComplaintsData();
            if ("FEES".equals(cardName)) loadFeesData();
            if ("LEAVES".equals(cardName)) loadLeavesData();
            if ("ALERTS".equals(cardName)) loadAlertsData();
        });
        return btn;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));
        panel.setBackground(new Color(244, 246, 249));
        
        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(44, 62, 80));
        panel.add(title, BorderLayout.NORTH);
        
        // Main Card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234), 1, true),
            new EmptyBorder(30, 40, 30, 40)
        ));
        
        // Top section: Name & Status
        JPanel headerCard = new JPanel(new BorderLayout());
        headerCard.setBackground(Color.WHITE);
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel nameLbl = new JLabel("👤 " + currentUser.getFullName());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        nameLbl.setForeground(new Color(41, 128, 185));
        
        JLabel statusLbl = new JLabel("Status: " + currentUser.getStatus());
        statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        if ("APPROVED".equals(currentUser.getStatus())) {
            statusLbl.setForeground(new Color(46, 204, 113));
        } else if ("REJECTED".equals(currentUser.getStatus())) {
            statusLbl.setForeground(new Color(231, 76, 60));
        } else {
            statusLbl.setForeground(new Color(243, 156, 18)); // Orange for pending
        }
        
        headerCard.add(nameLbl, BorderLayout.WEST);
        headerCard.add(statusLbl, BorderLayout.EAST);
        headerCard.setBorder(new EmptyBorder(0, 0, 20, 0));
        card.add(headerCard);
        
        // Add separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(236, 240, 241));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        card.add(sep);
        card.add(Box.createVerticalStrut(20));
        
        // Details Grid (2 columns)
        JPanel gridPanel = new JPanel(new GridLayout(0, 2, 40, 20));
        gridPanel.setBackground(Color.WHITE);
        
        gridPanel.add(createProfileDetail("Username / ID", "📛", currentUser.getUsername()));
        gridPanel.add(createProfileDetail("Email Address", "📧", currentUser.getEmail()));
        gridPanel.add(createProfileDetail("Phone Number", "📱", currentUser.getPhone()));
        gridPanel.add(createProfileDetail("Department", "🎓", currentUser.getDepartment() != null ? currentUser.getDepartment() : "N/A"));
        gridPanel.add(createProfileDetail("Home Address", "📍", currentUser.getAddress()));
        
        if (currentUser.getAdminMessage() != null && !currentUser.getAdminMessage().isEmpty()) {
            gridPanel.add(createProfileDetail("Admin Message", "✉️", "<html><font color='red'>" + currentUser.getAdminMessage() + "</font></html>"));
        }
        
        card.add(gridPanel);
        
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(new Color(244, 246, 249));
        centerWrapper.add(card, BorderLayout.NORTH);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(244, 246, 249));
        
        JButton editBtn = new JButton("Edit Profile");
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        editBtn.setBackground(new Color(41, 128, 185));
        editBtn.setForeground(Color.WHITE);
        editBtn.setFocusPainted(false);
        editBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editBtn.addActionListener(e -> {
            JTextField emailField = new JTextField(currentUser.getEmail());
            JTextField phoneField = new JTextField(currentUser.getPhone());
            JTextField deptField = new JTextField(currentUser.getDepartment());
            JTextArea addressField = new JTextArea(currentUser.getAddress(), 3, 20);
            
            Object[] message = {
                "Email:", emailField,
                "Phone:", phoneField,
                "Department:", deptField,
                "Address:", new JScrollPane(addressField)
            };
            
            int option = JOptionPane.showConfirmDialog(this, message, "Edit Profile", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                currentUser.setEmail(emailField.getText());
                currentUser.setPhone(phoneField.getText());
                currentUser.setDepartment(deptField.getText());
                currentUser.setAddress(addressField.getText());
                
                UserDAO userDAO = new UserDAO();
                if (userDAO.updateUserProfile(currentUser)) {
                    JOptionPane.showMessageDialog(this, "Profile updated successfully!");
                    // Refresh the panel by re-rendering it
                    contentPanel.remove(panel);
                    contentPanel.add(createProfilePanel(), "PROFILE");
                    contentLayout.show(contentPanel, "PROFILE");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update profile.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        bottomPanel.add(editBtn);
        
        panel.add(centerWrapper, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createProfileDetail(String label, String icon, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        
        JLabel lbl = new JLabel(icon + " " + label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(127, 140, 141));
        
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        val.setForeground(new Color(44, 62, 80));
        
        p.add(lbl, BorderLayout.NORTH);
        p.add(Box.createVerticalStrut(5), BorderLayout.CENTER);
        p.add(val, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Room Allocation");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        
        // Show current allocation
        Allocation allocation = allocationDAO.getAllocationByStudent(currentUser.getId());
        JPanel allocPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        allocPanel.setBackground(Color.WHITE);
        if (allocation != null) {
            System.out.println("[DEBUG] Student has allocation: " + allocation.getRoomNo());
            allocPanel.add(new JLabel("You are assigned to Room: " + allocation.getRoomNo()));
        } else {
            System.out.println("[DEBUG] Student has NO allocation.");
            allocPanel.add(new JLabel("You are not assigned to any room yet."));
            
            String[] types = {"2-bed", "4-bed"};
            JComboBox<String> typeBox = new JComboBox<>(types);
            JButton requestBtn = new JButton("Request Room");
            requestBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            requestBtn.setBackground(new Color(46, 204, 113));
            requestBtn.setForeground(Color.WHITE);
            requestBtn.setFocusPainted(false);
            requestBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
            requestBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            requestBtn.addActionListener(e -> {
                String type = (String) typeBox.getSelectedItem();
                System.out.println("[DEBUG] Room Request button clicked. Preferred type: " + type);
                if (requestDAO.createRequest(currentUser.getId(), type)) {
                    System.out.println("[DEBUG] Room request saved successfully.");
                    JOptionPane.showMessageDialog(this, "Request submitted.");
                    loadRequestsData(); // Refresh UI
                } else {
                    System.out.println("[DEBUG] Room request failed to save.");
                    JOptionPane.showMessageDialog(this, "Failed to submit request.");
                }
            });
            allocPanel.add(typeBox);
            allocPanel.add(requestBtn);
        }
        
        // Table of requests
        String[] columns = {"Request ID", "Type", "Status", "Admin Message", "Date"};
        requestsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(requestsTableModel);
        
        centerPanel.add(allocPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    private void loadRequestsData() {
        if (requestsTableModel == null) return;
        System.out.println("[DEBUG] Loading requests data from DB...");
        requestsTableModel.setRowCount(0); // clear existing
        List<Request> requests = requestDAO.getRequestsByStudent(currentUser.getId());
        for (Request r : requests) {
            requestsTableModel.addRow(new Object[]{r.getRequestId(), r.getPreferredType(), r.getStatus(), r.getAdminMessage() != null ? r.getAdminMessage() : "N/A", r.getRequestDate()});
        }
        System.out.println("[DEBUG] Loaded " + requests.size() + " requests.");
    }

    private JPanel createComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Complaints & Maintenance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        JTextArea descArea = new JTextArea(3, 20);
        JButton submitBtn = new JButton("Submit Complaint");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setBackground(new Color(41, 128, 185));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.addActionListener(e -> {
            String desc = descArea.getText();
            System.out.println("[DEBUG] Submit Complaint button clicked: " + desc);
            if (desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Description cannot be empty.");
                return;
            }
            if (complaintDAO.createComplaint(currentUser.getId(), desc)) {
                System.out.println("[DEBUG] Complaint saved to DB.");
                JOptionPane.showMessageDialog(this, "Complaint Submitted");
                descArea.setText("");
                loadComplaintsData(); // Refresh UI
            } else {
                System.out.println("[DEBUG] Complaint failed to save.");
                JOptionPane.showMessageDialog(this, "Failed to submit complaint.");
            }
        });
        topPanel.add(new JScrollPane(descArea), BorderLayout.CENTER);
        topPanel.add(submitBtn, BorderLayout.EAST);

        String[] columns = {"ID", "Description", "Status", "Admin Reply", "Date"};
        complaintsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(complaintsTableModel);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadComplaintsData() {
        if (complaintsTableModel == null) return;
        System.out.println("[DEBUG] Loading complaints data from DB...");
        complaintsTableModel.setRowCount(0);
        List<Complaint> complaints = complaintDAO.getComplaintsByStudent(currentUser.getId());
        for (Complaint c : complaints) {
            complaintsTableModel.addRow(new Object[]{c.getComplaintId(), c.getDescription(), c.getStatus(), c.getAdminReply() != null ? c.getAdminReply() : "N/A", c.getDateSubmitted()});
        }
    }

    private JPanel createFeesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Fee Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Payment ID", "Description", "Amount", "Status", "Date"};
        feesTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(feesTableModel);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton payBtn = new JButton("Simulate Payment");
        payBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        payBtn.setBackground(new Color(46, 204, 113));
        payBtn.setForeground(Color.WHITE);
        payBtn.setFocusPainted(false);
        payBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        payBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        payBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Simulate Payment button clicked.");
            List<Payment> payments = paymentDAO.getPaymentsByStudent(currentUser.getId());
            boolean hasPending = false;
            for(Payment p : payments) {
                if("PENDING".equals(p.getStatus())) {
                    System.out.println("[DEBUG] Found pending payment ID: " + p.getPaymentId() + ". Updating status to PAID.");
                    if (paymentDAO.updatePaymentStatus(p.getPaymentId(), "PAID")) {
                        JOptionPane.showMessageDialog(this, "Payment Successful!");
                        hasPending = true;
                        loadFeesData(); // Refresh UI
                        break;
                    }
                }
            }
            if(!hasPending) {
                System.out.println("[DEBUG] No pending fees found for user.");
                JOptionPane.showMessageDialog(this, "No pending fees.");
            }
        });

        JButton downloadBtn = new JButton("Download Receipt");
        downloadBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        downloadBtn.setBackground(new Color(41, 128, 185));
        downloadBtn.setForeground(Color.WHITE);
        downloadBtn.setFocusPainted(false);
        downloadBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        downloadBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        downloadBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String status = (String) feesTableModel.getValueAt(row, 3);
                if (!"PAID".equals(status)) {
                    JOptionPane.showMessageDialog(this, "Receipts are only available for PAID fees.", "Not Paid", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int payId = (int) feesTableModel.getValueAt(row, 0);
                String desc = (String) feesTableModel.getValueAt(row, 1);
                String amt = (String) feesTableModel.getValueAt(row, 2);
                String date = String.valueOf(feesTableModel.getValueAt(row, 4));
                
                String receipt = "========================================\n"
                               + "          HOSTEL MANAGEMENT SYSTEM      \n"
                               + "               FEE RECEIPT              \n"
                               + "========================================\n\n"
                               + "Receipt No:  " + payId + "\n"
                               + "Date:        " + date + "\n"
                               + "Student:     " + currentUser.getFullName() + " (ID: " + currentUser.getId() + ")\n"
                               + "Description: " + desc + "\n"
                               + "Amount Paid: " + amt + "\n"
                               + "Status:      " + status + "\n\n"
                               + "========================================\n"
                               + "     Thank you for your payment!        \n"
                               + "========================================";
                               
                try {
                    String filename = "receipt_" + payId + ".txt";
                    java.nio.file.Files.write(java.nio.file.Paths.get(filename), receipt.getBytes());
                    JOptionPane.showMessageDialog(this, "Receipt downloaded successfully as: " + filename, "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error saving receipt.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a payment from the table first.", "Select Payment", JOptionPane.WARNING_MESSAGE);
            }
        });

        topPanel.add(payBtn);
        topPanel.add(downloadBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadFeesData() {
        if (feesTableModel == null) return;
        System.out.println("[DEBUG] Loading fees data from DB...");
        feesTableModel.setRowCount(0);
        List<Payment> payments = paymentDAO.getPaymentsByStudent(currentUser.getId());
        for (Payment p : payments) {
            feesTableModel.addRow(new Object[]{p.getPaymentId(), p.getDescription() != null ? p.getDescription() : "N/A", "$" + p.getAmount(), p.getStatus(), p.getPaymentDate()});
        }
    }

    private JPanel createLeavePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Leave Application");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234), 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JTextField startField = new JTextField();
        startField.setToolTipText("YYYY-MM-DD");
        JTextField endField = new JTextField();
        endField.setToolTipText("YYYY-MM-DD");
        JTextArea reasonArea = new JTextArea(2, 20);
        
        formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        formPanel.add(startField);
        formPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        formPanel.add(endField);
        formPanel.add(new JLabel("Reason:"));
        formPanel.add(new JScrollPane(reasonArea));

        JButton submitBtn = new JButton("Apply for Leave");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setBackground(new Color(41, 128, 185));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.addActionListener(e -> {
            String start = startField.getText().trim();
            String end = endField.getText().trim();
            String reason = reasonArea.getText().trim();
            
            if (start.isEmpty() || end.isEmpty() || reason.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }
            if (leaveDAO.createLeave(currentUser.getId(), start, end, reason)) {
                JOptionPane.showMessageDialog(this, "Leave Applied Successfully!");
                startField.setText("");
                endField.setText("");
                reasonArea.setText("");
                loadLeavesData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to apply for leave. Make sure dates are YYYY-MM-DD.");
            }
        });
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(submitBtn);

        JPanel inputWrapper = new JPanel(new BorderLayout());
        inputWrapper.add(formPanel, BorderLayout.CENTER);
        inputWrapper.add(btnPanel, BorderLayout.SOUTH);

        topPanel.add(inputWrapper, BorderLayout.NORTH);

        String[] columns = {"ID", "Start Date", "End Date", "Reason", "Status", "Admin Reply", "Requested"};
        leavesTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(leavesTableModel);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadLeavesData() {
        if (leavesTableModel == null) return;
        leavesTableModel.setRowCount(0);
        List<Leave> leaves = leaveDAO.getLeavesByStudent(currentUser.getId());
        for (Leave l : leaves) {
            leavesTableModel.addRow(new Object[]{l.getLeaveId(), l.getStartDate(), l.getEndDate(), l.getReason(), l.getStatus(), l.getAdminReply() != null ? l.getAdminReply() : "N/A", l.getRequestDate()});
        }
    }

    private JPanel createAlertsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Notifications & Alerts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Time", "Priority", "Title", "Message"};
        alertsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(alertsTableModel);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadAlertsData() {
        if (alertsTableModel == null) return;
        alertsTableModel.setRowCount(0);
        List<Alert> alerts = alertDAO.getAlertsForGroup("STUDENTS");
        for (Alert a : alerts) {
            alertsTableModel.addRow(new Object[]{a.getCreatedAt(), a.getPriority(), a.getTitle(), a.getMessage()});
        }
    }
}
