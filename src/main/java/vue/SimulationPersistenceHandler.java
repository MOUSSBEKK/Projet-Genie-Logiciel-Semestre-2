package vue;

import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import modele.Grid;
import modele.SimulationSaver;

import java.util.List;

public class SimulationPersistenceHandler {

    public static void handleLoad(MainApp app) {
        List<String> sauvegardes = SimulationSaver.getSavedFilesList();

        if (sauvegardes.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Loading");
            alert.setHeaderText(null);
            alert.setContentText("No save found in directory '" + SimulationSaver.SAVE_DIR + "'.");
            alert.showAndWait();
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(sauvegardes.get(0), sauvegardes);
        dialog.setTitle("Load a simulation");
        dialog.setHeaderText("Select your save file:");
        dialog.setContentText("File:");

        dialog.showAndWait().ifPresent(fileName -> {
            Grid loadedGrid = SimulationSaver.loadSimulation(fileName);
            if (loadedGrid != null) {
                app.launchSimulation(loadedGrid, loadedGrid.getLength(), loadedGrid.getLanes());
            } else {
                System.err.println("Error: Unable to load the file.");
            }
        });
    }

    public static void handleSave(Grid grid) {
        TextInputDialog dialog = new TextInputDialog("my_simulation");
        dialog.setTitle("Save simulation");
        dialog.setHeaderText("Enter your save name:");
        dialog.setContentText("File name:");

        dialog.showAndWait().ifPresent(nom -> {
            String nomNettoye = nom.trim();
            if (!nomNettoye.isEmpty() && SimulationSaver.saveSimulation(grid, nomNettoye)) {
                System.out.println("Simulation saved as: " + nomNettoye);
            }
        });
    }
}