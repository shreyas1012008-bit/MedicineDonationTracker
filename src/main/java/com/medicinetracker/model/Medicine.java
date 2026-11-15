package com.medicinetracker.model;

import java.time.LocalDate;

public class Medicine {

    // Medicine details
    private String medicineId;
    private String medicineName;
    private String category;
    private String batchNumber;

    // Quantity details
    private int quantity;
    private String unit;

    // Date details
    private LocalDate expiryDate;
    private LocalDate donationDate;

    // Donor details
    private String donorName;
    private String donorId;

    // Default constructor
    public Medicine() {
    }

    // Parameterized constructor
    public Medicine(String medicineId, String medicineName,
                    String category, String batchNumber,
                    int quantity, String unit,
                    LocalDate expiryDate, LocalDate donationDate,
                    String donorName, String donorId) {

        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.category = category;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.unit = unit;
        this.expiryDate = expiryDate;
        this.donationDate = donationDate;
        this.donorName = donorName;
        this.donorId = donorId;
    }

    // Getters and Setters

    public String getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(String medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDate getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(LocalDate donationDate) {
        this.donationDate = donationDate;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }

    // Check whether medicine has expired
    public boolean isExpired() {
        return expiryDate != null &&
               expiryDate.isBefore(LocalDate.now());
    }

    // Check whether medicine expires within given days
    public boolean isExpiringWithinDays(int days) {

        if (expiryDate == null || isExpired() || days < 0) {
            return false;
        }

        LocalDate today = LocalDate.now();

        return !expiryDate.isAfter(today.plusDays(days));
    }

    // Display medicine details
    @Override
    public String toString() {
        return "Medicine ID: " + medicineId +
               "\nMedicine Name: " + medicineName +
               "\nCategory: " + category +
               "\nBatch Number: " + batchNumber +
               "\nQuantity: " + quantity + " " + unit +
               "\nExpiry Date: " + expiryDate +
               "\nDonation Date: " + donationDate +
               "\nDonor Name: " + donorName;
    }
}
