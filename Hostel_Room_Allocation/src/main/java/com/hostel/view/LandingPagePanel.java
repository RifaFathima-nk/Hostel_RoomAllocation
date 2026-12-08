package com.hostel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

public class LandingPagePanel extends JPanel {

    private final MainApplication mainApp;
    private JScrollPane scrollPane;
    private JPanel contentPanel;
    private JPanel aboutSection;

    public LandingPagePanel(MainApplication mainApp) {
        this.mainApp = mainApp;
        setLayout(new BorderLayout());

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // Build Sections
        contentPanel.add(createHeader());
        contentPanel.add(createHeroSection());
        contentPanel.add(createAboutSection());
        contentPanel.add(createFacilitiesSection());
        contentPanel.add(createRoomTypesSection());
        contentPanel.add(createFooterSection());

        scrollPane = new JScrollPane(contentPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Smooth scrolling
        scrollPane.setBorder(null);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                new EmptyBorder(15, 40, 15, 40)
        ));
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel logoLabel = new JLabel("Hostel Management System");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(logoLabel, BorderLayout.WEST);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        navPanel.setOpaque(false);

        JButton registerBtn = createNavButton("Register", false);
        registerBtn.addActionListener(e -> mainApp.showPanel("REGISTER"));

        JButton loginBtn = createNavButton("Login", true);
        loginBtn.addActionListener(e -> mainApp.showPanel("LOGIN"));

        navPanel.add(registerBtn);
        navPanel.add(loginBtn);
        headerPanel.add(navPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createHeroSection() {
        // Custom Gradient Background Panel
        JPanel heroPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(41, 128, 185); // Blue
                Color color2 = new Color(142, 68, 173); // Purple
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        heroPanel.setLayout(new BoxLayout(heroPanel, BoxLayout.Y_AXIS));
        heroPanel.setBorder(new EmptyBorder(120, 50, 120, 50));
        heroPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Your Home Away From Home");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 54));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("A modern, safe, and fully-equipped hostel for your academic journey.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setBorder(new EmptyBorder(20, 0, 40, 0));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonsPanel.setOpaque(false);

        JButton getStartedBtn = new JButton("Get Started Now");
        getStartedBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        getStartedBtn.setBackground(new Color(46, 204, 113)); // Emerald Green
        getStartedBtn.setForeground(Color.WHITE);
        getStartedBtn.setFocusPainted(false);
        getStartedBtn.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        getStartedBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        getStartedBtn.addActionListener(e -> mainApp.showPanel("REGISTER"));

        JButton viewDetailsBtn = new JButton("View Details");
        viewDetailsBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        viewDetailsBtn.setBackground(Color.WHITE);
        viewDetailsBtn.setForeground(new Color(44, 62, 80));
        viewDetailsBtn.setFocusPainted(false);
        viewDetailsBtn.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        viewDetailsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewDetailsBtn.addActionListener(e -> {
            // Scroll to About section smoothly (or instantly)
            if(aboutSection != null) {
                JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
                verticalScrollBar.setValue(aboutSection.getY());
            }
        });

        buttonsPanel.add(getStartedBtn);
        buttonsPanel.add(viewDetailsBtn);

        heroPanel.add(titleLabel);
        heroPanel.add(subtitleLabel);
        heroPanel.add(buttonsPanel);

        return heroPanel;
    }

    private JPanel createAboutSection() {
        aboutSection = new JPanel();
        aboutSection.setLayout(new BoxLayout(aboutSection, BoxLayout.Y_AXIS));
        aboutSection.setBackground(Color.WHITE);
        aboutSection.setBorder(new EmptyBorder(80, 50, 80, 50));
        aboutSection.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = new JLabel("About Our Hostel");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLbl.setForeground(new Color(44, 62, 80));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        String aboutText = "<html><center><div style='width: 1000px; line-height: 1.8;'>" +
                "We provide a nurturing and secure environment for students to thrive. " +
                "Our hostel is designed to be more than just a place to sleep; it's a vibrant community " +
                "where academic success and personal growth go hand-in-hand. With state-of-the-art facilities " +
                "and a dedicated support team, we ensure you have everything you need to focus on your goals." +
                "</div></center></html>";
        
        JLabel descLbl = new JLabel(aboutText);
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        descLbl.setForeground(new Color(127, 140, 141));
        descLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLbl.setBorder(new EmptyBorder(30, 0, 0, 0));

        aboutSection.add(titleLbl);
        aboutSection.add(descLbl);

        return aboutSection;
    }

    private JPanel createFacilitiesSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(new Color(248, 249, 250)); // Very light gray
        section.setBorder(new EmptyBorder(80, 50, 80, 50));

        JLabel titleLbl = new JLabel("World-Class Facilities");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLbl.setForeground(new Color(44, 62, 80));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLbl.setBorder(new EmptyBorder(0, 0, 40, 0));

        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(1000, 400));

        gridPanel.add(createCard("🔒 24/7 Security", "Round-the-clock CCTV surveillance and professional security personnel ensuring your safety at all times."));
        gridPanel.add(createCard("📶 High-Speed WiFi", "Enterprise-grade internet connectivity available in all rooms and common areas for uninterrupted study."));
        gridPanel.add(createCard("🍽️ Nutritious Food", "Hygienic cafeteria serving healthy, balanced, and delicious meals three times a day."));
        gridPanel.add(createCard("🧺 Laundry Services", "On-campus modern laundry facilities and optional drop-off services to save your precious time."));

        section.add(titleLbl);
        section.add(gridPanel);

        return section;
    }

    private JPanel createRoomTypesSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(Color.WHITE);
        section.setBorder(new EmptyBorder(80, 50, 80, 50));

        JLabel titleLbl = new JLabel("Comfortable Room Types");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLbl.setForeground(new Color(44, 62, 80));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLbl.setBorder(new EmptyBorder(0, 0, 40, 0));

        JPanel gridPanel = new JPanel(new GridLayout(1, 2, 40, 0));
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(900, 250));

        gridPanel.add(createCard("Standard 2-Bed", "Spacious room shared with one roommate. Includes attached bathroom, study tables, and ample wardrobe space."));
        gridPanel.add(createCard("Premium 4-Bed", "Vibrant shared room with bunk beds, personal study nooks, lockers, and a large attached washroom. Great for building friendships."));

        section.add(titleLbl);
        section.add(gridPanel);

        return section;
    }

    private JPanel createFooterSection() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(new Color(44, 62, 80)); // Dark Blue/Gray
        footer.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel contactLbl = new JLabel("Contact Us");
        contactLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        contactLbl.setForeground(Color.WHITE);
        contactLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel infoLbl = new JLabel("<html><center>Email: support@hms.edu &nbsp;&nbsp;|&nbsp;&nbsp; Phone: +1 234 567 8900<br><br>123 University Drive, Knowledge Park, Education City</center></html>");
        infoLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoLbl.setForeground(new Color(189, 195, 199));
        infoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoLbl.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel copyLbl = new JLabel("© 2026 Hostel Management System. All Rights Reserved.");
        copyLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        copyLbl.setForeground(new Color(149, 165, 166));
        copyLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        footer.add(contactLbl);
        footer.add(infoLbl);
        footer.add(copyLbl);

        return footer;
    }

    private JButton createNavButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        
        if (primary) {
            btn.setBackground(new Color(41, 128, 185));
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(new Color(41, 128, 185));
            btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        }
        
        return btn;
    }

    private JPanel createCard(String title, String desc) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        
        // Simulate a modern shadow border
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(223, 228, 234), 1, true),
                new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLbl.setForeground(new Color(41, 128, 185));
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLbl = new JLabel("<html><div style='width: 300px; line-height: 1.5;'>" + desc + "</div></html>");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        descLbl.setForeground(new Color(108, 117, 125));
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        descLbl.setBorder(new EmptyBorder(15, 0, 0, 0));

        card.add(titleLbl);
        card.add(descLbl);

        return card;
    }
}
