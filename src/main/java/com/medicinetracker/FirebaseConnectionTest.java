package com.medicinetracker;

import com.medicinetracker.service.AuthService;
import com.medicinetracker.service.FirestoreService;
import com.medicinetracker.model.Medicine;

import java.time.LocalDate;
import java.util.Scanner;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FirebaseConnectionTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        AuthService authService = new AuthService();
        FirestoreService firestoreService = new FirestoreService();

        try {

            System.out.println("==================================");
            System.out.println(" MEDICINE DONATION TRACKER");
            System.out.println(" FIREBASE CONNECTION TEST");
            System.out.println("==================================");

            System.out.println("\n1. Register new user");
            System.out.println("2. Login existing user");

            System.out.print("\nChoose option: ");
            int choice = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter email: ");
            String email = scanner.nextLine();

            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            String response;

            if (choice == 1) {

                response = authService.registerUser(
                        email, password
                );

            } else if (choice == 2) {

                response = authService.loginUser(
                        email, password
                );

            } else {

                System.out.println("Invalid option.");
                return;
            }

            // Extract Firebase ID token
            Pattern pattern = Pattern.compile(
                    "\"idToken\"\\s*:\\s*\"([^\"]+)\""
            );

            Matcher matcher = pattern.matcher(response);

            if (!matcher.find()) {

                System.out.println("\nAuthentication failed.");
                System.out.println("Firebase response: " + response);
                return;
            }

            String idToken = matcher.group(1);
            Pattern userIdPattern = Pattern.compile(
                    "\"localId\"\\s*:\\s*\"([^\"]+)\""
            );

            Matcher userIdMatcher = userIdPattern.matcher(response);

            if (!userIdMatcher.find()) {
                System.out.println("Could not retrieve Firebase user ID.");
                return;
            }

            String userId = userIdMatcher.group(1);

            System.out.println("Firebase user ID retrieved successfully.");

            System.out.println("\nSUCCESS: Firebase authentication successful!");

            System.out.println("\nRetrieving your medicines from Firestore...");

            String firestoreResponse =
                    firestoreService.getAllMedicines(userId, idToken);

            System.out.println("\nFirestore Query Response:");
            System.out.println(firestoreResponse);

            if (firestoreResponse.contains("HTTP Status: 200")) {
                System.out.println("\nSUCCESS: Medicine retrieval query worked!");
            } else {
                System.out.println("\nMedicine retrieval needs attention.");
            }

        } catch (Exception e) {

            System.out.println("\nERROR: " + e.getMessage());
            e.printStackTrace();

        } finally {

            scanner.close();
        }
    }
}
