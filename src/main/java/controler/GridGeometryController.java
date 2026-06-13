package controler;

import app.MainApp;
import modele.CellType;
import modele.Grid;
import vue.SimulationConfigDialog;

/**
 * Service class responsible for managing the lifecycle actions of the simulation grid.
 */
public class GridGeometryController {

    private final MainApp app;

    public GridGeometryController(MainApp app) {
        this.app = app;
    }

    /**
     * DRY Refactoring: Centralizes the creation prompt.
     * Opens the configuration dialog and safely triggers the creation workflow.
     */
    public void requestAndCreateNewGrid() {
        SimulationConfigDialog.show().ifPresent(dimensions -> {
            int length = dimensions[0];
            int lanes = dimensions[1];

            // Appelle la méthode métier déjà existante dans ce contrôleur
            this.createNewGrid(length, lanes);
        });
    }

    /**
     * DRY Refactoring: Centralizes the resize prompt.
     * Opens the configuration dialog and safely triggers the resize workflow.
     */
    public void requestAndResizeGrid(TrafficSimulationController activeController, Grid activeGrid) {
        SimulationConfigDialog.show().ifPresent(dimensions -> {
            int newLength = dimensions[0];
            int newLanes = dimensions[1];

            // Appelle la méthode métier déjà existante dans ce contrôleur
            this.resizeExistingGrid(activeController, activeGrid, newLength, newLanes);
        });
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