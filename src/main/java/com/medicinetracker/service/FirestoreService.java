package com.medicinetracker.service;

import com.medicinetracker.config.FirebaseConfig;
import com.medicinetracker.model.Medicine;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FirestoreService {

    private final HttpClient client = HttpClient.newHttpClient();

    // Add medicine details to Firestore
    public String addMedicine(Medicine medicine, String idToken)
            throws IOException, InterruptedException {

        // Generate a unique document ID
        String documentId = medicine.getMedicineId();

        if (documentId == null || documentId.isBlank()) {
            documentId = UUID.randomUUID().toString();
            medicine.setMedicineId(documentId);
        }

        // Firestore collection name
        String collection = "medicines";

        String url = FirebaseConfig.getFirestoreDatabaseUrl()
                + "/" + collection
                + "?documentId="
                + URLEncoder.encode(
                        documentId,
                        StandardCharsets.UTF_8
                );

        // Prepare medicine data in Firestore format
        String json = "{"
                + "\"fields\":{"

                + "\"medicineId\":{\"stringValue\":\""
                + escapeJson(medicine.getMedicineId()) + "\"},"

                + "\"medicineName\":{\"stringValue\":\""
                + escapeJson(medicine.getMedicineName()) + "\"},"

                + "\"category\":{\"stringValue\":\""
                + escapeJson(medicine.getCategory()) + "\"},"

                + "\"batchNumber\":{\"stringValue\":\""
                + escapeJson(medicine.getBatchNumber()) + "\"},"

                + "\"quantity\":{\"integerValue\":\""
                + medicine.getQuantity() + "\"},"

                + "\"unit\":{\"stringValue\":\""
                + escapeJson(medicine.getUnit()) + "\"},"

                + "\"expiryDate\":{\"stringValue\":\""
                + medicine.getExpiryDate() + "\"},"

                + "\"donationDate\":{\"stringValue\":\""
                + medicine.getDonationDate() + "\"},"

                + "\"donorName\":{\"stringValue\":\""
                + escapeJson(medicine.getDonorName()) + "\"},"

                + "\"donorId\":{\"stringValue\":\""
                + escapeJson(medicine.getDonorId()) + "\"}"

                + "}}";

        // Create HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + idToken)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        // Send request to Firebase
        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        // Return Firebase response
        return "HTTP Status: " + response.statusCode()
                + "\nResponse: " + response.body();
    }


// Publish a medicine listing for organizations to browse
public String createMedicineListing(
        Medicine medicine,
        String idToken)
        throws IOException, InterruptedException {

    String medicineId = medicine.getMedicineId();

    String url = FirebaseConfig.getFirestoreDatabaseUrl()
            + "/medicineListings?documentId="
            + URLEncoder.encode(medicineId, StandardCharsets.UTF_8);

    String json = "{"
            + "\"fields\":{"

            + "\"medicineId\":{\"stringValue\":\""
            + escapeJson(medicineId) + "\"},"

            + "\"medicineName\":{\"stringValue\":\""
            + escapeJson(medicine.getMedicineName()) + "\"},"

            + "\"category\":{\"stringValue\":\""
            + escapeJson(medicine.getCategory()) + "\"},"

            + "\"batchNumber\":{\"stringValue\":\""
            + escapeJson(medicine.getBatchNumber()) + "\"},"

            + "\"quantity\":{\"integerValue\":\""
            + medicine.getQuantity() + "\"},"

            + "\"unit\":{\"stringValue\":\""
            + escapeJson(medicine.getUnit()) + "\"},"

            + "\"expiryDate\":{\"stringValue\":\""
            + medicine.getExpiryDate() + "\"},"

            + "\"donorId\":{\"stringValue\":\""
            + escapeJson(medicine.getDonorId()) + "\"},"

            + "\"donorName\":{\"stringValue\":\""
            + escapeJson(medicine.getDonorName()) + "\"},"

            + "\"listingStatus\":{\"stringValue\":\"AVAILABLE\"}"

            + "}}";

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + idToken)
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

    HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
    );

    return "HTTP Status: " + response.statusCode()
            + "\nResponse: " + response.body();
}

    
    // Retrieve a user profile from Firestore
    public String getUserProfile(String userId, String idToken)
            throws IOException, InterruptedException {

        String documentId = URLEncoder.encode(
                userId,
                StandardCharsets.UTF_8
        );

        String url = FirebaseConfig.getFirestoreDatabaseUrl()
                + "/users/" + documentId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + idToken)
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        return "HTTP Status: " + response.statusCode()
                + "\nResponse: " + response.body();
    }

    // Retrieve organizations waiting for admin verification
public String getPendingOrganizations(String idToken)
        throws IOException, InterruptedException {

    String url = FirebaseConfig.getFirestoreDatabaseUrl()
            + ":runQuery";

    String json = "{"
            + "\"structuredQuery\":{"
            + "\"from\":[{\"collectionId\":\"users\"}],"
            + "\"where\":{"
            + "\"fieldFilter\":{"
            + "\"field\":{\"fieldPath\":\"verificationStatus\"},"
            + "\"op\":\"EQUAL\","
            + "\"value\":{\"stringValue\":\"PENDING\"}"
            + "}"
            + "}"
            + "}"
            + "}";

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + idToken)
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

    HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
    );

    return "HTTP Status: " + response.statusCode()
            + "\nResponse: " + response.body();
}

// Update an organization's verification status
public String updateOrganizationVerification(
        String organizationId,
        String newStatus,
        String idToken
) throws IOException, InterruptedException {

    if (!"VERIFIED".equals(newStatus)
            && !"REJECTED".equals(newStatus)) {
        throw new IllegalArgumentException("Invalid verification status.");
    }

    String encodedId = URLEncoder.encode(
            organizationId,
            StandardCharsets.UTF_8
    );

    String url = FirebaseConfig.getFirestoreDatabaseUrl()
            + "/users/" + encodedId
            + "?updateMask.fieldPaths=verificationStatus";

    String json = "{"
            + "\"fields\":{"
            + "\"verificationStatus\":{\"stringValue\":\""
            + newStatus + "\"}"
            + "}"
            + "}";

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + idToken)
            .method(
                    "PATCH",
                    HttpRequest.BodyPublishers.ofString(json)
            )
            .build();

    HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
    );

    return "HTTP Status: " + response.statusCode()
            + "\nResponse: " + response.body();
}


    // Escape special JSON characters
    private String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Save user profile details in Firestore
    public String saveUserProfile(
            String userId,
            String fullName,
            String email,
            String role,
            String organizationName,
            String registrationNumber,
            String idToken)
            throws IOException, InterruptedException {

        String documentId = URLEncoder.encode(
                userId,
                StandardCharsets.UTF_8
        );

        String url = FirebaseConfig.getFirestoreDatabaseUrl()
                + "/users/" + documentId;

        String verificationStatus =
                "Organization".equals(role)
                        ? "PENDING"
                        : "NOT_APPLICABLE";

        String json = "{"
                + "\"fields\":{"

                + "\"userId\":{\"stringValue\":\""
                + escapeJson(userId) + "\"},"

                + "\"fullName\":{\"stringValue\":\""
                + escapeJson(fullName) + "\"},"

                + "\"email\":{\"stringValue\":\""
                + escapeJson(email) + "\"},"

                + "\"role\":{\"stringValue\":\""
                + escapeJson(role) + "\"},"

                + "\"organizationName\":{\"stringValue\":\""
                + escapeJson(organizationName) + "\"},"

                + "\"registrationNumber\":{\"stringValue\":\""
                + escapeJson(registrationNumber) + "\"},"

                + "\"verificationStatus\":{\"stringValue\":\""
                + verificationStatus + "\"}"

                + "}}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + idToken)
                .method("PATCH",
                        HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        return "HTTP Status: " + response.statusCode()
                + "\nResponse: " + response.body();
    }

    // Retrieve all medicine documents from Firestore
    public String getAllMedicines(String userId, String idToken)
                throws IOException, InterruptedException {

        String url = FirebaseConfig.getFirestoreDatabaseUrl()
                        + ":runQuery";

        String json = "{"
                + "\"structuredQuery\":{"
                + "\"from\":[{\"collectionId\":\"medicines\"}],"
                + "\"where\":{"
                + "\"fieldFilter\":{"
                + "\"field\":{\"fieldPath\":\"donorId\"},"
                + "\"op\":\"EQUAL\","
                + "\"value\":{\"stringValue\":\""
                + escapeJson(userId) + "\"}"
                + "}"
                + "}"
                + "}"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + idToken)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
        );

        return "HTTP Status: " + response.statusCode()
                        + "\nResponse: " + response.body();
    }

    public String getAllDonations(String userId, String idToken)
                throws IOException, InterruptedException {

        String url = FirebaseConfig.getFirestoreDatabaseUrl()
                + ":runQuery";

        String json = "{"
                + "\"structuredQuery\":{"
                + "\"from\":[{\"collectionId\":\"medicines\"}],"
                + "\"where\":{"
                + "\"fieldFilter\":{"
                + "\"field\":{\"fieldPath\":\"donorId\"},"
                + "\"op\":\"EQUAL\","
                + "\"value\":{\"stringValue\":\""
                + escapeJson(userId) + "\"}"
                + "}"
                + "}"
                + "}"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + idToken)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        return "HTTP Status: " + response.statusCode()
                + "\nResponse: " + response.body();
        }


    // Retrieve all available medicine listings for organizations
    public String getAvailableMedicineListings(String idToken)
            throws IOException, InterruptedException {

        String url = FirebaseConfig.getFirestoreDatabaseUrl()
                + ":runQuery";

        String json = "{"
                + "\"structuredQuery\":{"
                + "\"from\":[{\"collectionId\":\"medicineListings\"}],"
                + "\"where\":{"
                + "\"fieldFilter\":{"
                + "\"field\":{\"fieldPath\":\"listingStatus\"},"
                + "\"op\":\"EQUAL\","
                + "\"value\":{\"stringValue\":\"AVAILABLE\"}"
                + "}"
                + "}"
                + "}"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + idToken)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        return "HTTP Status: " + response.statusCode()
                + "\nResponse: " + response.body();
    }


        // Create a unique donation request ID
public String generateRequestId() {
    return UUID.randomUUID().toString();
}

// Save a donation request to Firestore
public String createDonationRequest(
        String medicineId,
        String medicineName,
        String donorId,
        String organizationId,
        int requestedQuantity,
        String organizationName,
        String idToken)
        throws IOException, InterruptedException {

    String requestId = generateRequestId();

    String url = FirebaseConfig.getFirestoreDatabaseUrl()
            + "/donationRequests?documentId="
            + URLEncoder.encode(requestId, StandardCharsets.UTF_8);

    String requestDate = java.time.LocalDate.now().toString();

    String json = "{"
            + "\"fields\":{"

            + "\"requestId\":{\"stringValue\":\""
            + escapeJson(requestId) + "\"},"

            + "\"medicineId\":{\"stringValue\":\""
            + escapeJson(medicineId) + "\"},"

            + "\"medicineName\":{\"stringValue\":\""
            + escapeJson(medicineName) + "\"},"

            + "\"donorId\":{\"stringValue\":\""
            + escapeJson(donorId) + "\"},"

            + "\"organizationId\":{\"stringValue\":\""
            + escapeJson(organizationId) + "\"},"

            + "\"organizationName\":{\"stringValue\":\""
            + escapeJson(organizationName) + "\"},"

            + "\"requestedQuantity\":{\"integerValue\":\""
            + requestedQuantity + "\"},"

            + "\"requestDate\":{\"stringValue\":\""
            + requestDate + "\"},"

            + "\"status\":{\"stringValue\":\"PENDING\"}"

            + "}}";

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + idToken)
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

    HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
    );

    return "HTTP Status: " + response.statusCode()
            + "\nResponse: " + response.body();
}

}
