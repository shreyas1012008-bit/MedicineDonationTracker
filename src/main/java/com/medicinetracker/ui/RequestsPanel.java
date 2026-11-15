package com.medicinetracker.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RequestsPanel extends JPanel {

    private final String userId;
    private final String idToken;
    private final String role;

    private JTable requestTable;
    private DefaultTableModel tableModel;
    private JLabel totalRequestsLabel;

    public RequestsPanel(String userId, String idToken, String role) {

        this.userId = userId;
        this.idToken = idToken;
        this.role = role;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("Donation Requests");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(25, 55, 85));

        JLabel description = new JLabel(
                role.equals("Donor")
                ? "View and manage requests for your listed medicines."
                : "Browse medicines and manage your donation requests."
        );
        description.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.add(title);
        headerPanel.add(description);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
        refreshButton.setFocusPainted(false);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.add(headerPanel, BorderLayout.CENTER);
        topPanel.add(refreshButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Medicine Name",
                "Batch Number",
                "Quantity",
                "Organization",
                "Request Date",
                "Request Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        requestTable = new JTable(tableModel);
        requestTable.setRowHeight(35);
        requestTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(requestTable);

        totalRequestsLabel = new JLabel("Total Requests: 0");
        totalRequestsLabel.setFont(new Font("Arial", Font.BOLD, 15));
        totalRequestsLabel.setForeground(new Color(25, 55, 85));

        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(new Color(245, 247, 250));
        tablePanel.add(totalRequestsLabel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }
}
