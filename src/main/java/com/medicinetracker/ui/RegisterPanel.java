package com.medicinetracker.ui;

import javax.swing.*;

import com.medicinetracker.service.AuthService;
import com.medicinetracker.service.FirestoreService;

import java.awt.*;

public class RegisterPanel extends JPanel {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleBox;

    private JTextField organizationNameField;
    private JTextField registrationNumberField;
    private JPanel organizationPanel;

    public RegisterPanel() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        card.setPreferredSize(new Dimension(460, 650));

        JLabel title = new JLabel("Create Your Account");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(25, 55, 85));

        JLabel subtitle = new JLabel("Join the medicine donation community");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 110, 125));

        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        roleBox = new JComboBox<>(new String[]{
                "Donor",
                "Organization"
        });

        organizationNameField = new JTextField();
        registrationNumberField = new JTextField();

        card.add(title);
        card.add(Box.createVerticalStrut(7));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(22));

        addField(card, "Full Name", nameField);
        addField(card, "Email Address", emailField);
        addField(card, "Password", passwordField);
        addField(card, "Confirm Password", confirmPasswordField);
        addField(card, "Account Type", roleBox);

        // Organization-only information
        organizationPanel = new JPanel();
        organizationPanel.setLayout(
                new BoxLayout(organizationPanel, BoxLayout.Y_AXIS)
        );
        organizationPanel.setBackground(Color.WHITE);
        organizationPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        addField(organizationPanel, "Organization Name",
                organizationNameField);

        addField(organizationPanel, "Registration Number",
                registrationNumberField);

        organizationPanel.setVisible(false);

        roleBox.addActionListener(e -> {
            boolean isOrganization =
                    "Organization".equals(roleBox.getSelectedItem());

            organizationPanel.setVisible(isOrganization);
            card.revalidate();
            card.repaint();
        });

        card.add(organizationPanel);

        JButton registerButton = new JButton("Create Account");
        registerButton.setFont(new Font("Arial", Font.BOLD, 15));
        registerButton.setForeground(Color.WHITE);
        registerButton.setBackground(new Color(35, 125, 85));
        registerButton.setFocusPainted(false);
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        registerButton.addActionListener(e -> validateRegistration());

        card.add(Box.createVerticalStrut(15));
        card.add(registerButton);

        card.add(Box.createVerticalStrut(12));

        JButton backButton = new JButton("Back to Login");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.setMaximumSize(
    
            new Dimension(Integer.MAX_VALUE, 38)
        );

        backButton.addActionListener(e -> {

            Window window = SwingUtilities.getWindowAncestor(this);


            if (window instanceof JFrame frame) {
    
                frame.setContentPane(new LoginPanel());
    
                frame.revalidate();
    
                frame.repaint();

            }
        });

        card.add(backButton);

        add(card);


    }

    private void addField(JPanel panel, String label, JComponent field) {

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 13));
        fieldLabel.setForeground(new Color(50, 60, 75));
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(fieldLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
    }

    private void validateRegistration() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        String password = new String(passwordField.getPassword());
        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        String role = (String) roleBox.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields.");
            return;

        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.");
            return;
        }

        if (password.length() < 8) {
            JOptionPane.showMessageDialog(this,
                    "Password must contain at least 8 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match.");
            return;
        }

        if ("Organization".equals(role)) {

            if (organizationNameField.getText().trim().isEmpty() ||
                    registrationNumberField.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please enter organization details.");
                return;
            }
        }

        registerWithFirebase(
                name,
                email,
                password,
                role,
                organizationNameField.getText().trim(),
                registrationNumberField.getText().trim()
        );
    }

    private void registerWithFirebase(
                String name,
                String email,
                String password,
                String role,
                String organizationName,
                String registrationNumber) {

        new SwingWorker<String, Void>() {

                @Override
                protected String doInBackground() throws Exception {

                        AuthService authService = new AuthService();

                        // Step 1: Create Firebase Authentication account
                        AuthService.AuthResult authResult =
                                        authService.registerUserWithResult(email, password);

                        if (!authResult.isSuccess()) {
                                return "AUTH_ERROR:" + authResult.getErrorMessage();
                        }

                        // Step 2: Save user profile in Firestore
                        FirestoreService firestoreService = new FirestoreService();

                        String profileResponse = firestoreService.saveUserProfile(
                                        authResult.getUserId(),
                                        name,
                                        email,
                                        role,
                                        organizationName,
                                        registrationNumber,
                                        authResult.getIdToken()
                        );

                        // Check Firestore HTTP status
                        if (profileResponse.startsWith("HTTP Status: 200")
                                        || profileResponse.startsWith("HTTP Status: 201")) {

                                return "SUCCESS";
                        }

                        return "PROFILE_ERROR:" + profileResponse;
                }

                @Override
                protected void done() {

                        try {
                                String result = get();

                                if ("SUCCESS".equals(result)) {

                                        JOptionPane.showMessageDialog(
                                                        RegisterPanel.this,
                                                        "Account and user profile created successfully!",
                                                        "Registration Successful",
                                                        JOptionPane.INFORMATION_MESSAGE
                                        );

                                        Window window =
                                                        SwingUtilities.getWindowAncestor(RegisterPanel.this);

                                        if (window instanceof JFrame frame) {
                                                frame.setContentPane(new LoginPanel());
                                                frame.revalidate();
                                                frame.repaint();
                                        }

                                } else if (result.startsWith("AUTH_ERROR:")) {

                                        JOptionPane.showMessageDialog(
                                                RegisterPanel.this,
                                                result.substring("AUTH_ERROR:".length()),
                                                "Registration Failed",
                                                JOptionPane.ERROR_MESSAGE
                                        );

                                } else {

                                        JOptionPane.showMessageDialog(
                                                RegisterPanel.this,
                                                "Your authentication account was created, "
                                                        + "but your profile could not be saved.\n"
                                                        + "Please contact the administrator before "
                                                        + "trying registration again.",
                                                "Profile Saving Failed",
                                                JOptionPane.ERROR_MESSAGE
                                        );
                                }

                        } catch (Exception ex) {

                                JOptionPane.showMessageDialog(
                                        RegisterPanel.this,
                                        "Registration could not be completed. "
                                                + "Please check your connection and Firebase.",
                                        "Connection Error",
                                        JOptionPane.ERROR_MESSAGE
                                );
                        }
                }

        }.execute();
}

}
