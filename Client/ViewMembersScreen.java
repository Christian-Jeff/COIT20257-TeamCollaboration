/*
 * IGFSS Assignment 2
 * View Members Screen
 */
package igfss_client;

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
import shared.RequestType;

import java.util.ArrayList;

/**
 * ViewMembersScreen displays a list of all registered member FIDNs
 * and allows the user to view full details of any member by clicking
 * their FIDN in the list.
 *
 * Layout:
 * - Left panel: scrollable list of all FIDNs (fetched via GET_FIDN_LIST)
 * - Right panel: full member details displayed when a FIDN is selected
 */
public class ViewMembersScreen {

    // Server connection details
    private static final String HOST = "localhost";
    private static final int PORT = 6000;

    // The JavaFX scene for this screen
    private Scene scene;

    /**
     * Constructor. Builds the view members scene and loads the FIDN list.
     *
     * @param stage the primary stage
     * @param fidn  the FIDN of the currently logged-in member
     */
    public ViewMembersScreen(Stage stage, String fidn) {
        buildScene(fidn);
    }

    /**
     * Builds the split-panel layout: FIDN list on the left, details on the right.
     *
     * @param fidn the FIDN of the currently logged-in member
     */
    private void buildScene(String fidn) {
        // --- Title ---
        Label titleLabel = new Label("Member Directory");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // ===================== LEFT PANEL: FIDN List =====================

        Label fidnListLabel = new Label("All Registered FIDNs");
        fidnListLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));

        ListView<String> fidnListView = new ListView<>();
        fidnListView.setPrefWidth(200);
        fidnListView.setPrefHeight(380);
        fidnListView.setPlaceholder(new Label("No members found."));

        Label fidnStatusLabel = new Label("Loading...");
        fidnStatusLabel.setStyle("-fx-text-fill: grey; -fx-font-size: 11;");

        Button refreshButton = new Button("Refresh List");
        refreshButton.setMaxWidth(Double.MAX_VALUE);

        VBox leftPanel = new VBox(8, fidnListLabel, fidnListView, fidnStatusLabel, refreshButton);
        leftPanel.setPadding(new Insets(10));

        // ===================== RIGHT PANEL: Member Details =====================

        Label detailsLabel = new Label("Member Details");
        detailsLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));

        TextArea detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefHeight(380);
        detailsArea.setPromptText("Select a FIDN from the list to view member details.");

        Label detailStatusLabel = new Label("");
        detailStatusLabel.setStyle("-fx-text-fill: red;");

        VBox rightPanel = new VBox(8, detailsLabel, detailsArea, detailStatusLabel);
        rightPanel.setPadding(new Insets(10));
        VBox.setVgrow(detailsArea, Priority.ALWAYS);

        // ===================== FIDN click > load details =====================

        fidnListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selectedFidn) -> {
            if (selectedFidn != null) {
                detailsArea.setText("Loading details for " + selectedFidn + "...");
                fetchMemberDetails(selectedFidn, detailsArea, detailStatusLabel);
            }
        });

        // ===================== Load FIDN list =====================

        Runnable loadFidnList = () -> {
            fidnStatusLabel.setText("Loading...");
            ObservableList<String> fidns = fetchFidnList(fidnStatusLabel);
            fidnListView.setItems(fidns);
            if (fidns.isEmpty()) {
                fidnStatusLabel.setText("No members registered.");
            } else {
                fidnStatusLabel.setText(fidns.size() + " member(s) found.");
            }
        };

        refreshButton.setOnAction(e -> loadFidnList.run());
        loadFidnList.run(); // Auto-load on screen open

        // ===================== BOTTOM: Back button =====================

        Button backButton = new Button("Back to Menu");
        backButton.setOnAction(e -> IGFSSApp.showMainMenu(fidn));

        // ===================== Full Layout =====================

        HBox contentArea = new HBox(12, leftPanel, new Separator(javafx.geometry.Orientation.VERTICAL), rightPanel);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        HBox bottomRow = new HBox(backButton);
        bottomRow.setAlignment(Pos.CENTER_LEFT);
        bottomRow.setPadding(new Insets(8, 10, 0, 10));

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(titleLabel, new Separator(), contentArea, bottomRow);

        scene = new Scene(layout, 700, 520);
    }

    /**
     * Fetches the list of all registered FIDNs from the server.
     *   1. Client sends command: GET_FIDN_LIST
     *   2. Server responds with an ArrayList<String> of FIDNs
     *
     * @param statusLabel label to show error/count messages
     * @return an ObservableList of FIDN strings
     */
    private ObservableList<String> fetchFidnList(Label statusLabel) {
        Client client = new Client();
        try {
            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.GET_FIDN_LIST);

            Object response = client.receiveResponse();
            if (response instanceof ArrayList<?> list) {
                ObservableList<String> fidns = FXCollections.observableArrayList();
                for (Object obj : list) {
                    if (obj instanceof String s) {
                        fidns.add(s);
                    }
                }
                return fidns;
            } else {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Unexpected server response.");
            }
        } catch (Exception ex) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error: " + ex.getMessage());
        } finally {
            client.closeConnection();
        }
        return FXCollections.observableArrayList();
    }

    /**
     * Fetches full details of a specific member from the server by FIDN.
     *
     * Protocol (requires CJ's server implementation):
     *   1. Client sends command: GET_MEMBER_DETAILS
     *   2. Client sends the FIDN string
     *   3. Server responds with the Member object (OlderCouple or YoungFamily), or null
     *
     * @param selectedFidn   the FIDN to look up
     * @param detailsArea    TextArea to display the result
     * @param statusLabel    label to show error messages
     * 
     */
    private void fetchMemberDetails(String selectedFidn, TextArea detailsArea, Label statusLabel) {
        Client client = new Client();
        try {
            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.GET_MEMBER_DETAILS);
            client.sendData(selectedFidn);

            Object response = client.receiveResponse();
            if (response == null) {
                detailsArea.setText("Member not found for FIDN: " + selectedFidn);
            } else {
                detailsArea.setText(response.toString());
                statusLabel.setText("");
            }
        } catch (Exception ex) {
            statusLabel.setText("Error loading details: " + ex.getMessage());
            detailsArea.setText("");
        } finally {
            client.closeConnection();
        }
    }

    /**
     * Returns the JavaFX scene for this screen.
     *
     * @return the view members scene
     */
    public Scene getScene() {
        return scene;
    }
}
