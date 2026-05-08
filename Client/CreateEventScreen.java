package igfss_client;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import shared.Event;
import shared.RequestType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * CreateEventScreen provides a form for logged-in members to create
 * a new community or family event in the IGFSS system.
 *
 * Fields:
 * - Type (selected from a dropdown)
 * - Date (date picker)
 * - Time (text field, format HH:MM)
 * - Duration (text field, e.g. "2 hours")
 * - Venue (text field)
 * - Cost (text field, numeric)
 *
 * The creator's FIDN is automatically attached to the event.
 * After submission, the event is sent to the server via CREATE_EVENT.
 *
 */
public class CreateEventScreen {

    // Server connection details
    private static final String HOST = "localhost";
    private static final int PORT = 6000;

    // The JavaFX scene for this screen
    private Scene scene;

    /**
     * Constructor. Builds the create event scene.
     *
     * @param stage the primary stage
     * @param fidn  the FIDN of the currently logged-in member (event creator)
     */
    public CreateEventScreen(Stage stage, String fidn) {
        buildScene(fidn);
    }

    /**
     * Builds all UI components for the create event form and assembles the scene.
     *
     * @param fidn the FIDN of the logged-in member
     */
    private void buildScene(String fidn) {
        // --- Title ---
        Label titleLabel = new Label("Create New Event");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Label creatorLabel = new Label("Creating as FIDN: " + fidn);
        creatorLabel.setStyle("-fx-text-fill: grey;");

        // --- Event type dropdown ---
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(
                "Social Event",
                "Community Meeting",
                "Family Gathering",
                "Support Group",
                "Workshop",
                "Other"
        );
        typeBox.setPromptText("Select event type");
        typeBox.setPrefWidth(250);

        // --- Date picker ---
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Select date");
        datePicker.setValue(LocalDate.now());
        datePicker.setPrefWidth(250);

        // --- Time field ---
        TextField timeField = new TextField();
        timeField.setPromptText("e.g. 14:00");
        timeField.setPrefWidth(250);

        // --- Duration field ---
        TextField durationField = new TextField();
        durationField.setPromptText("e.g. 2 hours");
        durationField.setPrefWidth(250);

        // --- Venue field ---
        TextField venueField = new TextField();
        venueField.setPromptText("e.g. Community Hall, 123 Main St");
        venueField.setPrefWidth(250);

        // --- Cost field ---
        TextField costField = new TextField();
        costField.setPromptText("e.g. 5.00  (enter 0 if free)");
        costField.setPrefWidth(250);

        // --- Status label ---
        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: red;");
        statusLabel.setWrapText(true);

        // --- Buttons ---
        Button submitButton = new Button("Create Event");
        submitButton.setMinWidth(140);
        submitButton.setDefaultButton(true);

        Button backButton = new Button("Back to Menu");
        backButton.setMinWidth(140);
        backButton.setOnAction(e -> IGFSSApp.showMainMenu(fidn));

        // --- Submit action ---
        submitButton.setOnAction(e -> {
            // Collect values
            String type     = typeBox.getValue();
            LocalDate date  = datePicker.getValue();
            String time     = timeField.getText().trim();
            String duration = durationField.getText().trim();
            String venue    = venueField.getText().trim();
            String costText = costField.getText().trim();

            // Validate all fields filled
            if (type == null || date == null || time.isEmpty()
                    || duration.isEmpty() || venue.isEmpty() || costText.isEmpty()) {
                statusLabel.setText("Please fill in all fields.");
                return;
            }

            // Validate time format (HH:MM)
            if (!time.matches("^([01]?\\d|2[0-3]):[0-5]\\d$")) {
                statusLabel.setText("Invalid time format. Please use HH:MM (e.g. 14:00).");
                return;
            }

            // Validate cost is a non-negative number
            double cost;
            try {
                cost = Double.parseDouble(costText);
                if (cost < 0) {
                    statusLabel.setText("Cost cannot be negative.");
                    return;
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Cost must be a number (e.g. 5.00 or 0).");
                return;
            }

            // Format date as string
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // Build Event object (eventId is 0 — assigned by server/database)
            Event event = new Event(0, type, dateStr, time, duration, venue, cost, fidn);

            // Send to server
            doCreateEvent(event, statusLabel, fidn);
        });

        // --- Layout ---
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Event Type:"), 0, 0); grid.add(typeBox, 1, 0);
        grid.add(new Label("Date:"),       0, 1); grid.add(datePicker, 1, 1);
        grid.add(new Label("Time:"),       0, 2); grid.add(timeField, 1, 2);
        grid.add(new Label("Duration:"),   0, 3); grid.add(durationField, 1, 3);
        grid.add(new Label("Venue:"),      0, 4); grid.add(venueField, 1, 4);
        grid.add(new Label("Cost ($):"),   0, 5); grid.add(costField, 1, 5);

        HBox buttonRow = new HBox(12, submitButton, backButton);
        buttonRow.setAlignment(Pos.CENTER);

        VBox layout = new VBox(14);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(30));
        layout.getChildren().addAll(
                titleLabel, creatorLabel,
                new Separator(),
                grid,
                statusLabel,
                buttonRow
        );

        scene = new Scene(layout, 520, 480);
    }

    /**
     * @param event       the Event object to send
     * @param statusLabel label to show result messages
     * @param fidn        the current user's FIDN (used to navigate back on success)
     */
    private void doCreateEvent(Event event, Label statusLabel, String fidn) {
        Client client = new Client();
        try {
            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.CREATE_EVENT);
            client.sendData(event);

            Object response = client.receiveResponse();
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Event created successfully! " + response);

        } catch (Exception ex) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error creating event: " + ex.getMessage());
        } finally {
            client.closeConnection();
        }
    }

    /**
     * Returns the JavaFX scene for this screen.
     *
     * @return the create event scene
     */
    public Scene getScene() {
        return scene;
    }
}
