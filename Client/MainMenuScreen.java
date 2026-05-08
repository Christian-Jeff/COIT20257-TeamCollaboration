/*
 * IGFSS Assignment 2
 * Main Menu Screen (shown after successful login)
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

/**
 * MainMenuScreen is the central navigation screen displayed after a
 * successful login. It shows the logged-in member's FIDN and provides
 * buttons to access all main features of the IGFSS system.
 *
 * Available features:
 * - View FIDN List (browse all registered members)
 * - View Member Details (search by FIDN)
 * - Create Event (add a new community event)
 * - View All Events (browse all events)
 * - Logout (returns to login screen)
 *
 * @author [Your Name]
 */
public class MainMenuScreen {

    // The JavaFX scene for this screen
    private Scene scene;

    /**
     * Constructor. Builds the main menu scene for the logged-in member.
     *
     * @param stage the primary stage
     * @param fidn  the FIDN of the currently logged-in member
     */
    public MainMenuScreen(Stage stage, String fidn) {
        buildScene(fidn);
    }

    /**
     * Builds all UI components for the main menu and assembles the scene.
     *
     * @param fidn the FIDN of the currently logged-in member
     */
    private void buildScene(String fidn) {
        // --- Title ---
        Label titleLabel = new Label("Intergenerational Family Support System");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // --- Welcome message ---
        Label welcomeLabel = new Label("Welcome!  FIDN: " + fidn);
        welcomeLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        welcomeLabel.setStyle("-fx-text-fill: #2e7d32;");

        Label subtitleLabel = new Label("What would you like to do?");
        subtitleLabel.setFont(Font.font("Arial", 12));

        // --- Navigation buttons ---
        Button viewFidnListButton  = makeMenuButton("View FIDN List",     "Browse all registered member FIDNs");
        Button viewMembersButton   = makeMenuButton("View Member Details", "Search and view a member's full details");
        Button createEventButton   = makeMenuButton("Create Event",        "Add a new community or family event");
        Button viewEventsButton    = makeMenuButton("View All Events",     "Browse all events in the system");
        Button logoutButton        = makeMenuButton("Logout",              "Return to the login screen");

        logoutButton.setStyle("-fx-background-color: #e53935; -fx-text-fill: white;");

        // --- Button actions ---
        viewFidnListButton.setOnAction(e -> IGFSSApp.showViewMembersScreen(fidn));
        viewMembersButton.setOnAction(e  -> IGFSSApp.showViewMembersScreen(fidn));
        createEventButton.setOnAction(e  -> IGFSSApp.showCreateEventScreen(fidn));
        viewEventsButton.setOnAction(e   -> IGFSSApp.showViewEventsScreen(fidn));
        logoutButton.setOnAction(e       -> IGFSSApp.showLoginScreen());

        // --- Layout ---
        VBox buttonBox = new VBox(12,
                viewFidnListButton,
                viewMembersButton,
                createEventButton,
                viewEventsButton,
                new Separator(),
                logoutButton
        );
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setMaxWidth(360);

        VBox layout = new VBox(16);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.getChildren().addAll(
                titleLabel,
                welcomeLabel,
                new Separator(),
                subtitleLabel,
                buttonBox
        );

        scene = new Scene(layout, 520, 480);
    }

    /**
     * Creates a styled menu button with a tooltip description.
     *
     * @param text    the button label
     * @param tooltip a short description shown on hover
     * @return a styled Button
     */
    private Button makeMenuButton(String text, String tooltip) {
        Button button = new Button(text);
        button.setMinWidth(280);
        button.setMinHeight(40);
        button.setFont(Font.font("Arial", 13));
        button.setTooltip(new Tooltip(tooltip));
        return button;
    }

    /**
     * Returns the JavaFX scene for this screen.
     *
     * @return the main menu scene
     */
    public Scene getScene() {
        return scene;
    }
}
