package app;

import javafx.application.Application;
import javafx.stage.Stage;
import modele.Grid;
import vue.MainMenuView;
import vue.SimulationWorkspace;

/**
 * The main entry point of the Traffic Simulator application.
 * This class extends the JavaFX {@link Application} and serves as the primary
 * scene router, managing the orchestration and transitions between the main menu
 * and the simulation workspaces.
 * * It respects the Single Responsibility Principle (SRP) by delegating view
 * construction and business logic to specialized handlers and workspace components.
 * * @author YourName
 * @version 1.1
 */
public class MainApp extends Application {

    /** The primary stage window provided by the JavaFX runtime environment. */
    private Stage primaryStage;

    /**
     * Initializes the application window, sets the default configuration,
     * and displays the home screen.
     *
     * @param primaryStage the primary stage for this application, onto which
     * the application scenes can be set.
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Traffic Simulator");

        // Load and show the initial landing screen
        showMainMenu();

        // Enforce full-screen mode for immersive user experience
        this.primaryStage.setFullScreen(true);
        this.primaryStage.show();
    }

    /**
     * Displays the main landing menu scene.
     * Switches the primary stage content to the MainMenuView layout.
     */
    public void showMainMenu() {
        // Create the scene via the specialized menu view component
        primaryStage.setScene(MainMenuView.createScene(this));
        primaryStage.setFullScreen(true);
    }

    /**
     * Launches the primary simulation scene using a given grid model instance.
     * Switches the primary stage content to the active SimulationWorkspace.
     *
     * @param grid   the grid model containing cells and vehicle states
     * @param length the horizontal dimension (number of cells) of the road
     * @param lanes  the vertical dimension (number of lanes) of the road
     */
    public void launchSimulation(Grid grid, int length, int lanes) {
        // Construct and display the workspace layout passing this instance as a router
        primaryStage.setScene(SimulationWorkspace.createScene(this, grid, length, lanes));
        primaryStage.setFullScreen(true);
    }

    /**
     * The standard Java application main method.
     * Launches the JavaFX runtime framework initialization sequence.
     *
     * @param args command line arguments passed to the application
     */
    public static void main(String[] args) {
        launch(args);
    }
}