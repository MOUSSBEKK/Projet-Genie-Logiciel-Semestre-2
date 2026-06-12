package vue;

import controler.TrafficSimulationController;
import modele.CellType;
import modele.Grid;

public class GridGeometryHandler {

    public static void handleCreateNewPrompt(MainApp app) {
        SimulationConfigDialog.show().ifPresent(dimensions -> {
            int length = dimensions[0];
            int lanes = dimensions[1];

            Grid grid = new Grid(length, lanes);
            for (int l = 0; l < lanes; l++) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.GRASS);
                }
            }
            app.launchSimulation(grid, length, lanes);
        });
    }

    public static void handleResizePrompt(MainApp app, TrafficSimulationController controller, Grid grid) {
        SimulationConfigDialog.show().ifPresent(dimensions -> {
            int newLength = dimensions[0];
            int newLanes = dimensions[1];

            // 1. Mise à jour des dimensions du modèle
            grid.resize(newLength, newLanes);

            // 2. Arrêt de l'ancien contrôleur
            controller.stop();

            // 3. Demande au routeur de recréer l'écran complet avec les nouvelles dimensions
            app.launchSimulation(grid, newLength, newLanes);
        });
    }
}