package controler;

import app.MainApp;
import modele.Grid;
import io.SimulationSaver; // Extracted to a clean infrastructure package
import vue.PersistenceDialogService;
import java.util.List;

/**
 * Controller orchestrator managing the workflow lifecycle of data persistence.
 * <p>
 * Connects the pure UI dialog flows with the infrastructure storage engine,
 * enforcing structural MVC boundaries.
 * </p>
 */
public class PersistenceController {

    private final MainApp app;
    private final PersistenceDialogService dialogService;

    public PersistenceController(MainApp app, PersistenceDialogService dialogService) {
        this.app = app;
        this.dialogService = dialogService;
    }

    /**
     * Fetches files, requests user choice from UI, loads the matching grid, and routes scenes.
     */
    public void handleLoadSimulation() {
        List<String> availableSaves = SimulationSaver.getSavedFilesList();

        if (availableSaves.isEmpty()) {
            dialogService.showNoSavesAlert(SimulationSaver.SAVE_DIR);
            return;
        }

        dialogService.showLoadDialog(availableSaves).ifPresent(fileName -> {
            Grid loadedGrid = SimulationSaver.loadSimulation(fileName);
            if (loadedGrid != null) {
                // Route application layout scene to the newly active loaded workspace
                app.launchSimulation(loadedGrid, loadedGrid.getLength(), loadedGrid.getLanes());
            } else {
                System.err.println("Infrastructure Error: Unable to read file structural contents.");
            }
        });
    }

    /**
     * Intercepts current simulation grid, requests a clear save filename, and pushes data to storage.
     *
     * @param grid the active layout model state to persist
     */
    public void handleSaveSimulation(Grid grid) {
        dialogService.showSaveDialog().ifPresent(fileName -> {
            if (SimulationSaver.saveSimulation(grid, fileName)) {
                System.out.println("Storage log: Simulation successfully written as " + fileName);
            }
        });
    }
}