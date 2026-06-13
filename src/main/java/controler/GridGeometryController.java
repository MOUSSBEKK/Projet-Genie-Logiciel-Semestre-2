package controler;

import app.MainApp;
import modele.CellType;
import modele.Grid;

/**
 * Service class responsible for managing the lifecycle actions of the simulation grid.
 */
public class GridGeometryController {

    private final MainApp app;

    public GridGeometryController(MainApp app) {
        this.app = app;
    }

    /**
     * Creates a brand new grid, initializes it with default grass, and boots the workspace.
     */
    public void createNewGrid(int length, int lanes) {
        Grid grid = new Grid(length, lanes);
        grid.fillWithCellType(CellType.GRASS); // Logic moved to Model (DRY/SRP)

        app.launchSimulation(grid, length, lanes);
    }

    /**
     * Resizes an existing grid, safely shuts down the current loop, and reloads the environment.
     */
    public void resizeExistingGrid(TrafficSimulationController activeController, Grid grid, int newLength, int newLanes) {
        activeController.stop(); // Prevents leaks before structural mutation
        grid.resize(newLength, newLanes);

        app.launchSimulation(grid, newLength, newLanes);
    }
}