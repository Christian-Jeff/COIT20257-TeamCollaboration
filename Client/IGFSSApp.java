/*
 * IGFSS Assignment 2
 * Main JavaFX Application
 */
package igfss_client;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * IGFSSApp is the main entry point for the IGFSS JavaFX application.
 * It manages the primary stage and provides static methods for switching
 * between all screens in the application.
 *
 * Screen flow:
 *   Login Screen  --->  Main Menu Screen  --->  View Members Screen
 *        |                    |            --->  View Events Screen
 *        v                    |            --->  Create Event Screen
 *   Register Screen           v
 *        |              (Logout returns to Login)
 *        v
 *   (Back to Login)
 */
public class IGFSSApp extends Application {

    // The main window shared across all screens
    private static Stage primaryStage;

    /**
     * JavaFX start method. Sets up the primary stage and shows the login screen.
     *
     * @param stage the primary stage provided by JavaFX
     */
    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Intergenerational Family Support System");
        stage.setResizable(false);

        // Start at the login screen
        showLoginScreen();
        stage.show();
    }

    /**
     * Switches the current scene to the Login screen.
     */
    public static void showLoginScreen() {
        LoginScreen screen = new LoginScreen(primaryStage);
        primaryStage.setScene(screen.getScene());
    }

    /**
     * Switches the current scene to the Register screen.
     */
    public static void showRegisterScreen() {
        RegisterScreen screen = new RegisterScreen(primaryStage);
        primaryStage.setScene(screen.getScene());
    }

    /**
     * Switches the current scene to the Main Menu screen.
     *
     * @param fidn the FIDN of the logged-in member
     */
    public static void showMainMenu(String fidn) {
        MainMenuScreen screen = new MainMenuScreen(primaryStage, fidn);
        primaryStage.setScene(screen.getScene());
    }

    /**
     * Switches the current scene to the Create Event screen.
     *
     * @param fidn the FIDN of the logged-in member (used as creatorFidn)
     */
    public static void showCreateEventScreen(String fidn) {
        CreateEventScreen screen = new CreateEventScreen(primaryStage, fidn);
        primaryStage.setScene(screen.getScene());
    }

    /**
     * Switches the current scene to the View Events screen.
     *
     * @param fidn the FIDN of the logged-in member
     */
    public static void showViewEventsScreen(String fidn) {
        ViewEventsScreen screen = new ViewEventsScreen(primaryStage, fidn);
        primaryStage.setScene(screen.getScene());
    }

    /**
     * Switches the current scene to the View Members screen.
     *
     * @param fidn the FIDN of the logged-in member
     */
    public static void showViewMembersScreen(String fidn) {
        ViewMembersScreen screen = new ViewMembersScreen(primaryStage, fidn);
        primaryStage.setScene(screen.getScene());
    }

    /**
     * Main method — launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
