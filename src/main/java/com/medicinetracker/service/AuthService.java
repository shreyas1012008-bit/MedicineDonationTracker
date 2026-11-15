package com.medicinetracker.service;

import com.medicinetracker.config.FirebaseConfig;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthService {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    // Result returned after Firebase authentication
    public static class AuthResult {

        private final boolean success;
        private final String idToken;
        private final String userId;
        private final String email;
        private final String errorMessage;

        public AuthResult(boolean success, String idToken,
                          String userId, String email,
                          String errorMessage) {

            this.success = success;
            this.idToken = idToken;
            this.userId = userId;
            this.email = email;
            this.errorMessage = errorMessage;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getIdToken() {
            return idToken;
        }

        public String getUserId() {
            return userId;
        }

        public String getEmail() {
            return email;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    // Existing registration method - retained for compatibility
    public String registerUser(String email, String password)
            throws IOException, InterruptedException {

        return sendRequest(
                "/accounts:signUp",
                email,
                password
        );
    }

    // Existing login method - retained for compatibility
    public String loginUser(String email, String password)
            throws IOException, InterruptedException {

        return sendRequest(
                "/accounts:signInWithPassword",
                email,
                password
        );
    }

    // Registration with structured result
    public AuthResult registerUserWithResult(
            String email, String password)
            throws IOException, InterruptedException {

        String response = registerUser(email, password);
        return parseAuthResponse(response);
    }

    // Login with structured result
    public AuthResult loginUserWithResult(
            String email, String password)
            throws IOException, InterruptedException {

        String response = loginUser(email, password);
        return parseAuthResponse(response);
    }

    // Send authentication request
    private String sendRequest(String endpoint,
                               String email,
                               String password)
            throws IOException, InterruptedException {

        String apiKey = URLEncoder.encode(
                FirebaseConfig.API_KEY,
                StandardCharsets.UTF_8
        );

        String url = FirebaseConfig.AUTH_URL
                + endpoint + "?key=" + apiKey;

        String json = "{"
                + "\"email\":\"" + escapeJson(email) + "\","
                + "\"password\":\"" + escapeJson(password) + "\","
                + "\"returnSecureToken\":true"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        return response.body();
    }

    // Interpret Firebase authentication response
    private AuthResult parseAuthResponse(String response) {

        String idToken = extractJsonValue(response, "idToken");
        String userId = extractJsonValue(response, "localId");
        String email = extractJsonValue(response, "email");

        if (idToken != null && userId != null) {
            return new AuthResult(
                    true,
                    idToken,
                    userId,
                    email,
                    null
            );
        }

        String error = extractJsonValue(response, "message");

        if (error == null) {
            error = "Authentication failed. Please try again.";
        }

        return new AuthResult(
                false,
                null,
                null,
                null,
                getFriendlyError(error)
        );
    }

    // Extract a string value from Firebase JSON response
    private String extractJsonValue(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key)
                        + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }

        return null;
    }

    // Convert Firebase error codes into readable messages
    private String getFriendlyError(String error) {

        switch (error) {

            case "EMAIL_EXISTS":
                return "This email is already registered.";

            case "INVALID_EMAIL":
                return "Please enter a valid email address.";

            case "WEAK_PASSWORD":
                return "Please choose a stronger password.";

            case "EMAIL_NOT_FOUND":
            case "INVALID_LOGIN_CREDENTIALS":
                return "Incorrect email or password.";

            case "INVALID_PASSWORD":
                return "Incorrect password.";

            case "USER_DISABLED":
                return "This account has been disabled.";

            case "TOO_MANY_ATTEMPTS_TRY_LATER":
                return "Too many attempts. Please try again later.";

            case "OPERATION_NOT_ALLOWED":
                return "This authentication method is not enabled.";

            default:
                return "Firebase authentication failed: " + error;
        }
    }

    // Escape JSON special characters
    private String escapeJson(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Decode common JSON escape sequences
    private String unescapeJson(String value) {

        return value.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\b", "\b")
                .replace("\\f", "\f");
    }
}
