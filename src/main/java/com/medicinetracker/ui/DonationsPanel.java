package com.medicinetracker.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.medicinetracker.service.FirestoreService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DonationsPanel extends JPanel {

    private final String userId;
    private final String idToken;

    private JTable donationTable;
    private DefaultTableModel tableModel;
    private JLabel totalDonationsLabel;

    public DonationsPanel(String userId, String idToken) {

        this.userId = userId;
        this.idToken = idToken;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        // Heading
        JLabel title = new JLabel("Donations");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(25, 55, 85));

        JLabel description = new JLabel(
                "View and track your medicine donations."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headerPanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );
        headerPanel.setBackground(new Color(245, 247, 250));

        headerPanel.add(title);
        headerPanel.add(description);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadDonations());

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(headerPanel, BorderLayout.CENTER);
        topPanel.add(refreshButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Donation table
        String[] columns = {
                "Medicine Name",
                "Batch Number",
                "Quantity",
                "Expiry Date",
                "Donation Status",
                "Organization"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        donationTable = new JTable(tableModel);
        donationTable.setRowHeight(35);

        donationTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(donationTable);

        totalDonationsLabel = new JLabel("Total Donations: 0");
        totalDonationsLabel.setFont(new Font("Arial", Font.BOLD, 15));
        totalDonationsLabel.setForeground(new Color(25, 55, 85));

        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(new Color(245, 247, 250));
        tablePanel.add(totalDonationsLabel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
        loadDonations();
    }

    private void loadDonations() {

    FirestoreService firestoreService = new FirestoreService();

    SwingWorker<String, Void> worker = new SwingWorker<>() {

        @Override
        protected String doInBackground() throws Exception {
            return firestoreService.getAllDonations(userId, idToken);
        }

        @Override
        protected void done() {
            try {
                String response = get();

                if (!response.startsWith("HTTP Status: 200")) {
                    JOptionPane.showMessageDialog(
                            DonationsPanel.this,
                            "Could not load donations.\n" + response,
                            "Firebase Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                displayDonations(response);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        DonationsPanel.this,
                        "Error loading donations: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    };

    worker.execute();
}

    private void displayDonations(String response) {

    tableModel.setRowCount(0);

    java.util.List<String> documents = extractDocuments(response);

    DateTimeFormatter inputFormatter =
            DateTimeFormatter.ISO_LOCAL_DATE;

    DateTimeFormatter outputFormatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    for (String document : documents) {

        String medicineName =
                getFieldValue(document, "medicineName");

        String batchNumber =
                getFieldValue(document, "batchNumber");

        String quantity =
                getFieldValue(document, "quantity");

        String expiryDate =
                getFieldValue(document, "expiryDate");

        String formattedExpiryDate = expiryDate;

        try {
            if (!expiryDate.isEmpty()) {
                formattedExpiryDate = LocalDate.parse(
                        expiryDate, inputFormatter
                ).format(outputFormatter);
            }
        } catch (Exception ex) {
            formattedExpiryDate = expiryDate;
        }

        tableModel.addRow(new Object[] {
                medicineName,
                batchNumber,
                quantity,
                formattedExpiryDate,
                "Listed",
                "Not assigned"
        });
    }

    totalDonationsLabel.setText(
            "Total Donations: " + documents.size()
    );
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

private java.util.List<String> extractDocuments(String response) {

    java.util.List<String> documents = new java.util.ArrayList<>();

    int searchPosition = 0;

    while (true) {

        int documentStart = response.indexOf(
                "\"document\":", searchPosition
        );

        if (documentStart == -1) {
            break;
        }

        int start = response.indexOf("{", documentStart);

        if (start == -1) {
            break;
        }

        int depth = 0;
        boolean insideString = false;
        boolean escaped = false;

        for (int i = start; i < response.length(); i++) {

            char current = response.charAt(i);

            if (insideString) {
                if (escaped) {
                    escaped = false;
                } else if (current == '\\') {
                    escaped = true;
                } else if (current == '"') {
                    insideString = false;
                }
            } else {
                if (current == '"') {
                    insideString = true;
                } else if (current == '{') {
                    depth++;
                } else if (current == '}') {
                    depth--;

                    if (depth == 0) {
                        documents.add(response.substring(start, i + 1));
                        searchPosition = i + 1;
                        break;
                    }
                }
            }
        }

        if (depth != 0) {
            break;
        }
    }

    return documents;
}
}