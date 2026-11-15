package com.medicinetracker.ui;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.medicinetracker.service.AuthService;
import com.medicinetracker.service.FirestoreService;

public class LoginPanel extends JPanel {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;

    public LoginPanel() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(35, 40, 35, 40)
        ));
        card.setPreferredSize(new Dimension(430, 470));

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(25, 55, 85));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Login to your account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 110, 125));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new JTextField();
        passwordField = new JPasswordField();

        roleBox = new JComboBox<>(new String[]{
                "Donor",
                "Organization",
                "Admin"
        });

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(new Color(35, 125, 85));
        loginButton.setFocusPainted(false);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton registerButton = new JButton("Create New Account");
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        loginButton.addActionListener(e -> {

            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String selectedRole = (String) roleBox.getSelectedItem();

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter your email and password."
                );
                return;
            }

            loginButton.setEnabled(false);
            loginButton.setText("Logging in...");

            SwingWorker<LoginOutcome, Void> worker =
                    new SwingWorker<>() {

                @Override
                protected LoginOutcome doInBackground() throws Exception {

                    AuthService authService = new AuthService();

                    AuthService.AuthResult authResult =
                            authService.loginUserWithResult(email, password);

                    if (!authResult.isSuccess()) {
                        return new LoginOutcome(
                                false,
                                authResult.getErrorMessage()
                        );
                    }

                    FirestoreService firestoreService =
                            new FirestoreService();

                    String profileResponse =
                            firestoreService.getUserProfile(
                                    authResult.getUserId(),
                                    authResult.getIdToken()
                            );

                    if (!profileResponse.startsWith("HTTP Status: 200")) {
                        return new LoginOutcome(
                                false,
                                "Could not retrieve your user profile. "
                                + "Please contact the administrator."
                        );
                    }

                    String actualRole =
                            extractFirestoreValue(profileResponse, "role");

                    String verificationStatus =
                            extractFirestoreValue(
                                    profileResponse,
                                    "verificationStatus"
                            );

                    String donorName =
                            extractFirestoreValue(profileResponse, "fullName");

                    if (actualRole == null || verificationStatus == null
                        || donorName == null || donorName.isBlank()) {
                        return new LoginOutcome(
                                false,
                                "Your user profile is incomplete. "
                                + "Please contact the administrator."
                        );
                    }

                    if (!actualRole.equals(selectedRole)) {
                        return new LoginOutcome(
                                false,
                                "The selected account type does not match "
                                + "your registered account."
                        );
                    }

                    if ("Organization".equals(actualRole)
                            && !"VERIFIED".equals(verificationStatus)) {

                        if ("PENDING".equals(verificationStatus)) {
                            return new LoginOutcome(
                                    false,
                                    "Your organization registration is "
                                    + "awaiting admin verification."
                            );
                        }

                        return new LoginOutcome(
                                false,
                                "Your organization is not approved for "
                                + "access. Please contact the administrator."
                        );
                    }

                    if (!"Donor".equals(actualRole)
                            && !"Organization".equals(actualRole)
                            && !"Admin".equals(actualRole)) {
                        return new LoginOutcome(
                                false,
                                "Invalid account role. Please contact "
                                + "the administrator."
                        );
                    }

                    return new LoginOutcome(
                        true,
                        "Login successful!",
                        authResult.getUserId(),
                        authResult.getIdToken(),
                        donorName,
                        actualRole
                    );
                }

                @Override
                protected void done() {

                    loginButton.setEnabled(true);
                    loginButton.setText("Login");

                    try {
                        LoginOutcome outcome = get();

                        if (outcome.success) {

                            Window window =
                                    SwingUtilities.getWindowAncestor(
                                        LoginPanel.this
                                    );

                            if (window instanceof JFrame frame) {
                                MainWindow dashboard = new MainWindow(
                                    outcome.userId,
                                    outcome.idToken,
                                    outcome.donorName,
                                    outcome.role
                                );
                                dashboard.setVisible(true);
                                frame.dispose();
                            }

                        } else {
                            JOptionPane.showMessageDialog(
                                    LoginPanel.this,
                                    outcome.message,
                                    "Login Failed",
                                    JOptionPane.WARNING_MESSAGE
                            );
                        }

                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                LoginPanel.this,
                                "Unable to connect to Firebase. "
                                + "Please check your internet connection "
                                + "and try again.",
                                "Connection Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            };

            worker.execute();
        });

        registerButton.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);

            if (window instanceof JFrame frame) {
                frame.setContentPane(new RegisterPanel());
                frame.revalidate();
                frame.repaint();
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));

        addField(card, "Account Type", roleBox);
        addField(card, "Email Address", emailField);
        addField(card, "Password", passwordField);

        card.add(Box.createVerticalStrut(5));
        card.add(Box.createVerticalStrut(20));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(12));
        card.add(registerButton);

        add(card);
    }

    private void addField(
            JPanel panel,
            String label,
            JComponent field) {

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 14));
        fieldLabel.setForeground(new Color(50, 60, 75));
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(300, 38));

        panel.add(fieldLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(field);
        panel.add(Box.createVerticalStrut(17));
    }

    private String extractFirestoreValue(String json, String field) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(field)
                + "\"\\s*:\\s*\\{\\s*\"stringValue\""
                + "\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }

    private static class LoginOutcome {
        private final boolean success;
        private final String message;
        private final String userId;
        private final String idToken;
        private final String donorName;
        private final String role;

        private LoginOutcome(boolean success, String message) {
            this(success, message, null, null, null, null);
        }

        private LoginOutcome(
                boolean success,
                String message,
                String userId,
                String idToken,
                String donorName,
                String role) {

            this.success = success;
            this.message = message;
            this.userId = userId;
            this.idToken = idToken;
            this.donorName = donorName;
            this.role = role;
        }
    }
}
