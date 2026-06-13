package vue;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.Optional;

/**
 * Dialog window that allows the user to configure the initial dimensions
 * of the simulation grid before creation or during a resizing operation.
 * * It encapsulates the input form components and converts the user selections
 * into structured integer data.
 * * @author YourName
 * @version 1.1
 */
public class SimulationConfigDialog {

    /**
     * Displays the configuration dialog modal and blocks execution until the user responds.
     * Extracts the raw horizontal and vertical cell counts specified within the inputs.
     *
     * @return an {@link Optional} containing an integer array formatted as {length, lanes}
     * if confirmed by the user; otherwise, an empty {@link Optional}.
     */
    public static Optional<int[]> show() {
        Dialog<int[]> dialog = new Dialog<>();
        dialog.setTitle("New Simulation");
        dialog.setHeaderText("Configure the traffic grid dimensions");

        // Define and append custom operational buttons to the dialog pane
        ButtonType validerButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(validerButtonType, ButtonType.CANCEL);

        // Configure the inner form layout geometry
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);


        Spinner<Integer> lengthSpinner = new Spinner<>(30, 2000, 50);
        Spinner<Integer> lanesSpinner = new Spinner<>(1, 20, 3);

        // Rend les champs éditables pour pouvoir taper au clavier
        lengthSpinner.setEditable(true);
        lanesSpinner.setEditable(true);

        // Populate the layout grid with descriptive labels and corresponding inputs
        gridPane.add(new Label("Road length (cells):"), 0, 0);
        gridPane.add(lengthSpinner, 1, 0);
        gridPane.add(new Label("Number of lanes:"), 0, 1);
        gridPane.add(lanesSpinner, 1, 1);

        dialog.getDialogPane().setContent(gridPane);

        // Map and convert the input states into the target result structure upon confirmation
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == validerButtonType) {
                return new int[]{lengthSpinner.getValue(), lanesSpinner.getValue()};
            }
            return null;
        });

        // Prompt the modal window and pause application lifecycle thread until dismissed
        return dialog.showAndWait();
    }
}