package vue;

import app.MainApp;
import controler.TrafficSimulationController;
import modele.CellType;
import modele.Grid;

/**
 * Service class responsible for handling geometry configuration changes of the grid,
 * such as initialization and dynamic resizing through user dialogs.
 * * This handler promotes the Single Responsibility Principle (SRP) by decoupling
 * coordinate and dimension manipulation logic from the primary UI views.
 */
public class GridGeometryHandler {

    /**
     * Displays a configuration dialog to prompt the user for grid dimensions,
     * initializes a new grid filled with grass cells, and launches the simulation workspace.
     *
     * @param app the main application instance acting as the scene router
     */
    public static void handleCreateNewPrompt(MainApp app) {
        // Open the configuration dialog and process dimensions if the user confirms
        SimulationConfigDialog.show().ifPresent(dimensions -> {
            int length = dimensions[0];
            int lanes = dimensions[1];

            // Initialize the new grid model
            Grid grid = new Grid(length, lanes);

            // Populate the newly created grid with background grass cells by default
            for (int l = 0; l < lanes; l++) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.GRASS);
                }
            }

            // Route the application view to the new simulation scene
            app.launchSimulation(grid, length, lanes);
        });
    }

    /**
     * Displays a configuration dialog to prompt the user for new grid dimensions,
     * resizes the existing grid model, terminates the running controller loop,
     * and reloads the entire simulation workspace with the updated proportions.
     *
     * @param app        the main application instance acting as the scene router
     * @param controller the active simulation controller that needs to be stopped
     * @param grid       the existing grid model instance to be resized
     */
    public static void handleResizePrompt(MainApp app, TrafficSimulationController controller, Grid grid) {
        // Open the configuration dialog and process new dimensions if the user confirms
        SimulationConfigDialog.show().ifPresent(dimensions -> {
            int newLength = dimensions[0];
            int newLanes = dimensions[1];

            // 1. Update the dimensions of the underlying business model
            grid.resize(newLength, newLanes);

            // 2. Halt the execution loop of the current controller to prevent background leaks
            controller.stop();

            // 3. Command the router to recreate the entire screen layout with the new size
            app.launchSimulation(grid, newLength, newLanes);
        });
    }
}