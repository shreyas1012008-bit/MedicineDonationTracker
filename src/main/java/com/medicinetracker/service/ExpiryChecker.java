package com.medicinetracker.service;

import com.medicinetracker.model.Medicine;
import java.util.ArrayList;
import java.util.List;

public class ExpiryChecker {

    // Find all expired medicines
    public List<Medicine> getExpiredMedicines(
            List<Medicine> medicines) {

        List<Medicine> expired = new ArrayList<>();

        for (Medicine medicine : medicines) {
            if (medicine.isExpired()) {
                expired.add(medicine);
            }
        }

        return expired;
    }

    // Find medicines expiring within the next given days
    public List<Medicine> getExpiringMedicines(
            List<Medicine> medicines, int days) {

        List<Medicine> expiring = new ArrayList<>();

        for (Medicine medicine : medicines) {
            if (medicine.isExpiringWithinDays(days)) {
                expiring.add(medicine);
            }
        }

        return expiring;
    }

    // Find medicines that are currently safe
    public List<Medicine> getSafeMedicines(
            List<Medicine> medicines, int days) {

        List<Medicine> safe = new ArrayList<>();

        for (Medicine medicine : medicines) {

            if (!medicine.isExpired()
                    && !medicine.isExpiringWithinDays(days)) {

                safe.add(medicine);
            }
        }

        return safe;
    }
}
