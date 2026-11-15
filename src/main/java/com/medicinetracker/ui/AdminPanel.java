package com.medicinetracker.ui;

import javax.swing.*;
import com.medicinetracker.service.FirestoreService;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdminPanel extends JPanel {

    private final String userId;
    private final String idToken;
    private JTable organizationTable;
    private DefaultTableModel tableModel;
    private JLabel totalOrganizationsLabel;
    private JButton approveButton;
    private JButton rejectButton;

    public AdminPanel(String userId, String idToken) {

        this.userId = userId;
        this.idToken = idToken;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(25, 55, 85));

        JLabel description = new JLabel(
                "Manage organization registrations and approvals."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 8));
        header.setBackground(new Color(245, 247, 250));
        header.add(title);
        header.add(description);

        add(header, BorderLayout.NORTH);

        totalOrganizationsLabel =
        new JLabel("Pending Organizations: 0");

totalOrganizationsLabel.setFont(
        new Font("Arial", Font.BOLD, 15)
);

String[] columns = {
        "Organization Name",
        "Registration Number",
        "Email",
        "Verification Status",
        "Organization ID"
};

tableModel = new DefaultTableModel(columns, 0) {

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};

organizationTable = new JTable(tableModel);
organizationTable.setRowHeight(30);

organizationTable.removeColumn(
        organizationTable.getColumnModel().getColumn(4)
);
approveButton = new JButton("Approve Organization");
rejectButton = new JButton("Reject Organization");

approveButton.setBackground(new Color(39, 174, 96));
approveButton.setForeground(Color.WHITE);

rejectButton.setBackground(new Color(231, 76, 60));
rejectButton.setForeground(Color.WHITE);

JScrollPane scrollPane =
        new JScrollPane(organizationTable);

JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
centerPanel.setBackground(new Color(245, 247, 250));

JPanel topPanel = new JPanel(new BorderLayout());
topPanel.setBackground(new Color(245, 247, 250));

topPanel.add(totalOrganizationsLabel, BorderLayout.NORTH);

JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
buttonPanel.setBackground(new Color(245, 247, 250));

buttonPanel.add(approveButton);
buttonPanel.add(rejectButton);
approveButton.addActionListener(e ->
        updateOrganizationStatus("VERIFIED")
);
rejectButton.addActionListener(e ->
        updateOrganizationStatus("REJECTED")
);

topPanel.add(buttonPanel, BorderLayout.SOUTH);

centerPanel.add(topPanel, BorderLayout.NORTH);
centerPanel.add(scrollPane, BorderLayout.CENTER);

add(centerPanel, BorderLayout.CENTER);
loadPendingOrganizations();
    }

    private void loadPendingOrganizations() {

    FirestoreService firestoreService = new FirestoreService();

    SwingWorker<String, Void> worker = new SwingWorker<>() {

        @Override
        protected String doInBackground() throws Exception {
            return firestoreService.getPendingOrganizations(idToken);
        }

        @Override
        protected void done() {

            try {

                String response = get();

                if (!response.startsWith("HTTP Status: 200")) {

                    JOptionPane.showMessageDialog(
                            AdminPanel.this,
                            "Could not load organizations.\n" + response,
                            "Firebase Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                displayOrganizations(response);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        AdminPanel.this,
                        "Error loading organizations: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    };

    worker.execute();
}

private java.util.List<String> extractDocuments(String response) {

    java.util.List<String> documents = new java.util.ArrayList<>();

    int searchFrom = 0;

    while (true) {

        int documentStart = response.indexOf("\"document\":", searchFrom);

        if (documentStart == -1) {
            break;
        }

        int objectStart = response.indexOf("{", documentStart);

        if (objectStart == -1) {
            break;
        }

        int braceCount = 0;
        boolean insideString = false;
        boolean escaped = false;

        for (int i = objectStart; i < response.length(); i++) {

            char ch = response.charAt(i);

            if (insideString) {

                if (escaped) {
                    escaped = false;
                } else if (ch == '\\') {
                    escaped = true;
                } else if (ch == '"') {
                    insideString = false;
                }

            } else {

                if (ch == '"') {
                    insideString = true;
                } else if (ch == '{') {
                    braceCount++;
                } else if (ch == '}') {
                    braceCount--;

                    if (braceCount == 0) {
                        documents.add(response.substring(objectStart, i + 1));
                        searchFrom = i + 1;
                        break;
                    }
                }
            }
        }

        if (braceCount != 0) {
            break;
        }
    }

    return documents;
}

private String getFieldValue(String document, String fieldName) {

    Pattern pattern = Pattern.compile(
            "\"" + Pattern.quote(fieldName)
            + "\"\\s*:\\s*\\{\\s*\"(?:stringValue|integerValue)\"\\s*:\\s*\"?([^\",}]+)\"?"
    );

    Matcher matcher = pattern.matcher(document);

    if (matcher.find()) {
        return matcher.group(1);
    }

    return "";
}

private void displayOrganizations(String response) {

    tableModel.setRowCount(0);

    java.util.List<String> documents = extractDocuments(response);

    for (String document : documents) {

        String role = getFieldValue(document, "role");
        String status = getFieldValue(document, "verificationStatus");

        if (!"Organization".equals(role)
                || !"PENDING".equals(status)) {
            continue;
        }

        Pattern idPattern = Pattern.compile(
        "\"name\"\\s*:\\s*\"[^\"]*/users/([^\"]+)\""
);

Matcher idMatcher = idPattern.matcher(document);

String organizationId = "";

if (idMatcher.find()) {
    organizationId = idMatcher.group(1);
}

        String organizationName =
                getFieldValue(document, "organizationName");

        String registrationNumber =
                getFieldValue(document, "registrationNumber");

        String email =
                getFieldValue(document, "email");

        tableModel.addRow(new Object[]{
                organizationName,
                registrationNumber,
                email,
                status,
                organizationId
        });
    }

    totalOrganizationsLabel.setText(
            "Pending Organizations: " + tableModel.getRowCount()
    );
}

private String getSelectedOrganizationId() {

    int selectedRow = organizationTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Please select an organization first.",
                "No Organization Selected",
                JOptionPane.WARNING_MESSAGE
        );

        return null;
    }

    int modelRow = organizationTable.convertRowIndexToModel(selectedRow);

    return tableModel.getValueAt(modelRow, 4).toString();
}

private void updateOrganizationStatus(String newStatus) {

    String organizationId = getSelectedOrganizationId();

    if (organizationId == null || organizationId.isBlank()) {
        JOptionPane.showMessageDialog(
                this,
                "Could not find the selected organization's Firebase ID.",
                "Invalid Organization",
                JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    String action = "VERIFIED".equals(newStatus)
            ? "approve"
            : "reject";

    int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to " + action + " this organization?",
            "Confirm Action",
            JOptionPane.YES_NO_OPTION
    );

    if (confirmation != JOptionPane.YES_OPTION) {
        return;
    }

    approveButton.setEnabled(false);
    rejectButton.setEnabled(false);

    FirestoreService firestoreService = new FirestoreService();

    SwingWorker<String, Void> worker = new SwingWorker<>() {

        @Override
        protected String doInBackground() throws Exception {
            return firestoreService.updateOrganizationVerification(
                    organizationId,
                    newStatus,
                    idToken
            );
        }

        @Override
        protected void done() {

            approveButton.setEnabled(true);
            rejectButton.setEnabled(true);

            try {

                String response = get();

                if (response.startsWith("HTTP Status: 200")) {

                    JOptionPane.showMessageDialog(
                            AdminPanel.this,
                            "Organization " + action + "d successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    loadPendingOrganizations();

                } else {

                    JOptionPane.showMessageDialog(
                            AdminPanel.this,
                            "Could not update organization.\n" + response,
                            "Firebase Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        AdminPanel.this,
                        "Error updating organization: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    };

    worker.execute();
}
}
