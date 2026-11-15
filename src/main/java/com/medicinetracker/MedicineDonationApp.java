package com.medicinetracker;

import com.medicinetracker.ui.LoginPanel;
import javax.swing.*;

public class MedicineDonationApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Medicine Donation and Expiry Tracker");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new LoginPanel());
            frame.setVisible(true);
        });
    }
}
