package com.medicinetracker.config;

public class FirebaseConfig {

    // Firebase project details
    public static final String PROJECT_ID =
            "medicinedonationtracker-b6368";

    // Firebase Web API Key
    public static final String API_KEY =
            "AIzaSyCYuOYN3Vba2XQIAhT44ped9a_tRZi8nLo";

    // Firebase Authentication URL
    public static final String AUTH_URL =
            "https://identitytoolkit.googleapis.com/v1";

    // Firestore REST API URL
    public static final String FIRESTORE_URL =
            "https://firestore.googleapis.com/v1";

    // Get Firestore database URL
    public static String getFirestoreDatabaseUrl() {

        return FIRESTORE_URL
                + "/projects/"
                + PROJECT_ID
                + "/databases/(default)/documents";
    }
}
