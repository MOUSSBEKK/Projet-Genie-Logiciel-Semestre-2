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
        Grid grid = new Grid(length, lanes); // La grille va se brider toute seule si besoin
        grid.fillWithCellType(CellType.ROAD);

        // CORRECTION : On récupère les dimensions sécurisées depuis la grille !
        int safeLength = grid.getLength();
        int safeLanes = grid.getLanes();

        app.launchSimulation(grid, safeLength, safeLanes);
    }

    /**
     * Resizes an existing grid, safely shuts down the current loop, and reloads the environment.
     */
    public void resizeExistingGrid(TrafficSimulationController activeController, Grid grid, int newLength, int newLanes) {
        activeController.stop();
        grid.resize(newLength, newLanes); // La grille se bride toute seule

        // CORRECTION : On récupère les dimensions sécurisées depuis la grille !
        int safeLength = grid.getLength();
        int safeLanes = grid.getLanes();

        app.launchSimulation(grid, safeLength, safeLanes);
    }
}