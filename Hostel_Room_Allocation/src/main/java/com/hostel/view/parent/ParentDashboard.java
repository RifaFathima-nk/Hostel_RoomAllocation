package com.hostel.view.parent;

import com.hostel.dao.*;
import com.hostel.model.*;
import com.hostel.util.SessionManager;
import com.hostel.view.MainApplication;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ParentDashboard extends JPanel {

    private final MainApplication mainApp;
    private final User currentUser;
    private User child;
    private final CardLayout contentLayout;
    private final JPanel contentPanel;
    
    private final UserDAO userDAO = new UserDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final LeaveDAO leaveDAO = new LeaveDAO();
    private final AlertDAO alertDAO = new AlertDAO();

    private DefaultTableModel feesTableModel;
    private DefaultTableModel leavesTableModel;
    private DefaultTableModel alertsTableModel;

    public ParentDashboard(MainApplication mainApp) {
        this.mainApp = mainApp;
        this.currentUser = SessionManager.getCurrentUser();
        System.out.println("[DEBUG] Initializing ParentDashboard for user: " + currentUser.getUsername());
        
        // Fetch linked child
        if (currentUser.getLinkedStudentUsername() != null && !currentUser.getLinkedStudentUsername().isEmpty()) {
            this.child = userDAO.getUserByUsername(currentUser.getLinkedStudentUsername());
        }

        setLayout(new BorderLayout());
        
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);
        
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(new Color(244, 246, 249));
        
        contentPanel.add(createProfilePanel(), "PROFILE");
        contentPanel.add(createFeesPanel(), "FEES");
        contentPanel.add(createLeavesPanel(), "LEAVES");
        contentPanel.add(createAlertsPanel(), "ALERTS");
        
        add(contentPanel, BorderLayout.CENTER);

        loadFeesData();
        loadLeavesData();
        loadAlertsData();
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setPreferredSize(new Dimension(250, 0));
        
        JLabel logo = new JLabel(" Parent Panel");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setBorder(new EmptyBorder(20, 20, 40, 20));
        sidebar.add(logo);
        
        sidebar.add(createSidebarButton("Child's Profile", "PROFILE"));
        sidebar.add(createSidebarButton("Fee Details", "FEES"));
        sidebar.add(createSidebarButton("Leave Approvals", "LEAVES"));
        sidebar.add(createSidebarButton("Notifications & Alerts", "ALERTS"));
        
        sidebar.add(Box.createVerticalGlue());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(231, 76, 60));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.addActionListener(e -> {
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
            contentLayout.show(contentPanel, cardName);
            if ("FEES".equals(cardName)) loadFeesData();
            if ("LEAVES".equals(cardName)) loadLeavesData();
            if ("ALERTS".equals(cardName)) loadAlertsData();
        });
        return btn;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel(child != null ? "Child Profile: " + child.getFullName() : "No Linked Child Found");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(44, 62, 80));
        panel.add(title, BorderLayout.NORTH);

        if (child != null) {
            JPanel cardPanel = new JPanel(new GridLayout(4, 2, 20, 20));
            cardPanel.setBackground(Color.WHITE);
            cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(223, 228, 234), 1, true),
                new EmptyBorder(30, 30, 30, 30)
            ));
            
            cardPanel.add(createProfileDetail("👤 Full Name", child.getFullName()));
            cardPanel.add(createProfileDetail("📧 Email", child.getEmail()));
            cardPanel.add(createProfileDetail("📞 Phone", child.getPhone()));
            cardPanel.add(createProfileDetail("🎓 Department", child.getDepartment() != null ? child.getDepartment() : "N/A"));
            cardPanel.add(createProfileDetail("🏠 Address", child.getAddress()));
            cardPanel.add(createProfileDetail("✅ Status", child.getStatus()));
            
            panel.add(cardPanel, BorderLayout.CENTER);
        }
        return panel;
    }

    private JPanel createProfileDetail(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBackground(Color.WHITE);
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(127, 140, 141));
        
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        val.setForeground(new Color(44, 62, 80));
        
        p.add(lbl, BorderLayout.NORTH);
        p.add(val, BorderLayout.CENTER);
        return p;
    }

    private JPanel createFeesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Fee Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Payment ID", "Description", "Amount", "Status", "Date"};
        feesTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(feesTableModel);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadFeesData() {
        if (feesTableModel == null || child == null) return;
        feesTableModel.setRowCount(0);
        List<Payment> payments = paymentDAO.getPaymentsByStudent(child.getId());
        for (Payment p : payments) {
            feesTableModel.addRow(new Object[]{p.getPaymentId(), p.getDescription() != null ? p.getDescription() : "N/A", "$" + p.getAmount(), p.getStatus(), p.getPaymentDate()});
        }
    }

    private JPanel createLeavesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Leave Approvals");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Leave ID", "Start Date", "End Date", "Reason", "Status", "Admin Reply", "Request Date"};
        leavesTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(leavesTableModel);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton rejectBtn = new JButton("Reject Leave");
        rejectBtn.setBackground(new Color(231, 76, 60));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setFocusPainted(false);
        rejectBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) leavesTableModel.getValueAt(row, 0);
                String status = (String) leavesTableModel.getValueAt(row, 4);
                if (!"PENDING_PARENT".equals(status)) {
                    JOptionPane.showMessageDialog(this, "You can only reject PENDING_PARENT leaves.");
                    return;
                }
                if (leaveDAO.updateLeaveStatus(id, "REJECTED", "Rejected by Parent")) {
                    JOptionPane.showMessageDialog(this, "Leave Rejected.");
                    loadLeavesData();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a leave to reject.");
            }
        });
        
        JButton approveBtn = new JButton("Approve Leave (Send to Admin)");
        approveBtn.setBackground(new Color(46, 204, 113));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setFocusPainted(false);
        approveBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) leavesTableModel.getValueAt(row, 0);
                String status = (String) leavesTableModel.getValueAt(row, 4);
                if (!"PENDING_PARENT".equals(status)) {
                    JOptionPane.showMessageDialog(this, "You can only approve PENDING_PARENT leaves.");
                    return;
                }
                if (leaveDAO.updateLeaveStatus(id, "PENDING_ADMIN", "Approved by Parent")) {
                    JOptionPane.showMessageDialog(this, "Leave Approved and forwarded to Admin.");
                    loadLeavesData();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a leave to approve.");
            }
        });
        
        bottomPanel.add(rejectBtn);
        bottomPanel.add(approveBtn);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadLeavesData() {
        if (leavesTableModel == null || child == null) return;
        leavesTableModel.setRowCount(0);
        List<Leave> leaves = leaveDAO.getLeavesByStudent(child.getId());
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
        List<Alert> alerts = alertDAO.getAlertsForGroup("PARENTS");
        for (Alert a : alerts) {
            alertsTableModel.addRow(new Object[]{a.getCreatedAt(), a.getPriority(), a.getTitle(), a.getMessage()});
        }
    }
}
