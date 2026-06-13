package app;

import controler.GridGeometryController;
import controler.PersistenceController; // Added import
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import modele.Grid;
import vue.MainMenuView;
import vue.PersistenceDialogService; // Added import
import vue.SimulationWorkspace;

/**
 * The main entry point of the Traffic Simulator application.
 * This class extends the JavaFX {@link Application} and serves as the primary
 * scene router, managing the orchestration and transitions between the main menu
 * and the simulation workspaces.
 * <p>
 * It respects the Single Responsibility Principle (SRP) by delegating view
 * construction and business logic to specialized handlers and workspace components.
 * </p>
 * @author YourName
 * @version 2.2
 */
public class MainApp extends Application {

    /** The primary stage window provided by the JavaFX runtime environment. */
    private Stage primaryStage;
    /** The controller used to create and resize grid. */
    private GridGeometryController gridGeometryController;
    /** The centralized controller managing data persistence operations. */
    private PersistenceController persistenceController;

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

        // Instantiating the core business structural controllers (SOLID Architecture)
        this.gridGeometryController = new GridGeometryController(this);

        // FIX: Creating centralized persistence service layers at initialization
        PersistenceDialogService dialogService = new PersistenceDialogService();
        this.persistenceController = new PersistenceController(this, dialogService);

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
        Scene menuScene = MainMenuView.createScene(this, this.gridGeometryController, this.persistenceController);

        // Binding the freshly generated scene context to the primary window stage
        primaryStage.setScene(menuScene);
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
        Scene simScene = SimulationWorkspace.createScene(this, this.gridGeometryController, grid, length, lanes);

        primaryStage.setScene(simScene);
        primaryStage.setTitle("Traffic Simulator - Active Workspace");
        primaryStage.setFullScreen(true); // Ensuring full screen propagates to workspace changes
        primaryStage.show();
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