/*
 * IGFSS Assignment 2
 * Registration Screen
 */
package igfss_client;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import shared.Child;
import shared.OlderCouple;
import shared.RequestType;
import shared.YoungFamily;
import Security.SecurityUtil;
import java.security.PublicKey;
import shared.Member;

/**
 * RegisterScreen displays the registration form for the IGFSS application.
 * It uses a TabPane to separate the two registration types:
 * - Tab 1: Register Older Couple
 * - Tab 2: Register Young Family
 *
 * Both forms include a password field with validation rules:
 * - Minimum 10 characters
 * - Must contain both letters and numbers
 *
 * After successful registration, the user is sent back to the login screen.
 */
public class RegisterScreen {

    // Server connection details
    private static final String HOST = "localhost";
    private static final int PORT = 6000;

    // The JavaFX scene for this screen
    private Scene scene;

    /**
     * Constructor. Builds the registration scene.
     *
     * @param stage the primary stage
     */
    public RegisterScreen(Stage stage) {
        buildScene();
    }

    /**
     * Builds all UI components and assembles the registration scene.
     */
    private void buildScene() {
        // --- Title ---
        Label titleLabel = new Label("Register New Member");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // --- Tab Pane ---
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab olderCoupleTab = new Tab("Older Couple", buildOlderCoupleForm());
        Tab youngFamilyTab = new Tab("Young Family", buildYoungFamilyForm());

        tabPane.getTabs().addAll(olderCoupleTab, youngFamilyTab);

        // --- Back button ---
        Button backButton = new Button("Back to Login");
        backButton.setOnAction(e -> IGFSSApp.showLoginScreen());

        // --- Layout ---
        VBox layout = new VBox(12);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.getChildren().addAll(titleLabel, tabPane, backButton);

        scene = new Scene(layout, 560, 680);
    }

    /**
     * Builds the form for registering an Older Couple.
     *
     * @return a VBox containing all form fields for older couple registration
     */
    private VBox buildOlderCoupleForm() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(20));

        // --- Form fields ---
        TextField spouse1Field = new TextField();
        spouse1Field.setPromptText("Spouse 1 full name");

        TextField spouse2Field = new TextField();
        spouse2Field.setPromptText("Spouse 2 full name");

        TextField phone1Field = new TextField();
        phone1Field.setPromptText("10 digits, e.g. 0412345678");

        TextField phone2Field = new TextField();
        phone2Field.setPromptText("10 digits, e.g. 0498765432");

        TextField email1Field = new TextField();
        email1Field.setPromptText("e.g. john@example.com");

        TextField email2Field = new TextField();
        email2Field.setPromptText("e.g. jane@example.com");

        TextField addressField = new TextField();
        addressField.setPromptText("Full home address");

        TextField yearsMarriedField = new TextField();
        yearsMarriedField.setPromptText("Must be 20 or more");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Min 10 chars, letters + numbers");

        Label passwordHintLabel = new Label("Password: min 10 characters, must include letters and numbers");
        passwordHintLabel.setStyle("-fx-text-fill: grey; -fx-font-size: 11;");

        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setWrapText(true);

        Button registerButton = new Button("Register Older Couple");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        // --- Register action ---
        registerButton.setOnAction(e -> {
            String spouse1 = spouse1Field.getText().trim();
            String spouse2 = spouse2Field.getText().trim();
            String phone1  = phone1Field.getText().trim();
            String phone2  = phone2Field.getText().trim();
            String email1  = email1Field.getText().trim();
            String email2  = email2Field.getText().trim();
            String address = addressField.getText().trim();
            String yearsText = yearsMarriedField.getText().trim();
            String password = passwordField.getText();

            // Validate all fields are filled
            if (spouse1.isEmpty() || spouse2.isEmpty() || phone1.isEmpty() || phone2.isEmpty()
                    || email1.isEmpty() || email2.isEmpty() || address.isEmpty()
                    || yearsText.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill in all fields.");
                return;
            }

            // Validate phone numbers
            if (!isValidPhone(phone1) || !isValidPhone(phone2)) {
                statusLabel.setText("Phone numbers must be exactly 10 digits.");
                return;
            }

            // Validate email addresses
            if (!isValidEmail(email1) || !isValidEmail(email2)) {
                statusLabel.setText("Please enter valid email addresses.");
                return;
            }

            // Validate years married
            int yearsMarried;
            try {
                yearsMarried = Integer.parseInt(yearsText);
                if (yearsMarried < 20) {
                    statusLabel.setText("Years married must be 20 or more.");
                    return;
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Years married must be a number.");
                return;
            }

            // Validate password
            if (!isValidPassword(password)) {
                statusLabel.setText("Password must be at least 10 characters and contain both letters and numbers.");
                return;
            }

            // Build OlderCouple object and send to server
            OlderCouple olderCouple = new OlderCouple(
                    null, spouse1, spouse2, phone1, phone2,
                    email1, email2, address, yearsMarried
            );
            olderCouple.setPassword(password);

            doRegister(RequestType.REGISTER_OLDER, olderCouple, statusLabel);
        });

        // --- Assemble form ---
        form.getChildren().addAll(
                makeRow("Spouse 1 Name:", spouse1Field),
                makeRow("Spouse 2 Name:", spouse2Field),
                makeRow("Phone 1:", phone1Field),
                makeRow("Phone 2:", phone2Field),
                makeRow("Email 1:", email1Field),
                makeRow("Email 2:", email2Field),
                makeRow("Address:", addressField),
                makeRow("Years Married:", yearsMarriedField),
                makeRow("Password:", passwordField),
                passwordHintLabel,
                statusLabel,
                registerButton
        );

        return form;
    }

    /**
     * Builds the form for registering a Young Family.
     *
     * @return a VBox containing all form fields for young family registration
     */
    private VBox buildYoungFamilyForm() {
        VBox form = new VBox(10);
        form.setPadding(new Insets(20));

        // --- Common fields ---
        TextField spouse1Field = new TextField();
        spouse1Field.setPromptText("Spouse 1 full name");

        TextField spouse2Field = new TextField();
        spouse2Field.setPromptText("Spouse 2 full name");

        TextField phone1Field = new TextField();
        phone1Field.setPromptText("10 digits, e.g. 0412345678");

        TextField phone2Field = new TextField();
        phone2Field.setPromptText("10 digits, e.g. 0498765432");

        TextField email1Field = new TextField();
        email1Field.setPromptText("e.g. john@example.com");

        TextField email2Field = new TextField();
        email2Field.setPromptText("e.g. jane@example.com");

        TextField addressField = new TextField();
        addressField.setPromptText("Full home address");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Min 10 chars, letters + numbers");

        Label passwordHintLabel = new Label("Password: min 10 characters, must include letters and numbers");
        passwordHintLabel.setStyle("-fx-text-fill: grey; -fx-font-size: 11;");

        // --- Children section ---
        Spinner<Integer> childCountSpinner = new Spinner<>(0, 4, 0);
        childCountSpinner.setEditable(false);

        VBox childrenBox = new VBox(8);
        childrenBox.setStyle("-fx-border-color: lightgrey; -fx-border-radius: 4; -fx-padding: 8;");

        // Dynamically show child fields when spinner value changes
        childCountSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            childrenBox.getChildren().clear();
            for (int i = 1; i <= newVal; i++) {
                childrenBox.getChildren().add(buildChildRow(i));
            }
        });

        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setWrapText(true);

        Button registerButton = new Button("Register Young Family");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        // --- Register action ---
        registerButton.setOnAction(e -> {
            String spouse1 = spouse1Field.getText().trim();
            String spouse2 = spouse2Field.getText().trim();
            String phone1  = phone1Field.getText().trim();
            String phone2  = phone2Field.getText().trim();
            String email1  = email1Field.getText().trim();
            String email2  = email2Field.getText().trim();
            String address = addressField.getText().trim();
            String password = passwordField.getText();

            // Validate all fields
            if (spouse1.isEmpty() || spouse2.isEmpty() || phone1.isEmpty() || phone2.isEmpty()
                    || email1.isEmpty() || email2.isEmpty() || address.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill in all fields.");
                return;
            }

            if (!isValidPhone(phone1) || !isValidPhone(phone2)) {
                statusLabel.setText("Phone numbers must be exactly 10 digits.");
                return;
            }

            if (!isValidEmail(email1) || !isValidEmail(email2)) {
                statusLabel.setText("Please enter valid email addresses.");
                return;
            }

            if (!isValidPassword(password)) {
                statusLabel.setText("Password must be at least 10 characters and contain both letters and numbers.");
                return;
            }

            // Build YoungFamily object
            YoungFamily youngFamily = new YoungFamily(
                    null, spouse1, spouse2, phone1, phone2,
                    email1, email2, address
            );
            youngFamily.setPassword(password);

            // Add children from the dynamic child rows
            for (int i = 0; i < childrenBox.getChildren().size(); i++) {
                if (childrenBox.getChildren().get(i) instanceof HBox childRow) {
                    ComboBox<String> genderBox = (ComboBox<String>) childRow.getChildren().get(1);
                    TextField ageField = (TextField) childRow.getChildren().get(3);

                    String gender = genderBox.getValue();
                    String ageText = ageField.getText().trim();

                    if (gender == null || ageText.isEmpty()) {
                        statusLabel.setText("Please fill in all child details.");
                        return;
                    }

                    try {
                        int age = Integer.parseInt(ageText);
                        if (age < 0) {
                            statusLabel.setText("Child age cannot be negative.");
                            return;
                        }
                        youngFamily.addChild(new Child(gender, age));
                    } catch (NumberFormatException ex) {
                        statusLabel.setText("Child age must be a number.");
                        return;
                    }
                }
            }

            doRegister(RequestType.REGISTER_YOUNG, youngFamily, statusLabel);
        });

        // --- Assemble form ---
        form.getChildren().addAll(
                makeRow("Spouse 1 Name:", spouse1Field),
                makeRow("Spouse 2 Name:", spouse2Field),
                makeRow("Phone 1:", phone1Field),
                makeRow("Phone 2:", phone2Field),
                makeRow("Email 1:", email1Field),
                makeRow("Email 2:", email2Field),
                makeRow("Address:", addressField),
                makeRow("Password:", passwordField),
                passwordHintLabel,
                makeRow("Number of Children (0-4):", childCountSpinner),
                childrenBox,
                statusLabel,
                registerButton
        );

        return form;
    }

    /**
     * Builds a row of child input fields (gender + age) for the given child number.
     *
     * @param childNumber the child number (1-based) for labelling
     * @return an HBox containing the child input fields
     */
    private HBox buildChildRow(int childNumber) {
        Label childLabel = new Label("Child " + childNumber + ":");
        childLabel.setMinWidth(60);

        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female");
        genderBox.setPromptText("Gender");
        genderBox.setPrefWidth(100);

        Label ageLabel = new Label("Age:");

        TextField ageField = new TextField();
        ageField.setPromptText("e.g. 5");
        ageField.setPrefWidth(60);

        HBox row = new HBox(8, childLabel, genderBox, ageLabel, ageField);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Sends a registration request to the server with the given member object.
     *
     * @param command     the request command (REGISTER_OLDER or REGISTER_YOUNG)
     * @param memberData  the member object to send
     * @param statusLabel label to show result messages
     */
    private void doRegister(String command, Object memberData, Label statusLabel) {
        Client client = new Client();
        try {
            client.connectToServer(HOST, PORT);

            // Step 1: Send the registration command
            client.sendCommand(command);

            // Step 2: Receive the server's RSA Public Key
            PublicKey publicKey = (PublicKey) client.receiveResponse();

            // Step 3: Extract and encrypt the password, then clear it from the member object
            Member member = (Member) memberData;
            String plainPassword = member.getPassword();
            String encryptedPassword = SecurityUtil.asyEncrypt(plainPassword, publicKey);
            member.setPassword("");   // do not send plain password over network

            // Step 4: Send encrypted password first, then the member object
            client.sendData(encryptedPassword);
            client.sendData(member);

            // Step 5: Receive confirmation from server
            Object response = client.receiveResponse();
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Registration successful! " + response + "\nPlease go back and log in.");

        } catch (Exception ex) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Registration error: " + ex.getMessage());
        } finally {
            client.closeConnection();
        }
    }

    /**
     * Creates a horizontal row with a label and a control (used for form layout).
     *
     * @param labelText the label text
     * @param control   the JavaFX control (TextField, PasswordField, etc.)
     * @return an HBox containing the label and control
     */
    private HBox makeRow(String labelText, javafx.scene.Node control) {
        Label label = new Label(labelText);
        label.setMinWidth(200);
        HBox row = new HBox(10, label, control);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(control, Priority.ALWAYS);
        return row;
    }

    /**
     * Validates that a phone number contains exactly 10 digits.
     *
     * @param phone the phone number string to check
     * @return true if valid, false otherwise
     */
    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }

    /**
     * Validates that an email address is in a basic valid format.
     *
     * @param email the email string to check
     * @return true if valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');
        return atIndex > 0
                && dotIndex > atIndex + 1
                && dotIndex < email.length() - 1
                && !email.contains(" ");
    }

    /**
     * Validates that a password meets the requirements:
     * at least 10 characters, contains both letters and numbers.
     *
     * @param password the password string to check
     * @return true if valid, false otherwise
     */
    private boolean isValidPassword(String password) {
        if (password.length() < 10) return false;
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit  = password.matches(".*[0-9].*");
        return hasLetter && hasDigit;
    }

    /**
     * Returns the JavaFX scene for this screen.
     *
     * @return the registration scene
     */
    public Scene getScene() {
        return scene;
    }
}
