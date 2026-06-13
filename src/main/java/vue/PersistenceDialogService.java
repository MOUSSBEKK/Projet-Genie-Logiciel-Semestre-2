package vue;

import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import java.util.List;
import java.util.Optional;

/**
 * Visual service responsible exclusively for displaying dialog prompts related to saving
 * and loading simulation data.
 * <p>
 * This class isolates pure JavaFX UI operations from infrastructure file-system logic,
 * complying with the Single Responsibility Principle (SRP).
 * </p>
 * * @author YourName
 * @version 2.0
 */
public class PersistenceDialogService {

    /**
     * Shows an informational alert indicating that no save files are available.
     *
     * @param saveDirectory the configured directory path displayed to the user
     */
    public void showNoSavesAlert(String saveDirectory) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Loading Halted");
        alert.setHeaderText(null);
        alert.setContentText("No save found in directory '" + saveDirectory + "'.");
        alert.showAndWait();
    }

    /**
     * Presents a choice selection dialog populated with available save names.
     *
     * @param availableSaves a list of names representing active files on the disk
     * @return an {@link Optional} containing the chosen filename, or empty if cancelled
     */
    public Optional<String> showLoadDialog(List<String> availableSaves) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(availableSaves.get(0), availableSaves);
        dialog.setTitle("Load a Simulation");
        dialog.setHeaderText("Select your save file:");
        dialog.setContentText("File:");
        return dialog.showAndWait();
    }

    /**
     * Prompts the user to enter a name for saving the current layout state.
     *
     * @return an {@link Optional} containing the trimmed filename string, or empty if cancelled
     */
    public Optional<String> showSaveDialog() {
        TextInputDialog dialog = new TextInputDialog("my_simulation");
        dialog.setTitle("Save Simulation");
        dialog.setHeaderText("Enter your save name:");
        dialog.setContentText("File name:");

        return dialog.showAndWait().map(String::trim).filter(name -> !name.isEmpty());
    }
}