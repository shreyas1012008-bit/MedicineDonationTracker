package com.medicinetracker.ui;

import javax.swing.*;
import java.awt.*;
import com.medicinetracker.ui.RequestsPanel;

public class MainWindow extends JFrame {

    private JPanel contentPanel;
    private JLabel sectionTitle;
    private JLabel sectionDescription;
    private final String userId;
    private final String idToken;
    private final String donorName;
    private final String role;

    private final Color sidebarColor = new Color(25, 55, 85);
    private final Color backgroundColor = new Color(245, 247, 250);

    public MainWindow(String userId, String idToken, String donorName, String role) {
        this.userId = userId;
        this.idToken = idToken;
        this.donorName = donorName;
        this.role = role;
        setTitle("Medicine Donation and Expiry Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(backgroundColor);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(sidebarColor);
        header.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JLabel appTitle = new JLabel("Medicine Donation Tracker");
        appTitle.setFont(new Font("Arial", Font.BOLD, 24));
        appTitle.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage donations. Reduce medicine waste. Help communities.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(220, 230, 240));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.add(appTitle);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        header.add(heading, BorderLayout.WEST);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 12, 20, 12));

        JLabel menuTitle = new JLabel("  MAIN MENU");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 13));
        menuTitle.setForeground(new Color(180, 200, 220));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(20));

        addMenuButton(sidebar, "Dashboard",
                "Welcome to your dashboard",
                "Your medicine donation activity will be displayed here.");

        if ("Admin".equals(role)) {

    addMenuButton(sidebar, "Organization Verification",
            "Organization Verification",
            "Review and approve organization registrations.");

}

        if ("Organization".equals(role)) {

    addMenuButton(sidebar, "Medicine Marketplace",
            "Medicine Marketplace",
            "Browse available medicines and send donation requests.");

}
if ("Donor".equals(role)) {

        addMenuButton(sidebar, "Add Medicine",
                "Add Medicine",
                "Register a medicine donation by entering its details.");

        addMenuButton(sidebar, "Medicine Inventory",
                "Medicine Inventory",
                "View and manage registered medicine records.");

        addMenuButton(sidebar, "Donations",
                "Donations",
                "View medicine donations and their current status.");
}
        addMenuButton(sidebar, "Requests",
                "Donation Requests",
                "View and manage requests from verified organizations.");

        addMenuButton(sidebar, "Expiry Alerts",
                "Expiry Alerts",
                "Check medicines that are expired or approaching expiry.");

        sidebar.add(Box.createVerticalGlue());
        JButton logoutButton = new JButton("Logout");

logoutButton.setFont(new Font("Arial", Font.BOLD, 15));
logoutButton.setForeground(Color.WHITE);
logoutButton.setBackground(new Color(180, 55, 55));
logoutButton.setFocusPainted(false);
logoutButton.setBorderPainted(false);
logoutButton.setMaximumSize(new Dimension(210, 45));
logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

logoutButton.addActionListener(e -> {

    int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
    );

    if (choice == JOptionPane.YES_OPTION) {

        JFrame loginFrame = new JFrame(
                "Medicine Donation and Expiry Tracker"
        );

        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(1000, 700);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setContentPane(new LoginPanel());
        loginFrame.setVisible(true);

        dispose();
    }
});

sidebar.add(logoutButton);

        // Main content area
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(45, 45, 45, 45));

        sectionTitle = new JLabel("Welcome to your dashboard");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 28));
        sectionTitle.setForeground(new Color(30, 45, 60));

        sectionDescription = new JLabel(
                "Your medicine donation activity will be displayed here."
        );
        sectionDescription.setFont(new Font("Arial", Font.PLAIN, 16));
        sectionDescription.setForeground(new Color(90, 100, 115));

        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setOpaque(false);
        welcomePanel.add(sectionTitle);
        welcomePanel.add(Box.createVerticalStrut(15));
        welcomePanel.add(sectionDescription);

        contentPanel.add(welcomePanel, BorderLayout.NORTH);

        // Combine everything
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(sidebar, BorderLayout.WEST);
        centerPanel.add(contentPanel, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void addMenuButton(JPanel sidebar, String buttonText,
                               String title, String description) {

        JButton button = new JButton(buttonText);
        button.setFont(new Font("Arial", Font.PLAIN, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(sidebarColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(210, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        
button.addActionListener(e -> {

    if (title.equals("Organization Verification")) {

    contentPanel.removeAll();

    contentPanel.add(
            new AdminPanel(userId, idToken),
            BorderLayout.CENTER
    );

} else if (title.equals("Medicine Marketplace")) {

    contentPanel.removeAll();
    contentPanel.add(
            new MarketplacePanel(userId, idToken),
            BorderLayout.CENTER
    );

    } else if (title.equals("Add Medicine")) {

    contentPanel.removeAll();
    contentPanel.add(
            new AddMedicinePanel(userId, idToken, donorName),
            BorderLayout.CENTER
    );

    } else if (title.equals("Medicine Inventory")) {

        contentPanel.removeAll();
        contentPanel.add(
                new MedicineInventoryPanel(userId, idToken),
                BorderLayout.CENTER
        );

    } else if (title.equals("Donations")) {

        contentPanel.removeAll();
        contentPanel.add(
                new DonationsPanel(userId, idToken),
                BorderLayout.CENTER
        );

    } else if (title.equals("Donation Requests")) {

        contentPanel.removeAll();
        contentPanel.add(
                new RequestsPanel(userId, idToken, role),
                BorderLayout.CENTER
        );

    } else {

        showSection(title, "This section is coming soon.");
    }

    contentPanel.revalidate();
    contentPanel.repaint();
});


        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private void showSection(String title, String description) {
        sectionTitle.setText(title);
        sectionDescription.setText(description);
    }
}
