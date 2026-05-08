/*
 * IGFSS Assignment 2
 * Login Screen
 */
package igfss_client;

import Security.SecurityUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import shared.RequestType;

import java.security.PublicKey;

/**
 * LoginScreen displays the login form for the IGFSS application.
 * It allows users to enter their email and password to log in.
 * If login fails, the user has a maximum of 3 attempts before
 * the login button is disabled.
 *
 * Security: The password is encrypted using the server's public key
 * (RSA asymmetric encryption via SecurityUtil) before being sent over
 * the network.
 */
public class LoginScreen {

    // Server connection details
    private static final String HOST = "localhost";
    private static final int PORT = 6000;

    // Maximum number of login attempts allowed
    private static final int MAX_ATTEMPTS = 3;

    // Track number of failed login attempts
    private int loginAttempts = 0;

    // The JavaFX scene for this screen
    private Scene scene;

    /**
     * Constructor. Builds the login scene.
     *
     * @param stage the primary stage (not used directly here but kept for consistency)
     */
    public LoginScreen(Stage stage) {
        buildScene();
    }

    /**
     * Builds all UI components for the login screen and assembles the scene.
     */
    private void buildScene() {
        // --- Title section ---
        Label titleLabel = new Label("Intergenerational Family Support System");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Label subLabel = new Label("Please log in to continue");
        subLabel.setFont(Font.font("Arial", 12));

        // --- Email field ---
        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();
        emailField.setPromptText("e.g. john@example.com");
        emailField.setMaxWidth(300);

        // --- Password field ---
        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setMaxWidth(300);

        // --- Status labels ---
        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: red;");

        Label attemptsLabel = new Label("");
        attemptsLabel.setStyle("-fx-text-fill: orange;");

        // --- Buttons ---
        Button loginButton = new Button("Login");
        loginButton.setMinWidth(130);
        loginButton.setDefaultButton(true);

        Button registerButton = new Button("New? Register Here");
        registerButton.setMinWidth(130);

        // --- Login button action ---
        loginButton.setOnAction(e -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            // Basic input validation
            if (email.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please enter both email and password.");
                return;
            }

            // Check if max attempts already reached
            if (loginAttempts >= MAX_ATTEMPTS) {
                statusLabel.setText("Too many failed attempts. Please restart the application.");
                return;
            }

            // Attempt login with the server
            doLogin(email, password, statusLabel, attemptsLabel, loginButton, passwordField);
        });

        // --- Register button action ---
        registerButton.setOnAction(e -> IGFSSApp.showRegisterScreen());

        // --- Layout assembly ---
        HBox buttonRow = new HBox(10, loginButton, registerButton);
        buttonRow.setAlignment(Pos.CENTER);

        VBox layout = new VBox(12);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.getChildren().addAll(
                titleLabel,
                subLabel,
                new Separator(),
                emailLabel, emailField,
                passwordLabel, passwordField,
                statusLabel,
                attemptsLabel,
                buttonRow
        );

        scene = new Scene(layout, 520, 400);
    }

    /**
     * Sends login credentials to the server and handles the response.
     *
     * @param email         the email entered by the user
     * @param password      the password entered by the user (plain text)
     * @param statusLabel   label to show error/success messages
     * @param attemptsLabel label to show remaining attempts
     * @param loginButton   the login button (to disable on lockout)
     * @param passwordField the password field (to clear on failure)
     */
    private void doLogin(String email, String password,
            Label statusLabel, Label attemptsLabel,
            Button loginButton, PasswordField passwordField) {

        Client client = new Client();
        try {
            // Step 1: Connect to server
            client.connectToServer(HOST, PORT);

            // Step 2: Send LOGIN command
            client.sendCommand(RequestType.LOGIN);

            // Step 3: Receive public key from server
            PublicKey publicKey = (PublicKey) client.receiveResponse();

            // Step 4: Encrypt the password using the server's public key
            String encryptedPassword = SecurityUtil.asyEncrypt(password, publicKey);

            // Step 5: Send email (plain) and encrypted password
            client.sendData(email);
            client.sendData(encryptedPassword);

            // Step 6: Receive result from server
            Object response = client.receiveResponse();

            if ("LOGIN_SUCCESS".equals(response)) {
                // Step 7: Receive the logged-in member's FIDN
                String fidn = (String) client.receiveResponse();

                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Login successful!");

                // Navigate to main menu
                IGFSSApp.showMainMenu(fidn);

            } else {
                // Login failed — count the attempt
                loginAttempts++;
                int remaining = MAX_ATTEMPTS - loginAttempts;
                passwordField.clear();

                if (remaining <= 0) {
                    statusLabel.setText("Login failed. No more attempts allowed.");
                    attemptsLabel.setText("Please restart the application.");
                    loginButton.setDisable(true);
                } else {
                    statusLabel.setText("Invalid email or password.");
                    attemptsLabel.setText("Attempts remaining: " + remaining);
                }
            }

        } catch (Exception ex) {
            statusLabel.setText("Connection error: " + ex.getMessage());
        } finally {
            client.closeConnection();
        }
    }

    /**
     * Returns the JavaFX scene for this screen.
     *
     * @return the login scene
     */
    public Scene getScene() {
        return scene;
    }
}
