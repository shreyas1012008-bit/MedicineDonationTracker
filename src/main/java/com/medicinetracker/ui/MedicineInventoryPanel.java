package com.medicinetracker.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import com.medicinetracker.service.FirestoreService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MedicineInventoryPanel extends JPanel {

    private final String userId;
    private final String idToken;

    private JTable medicineTable;
    private DefaultTableModel tableModel;
    private JLabel totalCountLabel;
    private TableRowSorter<DefaultTableModel> sorter;

    public MedicineInventoryPanel(String userId, String idToken) {

        this.userId = userId;
        this.idToken = idToken;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Medicine Inventory");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(25, 55, 85));

        JLabel description = new JLabel(
                "View and manage your registered medicine donations."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(new Color(245, 247, 250));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        textPanel.setBackground(new Color(245, 247, 250));

        textPanel.add(title);
        textPanel.add(description);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> loadMedicines());

        headerPanel.add(textPanel, BorderLayout.CENTER);
        headerPanel.add(refreshButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
        totalCountLabel = new JLabel("Total Medicines: 0");
        totalCountLabel.setFont(new Font("Arial", Font.BOLD, 15));
        totalCountLabel.setForeground(new Color(25, 55, 85));

        String[] columns = {
                "Medicine Name",
                "Category",
                "Batch Number",
                "Quantity",
                "Expiry Date",
                "Donation Date",
                "Donor Name",
                "Unit",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        medicineTable = new JTable(tableModel);
        medicineTable.setRowHeight(35);
        medicineTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        medicineTable.getColumnModel().getColumn(8)
                .setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component component = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );

                if (!isSelected) {

                    String status = value == null ? "" : value.toString();

                    switch (status) {
                        case "Available":
                            component.setForeground(new Color(39, 174, 96));
                            break;

                        case "Expiring Soon":
                            component.setForeground(new Color(230, 126, 34));
                            break;

                        case "Expired":
                            component.setForeground(new Color(231, 76, 60));
                            break;

                        default:
                            component.setForeground(Color.GRAY);
                            break;
                    }

                }

                return component;
            }
        });

        sorter = new TableRowSorter<>(tableModel);
        medicineTable.setRowSorter(sorter);

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setToolTipText("Search medicines...");

        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(new Color(245, 247, 250));

        JLabel searchLabel = new JLabel("Search:");
        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            private void filterMedicines() {
                String text = searchField.getText().trim();

                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                        RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(text)
                        )
                    );
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterMedicines();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterMedicines();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterMedicines();
            }
        });

        JScrollPane scrollPane = new JScrollPane(medicineTable);

        JPanel inventoryPanel = new JPanel(new BorderLayout(10, 10));
        inventoryPanel.setBackground(new Color(245, 247, 250));
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 247, 250));

        topPanel.add(totalCountLabel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        inventoryPanel.add(topPanel, BorderLayout.NORTH);
        inventoryPanel.add(scrollPane, BorderLayout.CENTER);

        add(inventoryPanel, BorderLayout.CENTER);

        loadMedicines();
    }

    private void loadMedicines() {

        FirestoreService firestoreService = new FirestoreService();

        SwingWorker<String, Void> worker = new SwingWorker<>() {

            @Override
            protected String doInBackground() throws Exception {
                return firestoreService.getAllMedicines(userId, idToken);
            }

            @Override
            protected void done() {
                try {
                    String response = get();

                    if (!response.startsWith("HTTP Status: 200")) {
                        JOptionPane.showMessageDialog(
                                MedicineInventoryPanel.this,
                                "Could not load medicines.\n" + response,
                                "Firebase Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    displayMedicines(response);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            MedicineInventoryPanel.this,
                            "Error loading medicines: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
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
    private void displayMedicines(String response) {
        tableModel.setRowCount(0);
        totalCountLabel.setText("Total Medicines: 0");
        java.util.List<String> documents = extractDocuments(response);

        DateTimeFormatter inputFormatter =
                DateTimeFormatter.ISO_LOCAL_DATE;

        DateTimeFormatter displayFormatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy");

        for (String document : documents) {

            String name = getFieldValue(document, "medicineName");
            String category = getFieldValue(document, "category");
            String batch = getFieldValue(document, "batchNumber");
            String quantity = getFieldValue(document, "quantity");
            String expiry = getFieldValue(document, "expiryDate");
            String donationDate = getFieldValue(document, "donationDate");
            String donorName = getFieldValue(document, "donorName");
            String unit = getFieldValue(document, "unit");

            String status = "Unknown";
            String displayExpiry = expiry;
            String displayDonationDate = donationDate;

            try {

                LocalDate expiryDate =
                        LocalDate.parse(expiry, inputFormatter);

                displayExpiry =
                        expiryDate.format(displayFormatter);

                try {
                    LocalDate donationDateValue =
                            LocalDate.parse(donationDate, inputFormatter);

                    displayDonationDate =
                            donationDateValue.format(displayFormatter);

                } catch (Exception ex) {
                    displayDonationDate = "Unknown";
                }

                if (expiryDate.isBefore(LocalDate.now())) {
                    status = "Expired";
                } else if (!expiryDate.isAfter(LocalDate.now().plusDays(30))) {
                    status = "Expiring Soon";
                } else {
                    status = "Available";
                }

            } catch (Exception ex) {
                status = "Invalid Expiry Date";
            }

            tableModel.addRow(new Object[] {
                    name,
                    category,
                    batch,
                    quantity,
                    displayExpiry,
                    displayDonationDate,
                    donorName,
                    unit,
                    status
            });
            totalCountLabel.setText(
                    "Total Medicines: " + tableModel.getRowCount()
            );
        }
    }
}