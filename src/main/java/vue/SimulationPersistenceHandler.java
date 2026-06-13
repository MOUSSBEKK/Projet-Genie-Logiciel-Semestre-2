package vue;

import app.MainApp;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import modele.Grid;
import modele.SimulationSaver;

import java.util.List;

/**
 * Service class responsible for handling data persistence operations within the UI,
 * including displaying dialog prompts for saving and loading simulation files.
 * <p>
 * This handler promotes the Single Responsibility Principle (SRP) by decoupling
 * file tracking, dialog workflow, and user interaction mechanics from visual
 * view containers.
 * </p>
 * * @author YourName
 * @version 1.1
 */
public class SimulationPersistenceHandler {

    /**
     * Retrieves the list of available save files and presents a selection dialog
     * to the user. If a valid file is chosen, it loads the model and commands
     * the application router to switch scenes.
     *
     * @param app the main application instance acting as the scene router
     */
    public static void handleLoad(MainApp app) {
        // Fetch the list of existing save files from the default directory
        List<String> sauvegardes = SimulationSaver.getSavedFilesList();

        // If no saves exist, notify the user with an informational alert and exit
        if (sauvegardes.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Loading");
            alert.setHeaderText(null);
            alert.setContentText("No save found in directory '" + SimulationSaver.SAVE_DIR + "'.");
            alert.showAndWait();
            return;
        }

        // Initialize a dropdown choice dialog seeded with the available saves list
        ChoiceDialog<String> dialog = new ChoiceDialog<>(sauvegardes.get(0), sauvegardes);
        dialog.setTitle("Load a simulation");
        dialog.setHeaderText("Select your save file:");
        dialog.setContentText("File:");

        // Process the selected filename upon user confirmation
        dialog.showAndWait().ifPresent(fileName -> {
            Grid loadedGrid = SimulationSaver.loadSimulation(fileName);
            if (loadedGrid != null) {
                // Route the application scene to the newly loaded simulation workspace
                app.launchSimulation(loadedGrid, loadedGrid.getLength(), loadedGrid.getLanes());
            } else {
                System.err.println("Error: Unable to load the file.");
            }
        });
    }

    /**
     * Prompts the user for a text input string to name their file, checks for validation,
     * and delegates serialization processing to the underlying serialization model layer.
     *
     * @param grid the active grid model instance to be saved
     */
    public static void handleSave(Grid grid) {
        // Create a textual input modal seeded with a generic default name
        TextInputDialog dialog = new TextInputDialog("my_simulation");
        dialog.setTitle("Save simulation");
        dialog.setHeaderText("Enter your save name:");
        dialog.setContentText("File name:");

        // Capture input string, clean trailing spacing, and serialize data if valid
        dialog.showAndWait().ifPresent(nom -> {
            String nomNettoye = nom.trim();
            if (!nomNettoye.isEmpty() && SimulationSaver.saveSimulation(grid, nomNettoye)) {
                System.out.println("Simulation saved as: " + nomNettoye);
            }
        });
    }
}