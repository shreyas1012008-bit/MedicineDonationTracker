package com.medicinetracker.ui;

import javax.swing.*;
import java.awt.*;
import com.medicinetracker.model.Medicine;
import com.medicinetracker.service.FirestoreService;

public class AddMedicinePanel extends JPanel {
    private final String userId;
    private final String idToken;
    private final String donorName;

    private JTextField medicineNameField;
    private JComboBox<String> categoryBox;
    private JTextField batchNumberField;
    private JTextField quantityField;
    private JComboBox<String> unitBox;
    private JTextField expiryDateField;
    private JTextField donationDateField;
    private JTextField donorNameField;

    public AddMedicinePanel(String userId, String idToken, String donorName) {
        this.userId = userId;
        this.idToken = idToken;
        this.donorName = donorName;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        JLabel title = new JLabel("Add Medicine Donation");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(30, 45, 60));

        JLabel subtitle = new JLabel(
                "Enter the medicine details to register a donation."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(new Color(90, 100, 115));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(subtitle);

        JPanel form = new JPanel(new GridLayout(0, 2, 18, 18));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        medicineNameField = new JTextField();
        categoryBox = new JComboBox<>(new String[]{
                "Select Category",
                "Tablet",
                "Capsule",
                "Syrup",
                "Injection",
                "Ointment",
                "Other"
        });

        batchNumberField = new JTextField();
        quantityField = new JTextField();

        unitBox = new JComboBox<>(new String[]{
                "Tablets",
                "Capsules",
                "Bottles",
                "Vials",
                "Tubes",
                "Packs",
                "Other"
        });

        expiryDateField = new JTextField();
        donationDateField = new JTextField(
                java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy")
                )
        );
        donorNameField = new JTextField(donorName);
        donorNameField.setEditable(false);

        addField(form, "Medicine Name", medicineNameField);
        addField(form, "Category", categoryBox);
        addField(form, "Batch Number", batchNumberField);
        addField(form, "Quantity", quantityField);
        addField(form, "Unit", unitBox);
        addField(form, "Expiry Date (DD-MM-YYYY)", expiryDateField);
        addField(form, "Donation Date (DD-MM-YYYY)", donationDateField);
        addField(form, "Donor Name", donorNameField);

        JButton saveButton = new JButton("Save Medicine");
        saveButton.setFont(new Font("Arial", Font.BOLD, 15));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBackground(new Color(35, 125, 85));
        saveButton.setFocusPainted(false);

        JButton clearButton = new JButton("Clear Form");
        clearButton.setFont(new Font("Arial", Font.BOLD, 15));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        buttons.add(clearButton);
        buttons.add(saveButton);

        clearButton.addActionListener(e -> clearForm());
        saveButton.addActionListener(e -> validateForm());

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(heading, BorderLayout.NORTH);
        center.add(form, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        add(center, BorderLayout.NORTH);
    }

    private void addField(JPanel panel, String label, JComponent field) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 14));
        fieldLabel.setForeground(new Color(50, 60, 75));

        JPanel fieldPanel = new JPanel(new BorderLayout(0, 7));
        fieldPanel.setOpaque(false);
        fieldPanel.add(fieldLabel, BorderLayout.NORTH);
        fieldPanel.add(field, BorderLayout.CENTER);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 36));

        panel.add(fieldPanel);
    }

    private void clearForm() {
        medicineNameField.setText("");
        categoryBox.setSelectedIndex(0);
        batchNumberField.setText("");
        quantityField.setText("");
        unitBox.setSelectedIndex(0);
        expiryDateField.setText("");
        donationDateField.setText(
                java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy")
                )
        );
        donorNameField.setText(donorName);
    }

    private void validateForm() {
        String name = medicineNameField.getText().trim();
        String batch = batchNumberField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String expiryText = expiryDateField.getText().trim();
        String donor = donorNameField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String unit = (String) unitBox.getSelectedItem();

        if (name.isEmpty() || batch.isEmpty() ||
                quantityText.isEmpty() || expiryText.isEmpty() ||
                donationDateField.getText().trim().isEmpty() ||
                donor.isEmpty() || categoryBox.getSelectedIndex() == 0) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all medicine details.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText);

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Quantity must be greater than zero.");
                return;
            }
            
            java.time.format.DateTimeFormatter dateFormatter =
                        java.time.format.DateTimeFormatter
                                .ofPattern("dd-MM-uuuu")
                                .withResolverStyle(
                                        java.time.format.ResolverStyle.STRICT
                                );

           java.time.LocalDate expiryDate =
                        java.time.LocalDate.parse(expiryText, dateFormatter);

           String donationText = donationDateField.getText().trim();

           java.time.LocalDate donationDate =
                        java.time.LocalDate.parse(donationText, dateFormatter);

           if (donationDate.isAfter(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Donation date cannot be in the future.",
                        "Invalid Donation Date",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (expiryDate.isBefore(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "Expired medicines cannot be registered for donation.",
                        "Invalid Expiry Date",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Medicine medicine = new Medicine(
                null,
                name,
                category,
                batch,
                quantity,
                unit,
                expiryDate,
                donationDate,
                donor,
                userId
            );

            FirestoreService firestoreService = new FirestoreService();

            SwingWorker<String, Void> worker = new SwingWorker<>() {

                
@Override
protected String doInBackground() throws Exception {

    // First save medicine in the donor's inventory
    String medicineResponse =
            firestoreService.addMedicine(medicine, idToken);

    if (!medicineResponse.startsWith("HTTP Status: 200")) {
        return "MEDICINE_SAVE_FAILED\n" + medicineResponse;
    }

    // Then publish the medicine for organizations
    String listingResponse =
            firestoreService.createMedicineListing(medicine, idToken);

    if (!listingResponse.startsWith("HTTP Status: 200")) {
        return "LISTING_FAILED\n"
                + "Medicine was saved in inventory, "
                + "but marketplace publishing failed.\n"
                + listingResponse;
    }

    return "HTTP Status: 200\n"
            + "Medicine saved and marketplace listing published successfully!";
}


                @Override
                protected void done() {
                        try {
                                String response = get();

                                if (response.startsWith("HTTP Status: 200")) {
                                        JOptionPane.showMessageDialog(
                                                AddMedicinePanel.this,
                                                "Medicine successfully saved and published to the marketplace!",
                                                "Success",
                                                JOptionPane.INFORMATION_MESSAGE
                                        );

                                        clearForm();

                                } 
else if (response.startsWith("LISTING_FAILED")) {

    JOptionPane.showMessageDialog(
            AddMedicinePanel.this,
            response.substring("LISTING_FAILED\n".length()),
            "Marketplace Publishing Failed",
            JOptionPane.WARNING_MESSAGE
    );

} else {

    JOptionPane.showMessageDialog(
            AddMedicinePanel.this,
            "Could not save medicine.\n" + response,
            "Firebase Error",
            JOptionPane.ERROR_MESSAGE
    );
}


                        } catch (Exception ex) {
                                JOptionPane.showMessageDialog(
                                        AddMedicinePanel.this,
                                        "Error saving medicine: " + ex.getMessage(),
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE
                                );
                        }
                }
            };

            worker.execute();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid whole number for quantity.");
        } catch (java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter both dates in DD-MM-YYYY format.\nExample: 14-11-2026",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE
                );
        }
    }
}