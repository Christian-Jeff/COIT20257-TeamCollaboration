/*
 * IGFSS Assignment 2
 * View Events Screen
 */
package igfss_client;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

import java.util.ArrayList;

/**
 * ViewEventsScreen displays a table of all events stored in the IGFSS system.
 * Events are fetched from the server using the GET_EVENTS command.
 *
 * The table shows: Event ID, Type, Date, Time, Duration, Venue, Cost, Creator FIDN.
 * Clicking a row shows the full event details below the table.
 */
public class ViewEventsScreen {

    // Server connection details
    private static final String HOST = "localhost";
    private static final int PORT = 6000;

    // The JavaFX scene for this screen
    private Scene scene;

    /**
     * Constructor. Builds the view events scene and immediately loads event data.
     *
     * @param stage the primary stage
     * @param fidn  the FIDN of the currently logged-in member
     */
    public ViewEventsScreen(Stage stage, String fidn) {
        buildScene(fidn);
    }

    /**
     * Builds all UI components for the events table and assembles the scene.
     *
     * @param fidn the FIDN of the currently logged-in member
     */
    private void buildScene(String fidn) {
        // --- Title ---
        Label titleLabel = new Label("All Events");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // --- Status/info label ---
        Label statusLabel = new Label("Loading events...");
        statusLabel.setStyle("-fx-text-fill: grey;");

        // --- Table ---
        TableView<Event> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No events found."));

        // Define columns
        TableColumn<Event, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getEventId()).asObject());
        idCol.setPrefWidth(40);

        TableColumn<Event, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));

        TableColumn<Event, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));

        TableColumn<Event, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime()));

        TableColumn<Event, String> venueCol = new TableColumn<>("Venue");
        venueCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVenue()));

        TableColumn<Event, Double> costCol = new TableColumn<>("Cost ($)");
        costCol.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getCost()).asObject());

        TableColumn<Event, String> creatorCol = new TableColumn<>("Creator FIDN");
        creatorCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCreatorFidn()));

        table.getColumns().addAll(idCol, typeCol, dateCol, timeCol, venueCol, costCol, creatorCol);

        // --- Detail panel (shown when a row is clicked) ---
        TextArea detailArea = new TextArea();
        detailArea.setEditable(false);
        detailArea.setPromptText("Click an event to see full details.");
        detailArea.setPrefHeight(120);
        detailArea.setWrapText(true);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                detailArea.setText(newSel.toString());
            }
        });

        // --- Buttons ---
        Button refreshButton = new Button("Refresh");
        Button backButton    = new Button("Back to Menu");
        backButton.setOnAction(e -> IGFSSApp.showMainMenu(fidn));

        // Load events from server
        Runnable loadEvents = () -> {
            statusLabel.setText("Loading...");
            ObservableList<Event> events = fetchEvents(statusLabel);
            table.setItems(events);
            if (events.isEmpty()) {
                statusLabel.setText("No events found in the system.");
            } else {
                statusLabel.setText("Showing " + events.size() + " event(s).");
            }
        };

        refreshButton.setOnAction(e -> loadEvents.run());

        // Auto-load on screen open
        loadEvents.run();

        // --- Layout ---
        HBox buttonRow = new HBox(10, refreshButton, backButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(24));
        layout.getChildren().addAll(
                titleLabel,
                statusLabel,
                table,
                new Label("Event Details:"),
                detailArea,
                buttonRow
        );

        scene = new Scene(layout, 760, 560);
    }

    /**
     * Fetches all events from the server using the GET_EVENTS command.
     *   1. Client sends command: GET_EVENTS
     *   2. Server responds with an ArrayList<Event>
     *
     * @param statusLabel label to show error messages if connection fails
     * @return an ObservableList of Event objects (empty if none or on error)
     */
    private ObservableList<Event> fetchEvents(Label statusLabel) {
        Client client = new Client();
        try {
            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.GET_EVENTS);

            Object response = client.receiveResponse();
            if (response instanceof ArrayList<?> list) {
                ObservableList<Event> events = FXCollections.observableArrayList();
                for (Object obj : list) {
                    if (obj instanceof Event ev) {
                        events.add(ev);
                    }
                }
                return events;
            } else {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Unexpected response from server.");
            }
        } catch (Exception ex) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error loading events: " + ex.getMessage());
        } finally {
            client.closeConnection();
        }
        return FXCollections.observableArrayList();
    }

    /**
     * Returns the JavaFX scene for this screen.
     *
     * @return the view events scene
     */
    public Scene getScene() {
        return scene;
    }
}
