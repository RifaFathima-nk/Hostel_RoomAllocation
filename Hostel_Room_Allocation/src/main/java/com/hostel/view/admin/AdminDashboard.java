package com.hostel.view.admin;

import com.hostel.dao.*;
import com.hostel.model.*;
import com.hostel.service.ReportService;
import com.hostel.service.RoomService;
import com.hostel.util.SessionManager;
import com.hostel.view.MainApplication;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JPanel {

    private final MainApplication mainApp;
    private final CardLayout contentLayout;
    private final JPanel contentPanel;

    private final UserDAO userDAO = new UserDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final AllocationDAO allocationDAO = new AllocationDAO();
    private final RoomService roomService = new RoomService();
    private final ReportService reportService = new ReportService();
    private final LeaveDAO leaveDAO = new LeaveDAO();
    private final AlertDAO alertDAO = new AlertDAO();

    private DefaultTableModel studentsTableModel;
    private DefaultTableModel roomsTableModel;
    private DefaultTableModel requestsTableModel;
    private DefaultTableModel complaintsTableModel;
    private DefaultTableModel feesTableModel;
    private DefaultTableModel leavesTableModel;
    private DefaultTableModel alertsTableModel;

    private JLabel approvedStudentsLbl;
    private JLabel pendingRegistrationsLbl;
    private JLabel pendingRequestsLbl;
    private JLabel openComplaintsLbl;

    public AdminDashboard(MainApplication mainApp) {
        this.mainApp = mainApp;
        System.out.println("[DEBUG] Initializing AdminDashboard");
        
        setLayout(new BorderLayout());
        
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);
        
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(new Color(244, 246, 249));
        
        contentPanel.add(createDashboardPanel(), "DASHBOARD");
        contentPanel.add(createStudentsPanel(), "STUDENTS");
        contentPanel.add(createRoomsPanel(), "ROOMS");
        contentPanel.add(createRequestsPanel(), "REQUESTS");
        contentPanel.add(createComplaintsPanel(), "COMPLAINTS");
        contentPanel.add(createFeesPanel(), "FEES");
        contentPanel.add(createLeavesPanel(), "LEAVES");
        contentPanel.add(createAlertsPanel(), "ALERTS");
        
        add(contentPanel, BorderLayout.CENTER);

        // Load all data
        refreshAllData();
    }
    
    private void refreshAllData() {
        System.out.println("[DEBUG] Refreshing all Admin data from DB...");
        loadStudentsData();
        loadRoomsData();
        loadRequestsData();
        loadComplaintsData();
        loadFeesData();
        loadLeavesData();
        loadAlertsData();
        updateDashboardMetrics();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setPreferredSize(new Dimension(250, 0));
        
        JLabel logo = new JLabel(" Admin Panel");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setBorder(new EmptyBorder(20, 20, 40, 20));
        sidebar.add(logo);
        
        sidebar.add(createSidebarButton("Dashboard", "DASHBOARD"));
        sidebar.add(createSidebarButton("Manage Users", "STUDENTS"));
        sidebar.add(createSidebarButton("Manage Rooms", "ROOMS"));
        sidebar.add(createSidebarButton("Room Requests", "REQUESTS"));
        sidebar.add(createSidebarButton("Fee Tracking", "FEES"));
        sidebar.add(createSidebarButton("Complaints", "COMPLAINTS"));
        sidebar.add(createSidebarButton("Manage Leaves", "LEAVES"));
        sidebar.add(createSidebarButton("Send Alerts", "ALERTS"));
        
        sidebar.add(Box.createVerticalGlue());
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(231, 76, 60));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Admin Logout button clicked");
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
            System.out.println("[DEBUG] Admin sidebar clicked: " + text + " -> " + cardName);
            contentLayout.show(contentPanel, cardName);
            refreshAllData();
        });
        return btn;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(244, 246, 249));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setBackground(new Color(244, 246, 249));
        
        approvedStudentsLbl = new JLabel("0");
        pendingRegistrationsLbl = new JLabel("0");
        pendingRequestsLbl = new JLabel("0");
        openComplaintsLbl = new JLabel("0");

        cards.add(createMetricCard("Approved Students", approvedStudentsLbl));
        cards.add(createMetricCard("Pending Registrations", pendingRegistrationsLbl));
        cards.add(createMetricCard("Pending Room Reqs", pendingRequestsLbl));
        cards.add(createMetricCard("Open Complaints", openComplaintsLbl));
        
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(new Color(244, 246, 249));
        centerWrapper.add(cards, BorderLayout.NORTH);
        
        JButton reportBtn = new JButton("Generate Allocation Report");
        reportBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        reportBtn.setBackground(new Color(41, 128, 185));
        reportBtn.setForeground(Color.WHITE);
        reportBtn.setFocusPainted(false);
        reportBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        reportBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        reportBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Generate Report button clicked");
            boolean success = reportService.generateAllocationReport("allocation_report.txt");
            if (success) {
                JOptionPane.showMessageDialog(this, "Report generated: allocation_report.txt");
            } else {
                JOptionPane.showMessageDialog(this, "Error generating report");
            }
        });
        JPanel reportBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        reportBtnPanel.setOpaque(false);
        reportBtnPanel.add(reportBtn);
        centerWrapper.add(reportBtnPanel, BorderLayout.SOUTH);
        
        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    private void updateDashboardMetrics() {
        if (approvedStudentsLbl != null) {
            List<User> users = userDAO.getAllNonAdminUsers();
            approvedStudentsLbl.setText(String.valueOf(users.stream().filter(u -> "APPROVED".equals(u.getStatus())).count()));
            pendingRegistrationsLbl.setText(String.valueOf(users.stream().filter(u -> "PENDING".equals(u.getStatus())).count()));
            pendingRequestsLbl.setText(String.valueOf(requestDAO.getAllRequests().stream().filter(r -> "PENDING".equals(r.getStatus())).count()));
            openComplaintsLbl.setText(String.valueOf(complaintDAO.getAllComplaints().stream().filter(c -> "PENDING".equals(c.getStatus())).count()));
        }
    }
    
    private JPanel createMetricCard(String title, JLabel valLbl) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234), 1, true),
            new EmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(new Color(108, 117, 125));
        
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 42));
        valLbl.setForeground(new Color(41, 128, 185));
        
        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Manage Users");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Username", "Full Name", "Role", "Status"};
        studentsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(studentsTableModel);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton rejectBtn = new JButton("Reject Selected");
        rejectBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rejectBtn.setBackground(new Color(231, 76, 60));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setFocusPainted(false);
        rejectBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        rejectBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rejectBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) studentsTableModel.getValueAt(row, 0);
                System.out.println("[DEBUG] Reject Student clicked for ID: " + id);
                String msg = JOptionPane.showInputDialog(this, "Enter reason for rejection:");
                if (msg != null) {
                    if (userDAO.updateStudentStatus(id, "REJECTED", msg)) {
                        JOptionPane.showMessageDialog(this, "Student Rejected.");
                        loadStudentsData(); // Refresh UI
                        updateDashboardMetrics();
                    } else {
                        System.out.println("[DEBUG] Failed to reject student ID: " + id);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a student to reject.");
            }
        });
        
        JButton approveBtn = new JButton("Approve Selected");
        approveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        approveBtn.setBackground(new Color(46, 204, 113));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setFocusPainted(false);
        approveBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        approveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        approveBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) studentsTableModel.getValueAt(row, 0);
                System.out.println("[DEBUG] Approve Student clicked for ID: " + id);
                String msg = JOptionPane.showInputDialog(this, "Enter approval message (optional):", "Approved");
                if (msg != null) {
                    if (userDAO.updateStudentStatus(id, "APPROVED", msg)) {
                        System.out.println("[DEBUG] Student approved. Generating fee payment.");
                        paymentDAO.createPayment(id, 500.00, "Initial Hostel Fee"); // Generate fee
                        JOptionPane.showMessageDialog(this, "Student Approved & Fee Assigned.");
                        loadStudentsData(); // Refresh UI
                        updateDashboardMetrics();
                    } else {
                        System.out.println("[DEBUG] Failed to approve student ID: " + id);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user to approve.");
            }
        });
        
        JButton detailsBtn = new JButton("View Details");
        detailsBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        detailsBtn.setBackground(new Color(41, 128, 185));
        detailsBtn.setForeground(Color.WHITE);
        detailsBtn.setFocusPainted(false);
        detailsBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        detailsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        detailsBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) studentsTableModel.getValueAt(row, 0);
                User student = userDAO.getAllNonAdminUsers().stream().filter(u -> u.getId() == id).findFirst().orElse(null);
                if (student != null) {
                    showStudentProfile(student);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a user to view details.");
            }
        });
        
        bottomPanel.add(detailsBtn);
        bottomPanel.add(rejectBtn);
        bottomPanel.add(approveBtn);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadStudentsData() {
        if (studentsTableModel == null) return;
        studentsTableModel.setRowCount(0);
        List<User> students = userDAO.getAllNonAdminUsers();
        for (User u : students) {
            studentsTableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.getStatus()});
        }
    }

    private void showStudentProfile(User u) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Student Profile", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234), 1, true),
            new EmptyBorder(30, 40, 30, 40)
        ));
        
        JPanel headerCard = new JPanel(new BorderLayout());
        headerCard.setBackground(Color.WHITE);
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel nameLbl = new JLabel("👤 " + u.getFullName());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        nameLbl.setForeground(new Color(41, 128, 185));
        
        JLabel statusLbl = new JLabel("Status: " + u.getStatus());
        statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        if ("APPROVED".equals(u.getStatus())) {
            statusLbl.setForeground(new Color(46, 204, 113));
        } else if ("REJECTED".equals(u.getStatus())) {
            statusLbl.setForeground(new Color(231, 76, 60));
        } else {
            statusLbl.setForeground(new Color(243, 156, 18));
        }
        
        headerCard.add(nameLbl, BorderLayout.WEST);
        headerCard.add(statusLbl, BorderLayout.EAST);
        headerCard.setBorder(new EmptyBorder(0, 0, 20, 0));
        card.add(headerCard);
        
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(236, 240, 241));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        card.add(sep);
        card.add(Box.createVerticalStrut(20));
        
        JPanel gridPanel = new JPanel(new GridLayout(0, 2, 40, 20));
        gridPanel.setBackground(Color.WHITE);
        
        gridPanel.add(createProfileDetail("ID / Username", "📛", u.getUsername() + " (ID: " + u.getId() + ")"));
        gridPanel.add(createProfileDetail("Email Address", "📧", u.getEmail()));
        gridPanel.add(createProfileDetail("Phone Number", "📱", u.getPhone()));
        gridPanel.add(createProfileDetail("Department", "🎓", u.getDepartment() != null ? u.getDepartment() : "N/A"));
        gridPanel.add(createProfileDetail("Home Address", "📍", u.getAddress()));
        
        if ("PARENT".equals(u.getRole())) {
            gridPanel.add(createProfileDetail("Child's Username", "🧒", u.getLinkedStudentUsername()));
        }
        
        card.add(gridPanel);
        
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(new Color(244, 246, 249));
        centerWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));
        centerWrapper.add(card, BorderLayout.CENTER);
        
        dialog.add(centerWrapper, BorderLayout.CENTER);
        
        JButton closeBtn = new JButton("Close Profile");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setBackground(new Color(149, 165, 166));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        closeBtn.addActionListener(e -> dialog.dispose());
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(244, 246, 249));
        bottomPanel.add(closeBtn);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private JPanel createProfileDetail(String label, String icon, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        
        JLabel lbl = new JLabel(icon + " " + label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(127, 140, 141));
        
        JLabel val = new JLabel(value != null && !value.isEmpty() ? value : "N/A");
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
        
        JLabel title = new JLabel("Manage Rooms");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        String[] columns = {"Room No", "Type", "Capacity", "Occupancy", "Status"};
        roomsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(roomsTableModel);
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField roomNo = new JTextField(5);
        JComboBox<String> type = new JComboBox<>(new String[]{"2-bed", "4-bed"});
        JTextField capacity = new JTextField(3);
        JButton addBtn = new JButton("Add Room");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setBackground(new Color(41, 128, 185));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        addBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Add Room button clicked: " + roomNo.getText());
            if (roomNo.getText().isEmpty() || capacity.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }
            try {
                Room newRoom = new Room();
                newRoom.setRoomNo(roomNo.getText());
                newRoom.setType((String)type.getSelectedItem());
                newRoom.setCapacity(Integer.parseInt(capacity.getText()));
                
                if(roomDAO.addRoom(newRoom)){
                    System.out.println("[DEBUG] Room added successfully.");
                    roomNo.setText("");
                    capacity.setText("");
                    loadRoomsData();
                } else {
                    System.out.println("[DEBUG] Room could not be added.");
                    JOptionPane.showMessageDialog(this, "Error adding room. Room No might exist.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Capacity must be a number");
            }
        });
        
        JButton viewOccupantsBtn = new JButton("View Occupants");
        viewOccupantsBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        viewOccupantsBtn.setBackground(new Color(52, 73, 94));
        viewOccupantsBtn.setForeground(Color.WHITE);
        viewOccupantsBtn.setFocusPainted(false);
        viewOccupantsBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        viewOccupantsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewOccupantsBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String rNo = (String) roomsTableModel.getValueAt(row, 0);
                List<Allocation> allocs = allocationDAO.getAllocationsByRoom(rNo);
                if (allocs.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Room " + rNo + " is currently empty.");
                } else {
                    StringBuilder occupants = new StringBuilder("Occupants of Room " + rNo + ":\n\n");
                    List<User> allStudents = userDAO.getAllStudents();
                    for (Allocation alloc : allocs) {
                        User u = allStudents.stream().filter(s -> s.getId() == alloc.getStudentId()).findFirst().orElse(null);
                        if (u != null) {
                            occupants.append("- ").append(u.getFullName())
                                     .append(" (ID: ").append(u.getId()).append(")\n")
                                     .append("  Dept: ").append(u.getDepartment()).append("\n\n");
                        }
                    }
                    JOptionPane.showMessageDialog(this, occupants.toString(), "Room Occupants", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a room to view its occupants.");
            }
        });
        
        topPanel.add(new JLabel("No:")); topPanel.add(roomNo);
        topPanel.add(new JLabel("Type:")); topPanel.add(type);
        topPanel.add(new JLabel("Capacity:")); topPanel.add(capacity);
        topPanel.add(addBtn);
        topPanel.add(viewOccupantsBtn);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadRoomsData() {
        if (roomsTableModel == null) return;
        roomsTableModel.setRowCount(0);
        List<Room> rooms = roomDAO.getAllRooms();
        for (Room r : rooms) {
            roomsTableModel.addRow(new Object[]{r.getRoomNo(), r.getType(), r.getCapacity(), r.getOccupancy(), r.getStatus()});
        }
    }

    private JPanel createRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Room Requests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        String[] columns = {"Req ID", "Student ID", "Preferred Type", "Status"};
        requestsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(requestsTableModel);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton processBtn = new JButton("Process Selected Request");
        processBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        processBtn.setBackground(new Color(41, 128, 185));
        processBtn.setForeground(Color.WHITE);
        processBtn.setFocusPainted(false);
        processBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        processBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        processBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String status = (String) requestsTableModel.getValueAt(row, 3);
                int reqId = (int) requestsTableModel.getValueAt(row, 0);
                System.out.println("[DEBUG] Process Request clicked for ID: " + reqId);
                
                String preferredType = (String) requestsTableModel.getValueAt(row, 2);
                
                if (!"PENDING".equals(status)) {
                    JOptionPane.showMessageDialog(this, "Request already processed.");
                    return;
                }
                
                List<Request> requests = requestDAO.getAllRequests();
                Request req = requests.stream().filter(r -> r.getRequestId() == reqId).findFirst().orElse(null);
                
                if (req != null) {
                    List<Room> allRooms = roomDAO.getAllRooms();
                    Object[] availableRooms = allRooms.stream()
                        .filter(r -> r.getType().equalsIgnoreCase(preferredType) && "AVAILABLE".equals(r.getStatus()))
                        .map(Room::getRoomNo)
                        .toArray();
                        
                    if (availableRooms.length == 0) {
                        JOptionPane.showMessageDialog(this, "No available rooms of type " + preferredType, "No Rooms", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    String selectedRoom = (String) JOptionPane.showInputDialog(
                            this,
                            "Select an available room to allocate:\nPreferred Type: " + preferredType,
                            "Allocate Room",
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            availableRooms,
                            availableRooms[0]);
                            
                    if (selectedRoom != null && !selectedRoom.isEmpty()) {
                        String msg = JOptionPane.showInputDialog(this, "Enter allocation message (optional):", "Allocated to " + selectedRoom);
                        if (msg == null) return;
                        
                        processBtn.setEnabled(false);
                        System.out.println("[DEBUG] Submitting to RoomService thread for room " + selectedRoom + "...");
                        roomService.processAllocation(req, selectedRoom, msg, success -> {
                            SwingUtilities.invokeLater(() -> {
                                processBtn.setEnabled(true);
                                if (success) {
                                    System.out.println("[DEBUG] RoomService returned SUCCESS.");
                                    JOptionPane.showMessageDialog(this, "Room " + selectedRoom + " Allocated Successfully.");
                                } else {
                                    System.out.println("[DEBUG] RoomService returned FAILURE.");
                                    JOptionPane.showMessageDialog(this, "Error allocating room.");
                                }
                                loadRequestsData(); // Refresh table
                                updateDashboardMetrics();
                            });
                        });
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a request.");
            }
        });
        
        JButton rejectReqBtn = new JButton("Reject Request");
        rejectReqBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rejectReqBtn.setBackground(new Color(231, 76, 60));
        rejectReqBtn.setForeground(Color.WHITE);
        rejectReqBtn.setFocusPainted(false);
        rejectReqBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        rejectReqBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rejectReqBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String status = (String) requestsTableModel.getValueAt(row, 3);
                int reqId = (int) requestsTableModel.getValueAt(row, 0);
                if (!"PENDING".equals(status)) {
                    JOptionPane.showMessageDialog(this, "Request already processed.");
                    return;
                }
                
                String msg = JOptionPane.showInputDialog(this, "Enter reason for rejection:");
                if (msg != null) {
                    if (requestDAO.updateRequestStatus(reqId, "REJECTED", msg)) {
                        JOptionPane.showMessageDialog(this, "Request Rejected.");
                        loadRequestsData();
                        updateDashboardMetrics();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to reject request.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a request.");
            }
        });
        
        bottomPanel.add(rejectReqBtn);
        bottomPanel.add(processBtn);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadRequestsData() {
        if (requestsTableModel == null) return;
        requestsTableModel.setRowCount(0);
        List<Request> requests = requestDAO.getAllRequests();
        for (Request r : requests) {
            requestsTableModel.addRow(new Object[]{r.getRequestId(), r.getStudentId(), r.getPreferredType(), r.getStatus()});
        }
    }

    private JPanel createComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Complaints");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        String[] columns = {"Complaint ID", "Student ID", "Description", "Status", "Date"};
        complaintsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(complaintsTableModel);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton resolveBtn = new JButton("Mark Resolved");
        resolveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resolveBtn.setBackground(new Color(46, 204, 113));
        resolveBtn.setForeground(Color.WHITE);
        resolveBtn.setFocusPainted(false);
        resolveBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        resolveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resolveBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) complaintsTableModel.getValueAt(row, 0);
                System.out.println("[DEBUG] Mark Resolved clicked for Complaint ID: " + id);
                String reply = JOptionPane.showInputDialog(this, "Enter reply to the student:");
                if (reply != null) {
                    if (complaintDAO.resolveComplaint(id, reply)) {
                        System.out.println("[DEBUG] Complaint marked resolved.");
                        loadComplaintsData(); // Refresh UI
                        updateDashboardMetrics();
                    } else {
                        System.out.println("[DEBUG] Failed to resolve complaint.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a complaint.");
            }
        });
        bottomPanel.add(resolveBtn);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadComplaintsData() {
        if (complaintsTableModel == null) return;
        complaintsTableModel.setRowCount(0);
        List<Complaint> complaints = complaintDAO.getAllComplaints();
        for (Complaint c : complaints) {
            complaintsTableModel.addRow(new Object[]{c.getComplaintId(), c.getStudentId(), c.getDescription(), c.getStatus(), c.getDateSubmitted()});
        }
    }
    private JPanel createFeesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Fee Tracking");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        String[] columns = {"Payment ID", "Student ID", "Amount", "Description", "Status", "Payment Date"};
        feesTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(feesTableModel);
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton generateBtn = new JButton("Generate Monthly Fees");
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        generateBtn.setBackground(new Color(46, 204, 113));
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFocusPainted(false);
        generateBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        generateBtn.addActionListener(e -> {
            System.out.println("[DEBUG] Generate Monthly Fees button clicked.");
            JTextField amountField = new JTextField("500");
            JTextField descField = new JTextField("Monthly Hostel Fee");
            Object[] message = {
                "Fee Amount ($):", amountField,
                "Description / Message:", descField
            };
            
            int option = JOptionPane.showConfirmDialog(this, message, "Generate Monthly Fees", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    String desc = descField.getText();
                    
                    List<User> students = userDAO.getAllStudents();
                    int count = 0;
                    for (User u : students) {
                        if ("APPROVED".equals(u.getStatus())) {
                            paymentDAO.createPayment(u.getId(), amount, desc);
                            count++;
                        }
                    }
                    JOptionPane.showMessageDialog(this, "Generated monthly fees of $" + amount + " for " + count + " approved students.");
                    loadFeesData();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid amount entered.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        topPanel.add(generateBtn);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadFeesData() {
        if (feesTableModel == null) return;
        feesTableModel.setRowCount(0);
        List<Payment> payments = paymentDAO.getAllPayments();
        for (Payment p : payments) {
            feesTableModel.addRow(new Object[]{p.getPaymentId(), p.getStudentId(), "$" + p.getAmount(), p.getDescription() != null ? p.getDescription() : "N/A", p.getStatus(), p.getPaymentDate()});
        }
    }

    private JPanel createLeavesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Leave Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        String[] columns = {"Leave ID", "Student ID", "Start Date", "End Date", "Reason", "Status", "Request Date"};
        leavesTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(leavesTableModel);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton rejectBtn = new JButton("Reject Leave");
        rejectBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rejectBtn.setBackground(new Color(231, 76, 60));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.setFocusPainted(false);
        rejectBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        rejectBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rejectBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) leavesTableModel.getValueAt(row, 0);
                String status = (String) leavesTableModel.getValueAt(row, 5);
                if (!"PENDING_ADMIN".equals(status)) {
                    JOptionPane.showMessageDialog(this, "You can only reject leaves that are PENDING_ADMIN.");
                    return;
                }
                String msg = JOptionPane.showInputDialog(this, "Enter reason for rejection:");
                if (msg != null && leaveDAO.updateLeaveStatus(id, "REJECTED", msg)) {
                    JOptionPane.showMessageDialog(this, "Leave Rejected.");
                    loadLeavesData();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a leave to reject.");
            }
        });
        
        JButton approveBtn = new JButton("Approve Leave");
        approveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        approveBtn.setBackground(new Color(46, 204, 113));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.setFocusPainted(false);
        approveBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        approveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        approveBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) leavesTableModel.getValueAt(row, 0);
                String status = (String) leavesTableModel.getValueAt(row, 5);
                if (!"PENDING_ADMIN".equals(status)) {
                    JOptionPane.showMessageDialog(this, "You can only approve leaves that are PENDING_ADMIN.");
                    return;
                }
                String msg = JOptionPane.showInputDialog(this, "Enter approval message (optional):");
                if (msg != null && leaveDAO.updateLeaveStatus(id, "APPROVED", msg)) {
                    JOptionPane.showMessageDialog(this, "Leave Approved.");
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
        if (leavesTableModel == null) return;
        leavesTableModel.setRowCount(0);
        List<Leave> leaves = leaveDAO.getAllLeaves();
        for (Leave l : leaves) {
            leavesTableModel.addRow(new Object[]{l.getLeaveId(), l.getStudentId(), l.getStartDate(), l.getEndDate(), l.getReason(), l.getStatus(), l.getRequestDate()});
        }
    }

    private JPanel createAlertsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("Emergency Alerts & Notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);
        
        JPanel topPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        topPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JComboBox<String> targetCombo = new JComboBox<>(new String[]{"ALL", "STUDENTS", "PARENTS"});
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"NORMAL", "HIGH", "EMERGENCY"});
        JTextField titleField = new JTextField();
        JTextArea msgArea = new JTextArea(3, 20);
        
        topPanel.add(new JLabel("Target Group:"));
        topPanel.add(targetCombo);
        topPanel.add(new JLabel("Priority:"));
        topPanel.add(priorityCombo);
        topPanel.add(new JLabel("Alert Title:"));
        topPanel.add(titleField);
        topPanel.add(new JLabel("Message:"));
        topPanel.add(new JScrollPane(msgArea));
        
        JButton sendBtn = new JButton("Broadcast Alert");
        sendBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendBtn.setBackground(new Color(231, 76, 60));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFocusPainted(false);
        sendBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        sendBtn.addActionListener(e -> {
            String target = (String) targetCombo.getSelectedItem();
            String priority = (String) priorityCombo.getSelectedItem();
            String alertTitle = titleField.getText();
            String message = msgArea.getText();
            
            if (alertTitle.isEmpty() || message.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and message cannot be empty.");
                return;
            }
            
            if (alertDAO.createAlert(SessionManager.getCurrentUser().getId(), target, priority, alertTitle, message)) {
                JOptionPane.showMessageDialog(this, "Alert Broadcasted Successfully!");
                titleField.setText("");
                msgArea.setText("");
                loadAlertsData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to send alert.");
            }
        });
        
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.add(topPanel, BorderLayout.CENTER);
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrapper.add(sendBtn);
        formWrapper.add(btnWrapper, BorderLayout.SOUTH);
        
        String[] columns = {"Time", "Target", "Priority", "Title", "Message"};
        alertsTableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(alertsTableModel);
        
        panel.add(formWrapper, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadAlertsData() {
        if (alertsTableModel == null) return;
        alertsTableModel.setRowCount(0);
        List<Alert> alerts = alertDAO.getAllAlerts();
        for (Alert a : alerts) {
            alertsTableModel.addRow(new Object[]{a.getCreatedAt(), a.getTargetGroup(), a.getPriority(), a.getTitle(), a.getMessage()});
        }
    }
}
