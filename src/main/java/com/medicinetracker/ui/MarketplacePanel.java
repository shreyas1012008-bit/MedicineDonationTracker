package com.medicinetracker.ui;

import com.medicinetracker.service.FirestoreService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarketplacePanel extends JPanel {

    private final String userId;
    private final String idToken;
    private JTable medicineTable;
    private DefaultTableModel tableModel;
    private JLabel totalMedicinesLabel;

    public MarketplacePanel(String userId, String idToken) {

        this.userId = userId;
        this.idToken = idToken;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        // Marketplace heading
JPanel headerPanel = new JPanel(new BorderLayout());
headerPanel.setBackground(new Color(245, 247, 250));

JLabel title = new JLabel("Medicine Marketplace");
title.setFont(new Font("Arial", Font.BOLD, 24));
title.setForeground(new Color(25, 55, 85));

JLabel description = new JLabel(
        "Browse available medicines and request donations from donors."
);
description.setFont(new Font("Arial", Font.PLAIN, 13));

JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
titlePanel.setBackground(new Color(245, 247, 250));
titlePanel.add(title);
titlePanel.add(description);

headerPanel.add(titlePanel, BorderLayout.WEST);
add(headerPanel, BorderLayout.NORTH);

// Total available medicines
totalMedicinesLabel = new JLabel("Total Available Medicines: 0");
totalMedicinesLabel.setFont(new Font("Arial", Font.BOLD, 14));
totalMedicinesLabel.setForeground(new Color(25, 55, 85));

// Marketplace table
String[] columns = {
        "Medicine Name",
        "Category",
        "Batch Number",
        "Available Quantity",
        "Unit",
        "Expiry Date",
        "Donor Name"
};

tableModel = new DefaultTableModel(columns, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};

medicineTable = new JTable(tableModel);
medicineTable.setRowHeight(30);
medicineTable.setFont(new Font("Arial", Font.PLAIN, 13));
medicineTable.getTableHeader().setFont(
        new Font("Arial", Font.BOLD, 13)
);
medicineTable.setSelectionMode(
        ListSelectionModel.SINGLE_SELECTION
);

// Table container
JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
tablePanel.setBackground(new Color(245, 247, 250));
tablePanel.add(totalMedicinesLabel, BorderLayout.NORTH);

JScrollPane scrollPane = new JScrollPane(medicineTable);
tablePanel.add(scrollPane, BorderLayout.CENTER);

add(tablePanel, BorderLayout.CENTER);

// Load available medicine listings from Firebase
loadListings();
    }

    private void loadListings() {

    FirestoreService firestoreService = new FirestoreService();

    SwingWorker<String, Void> worker = new SwingWorker<>() {

        @Override
        protected String doInBackground() throws Exception {
            return firestoreService.getAvailableMedicineListings(idToken);
        }

        @Override
        protected void done() {
            try {
                String response = get();

                if (!response.startsWith("HTTP Status: 200")) {
                    JOptionPane.showMessageDialog(
                            MarketplacePanel.this,
                            "Could not load marketplace listings.\n" + response,
                            "Firebase Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                displayListings(response);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        MarketplacePanel.this,
                        "Error loading marketplace: " + ex.getMessage(),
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

    int searchPosition = 0;

    while (true) {

        int documentStart = response.indexOf(
                "\"document\":",
                searchPosition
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
                        documents.add(
                                response.substring(start, i + 1)
                        );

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

private void displayListings(String response) {

    tableModel.setRowCount(0);

    java.util.List<String> documents = extractDocuments(response);

    DateTimeFormatter displayFormatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    for (String document : documents) {

        String name = getFieldValue(document, "medicineName");
        String category = getFieldValue(document, "category");
        String batch = getFieldValue(document, "batchNumber");
        String quantity = getFieldValue(document, "quantity");
        String unit = getFieldValue(document, "unit");
        String expiry = getFieldValue(document, "expiryDate");
        String donorName = getFieldValue(document, "donorName");

        try {

            LocalDate expiryDate = LocalDate.parse(expiry);

            // Do not display expired medicines
            if (expiryDate.isBefore(LocalDate.now())) {
                continue;
            }

            String formattedExpiry =
                    expiryDate.format(displayFormatter);

            tableModel.addRow(new Object[] {
                    name,
                    category,
                    batch,
                    quantity,
                    unit,
                    formattedExpiry,
                    donorName
            });

        } catch (Exception ex) {
            // Skip records with invalid expiry dates
            continue;
        }
    }

    totalMedicinesLabel.setText(
            "Total Available Medicines: " + tableModel.getRowCount()
    );
}
}