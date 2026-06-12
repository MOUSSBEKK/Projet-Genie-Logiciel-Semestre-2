package vue;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.Optional;

/**
 * Boîte de dialogue permettant à l'utilisateur de configurer
 * les dimensions initiales de la simulation.
 */
public class SimulationConfigDialog {

    /**
     * Affiche la boîte de dialogue et attend la réponse de l'utilisateur.
     * @return Un Optional contenant un tableau {longueur, voies} si validé, sinon vide.
     */
    public static Optional<int[]> show() {
        Dialog<int[]> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Simulation");
        dialog.setHeaderText("Configurez les dimensions de la grille de trafic");

        // Boutons
        ButtonType validerButtonType = new ButtonType("Créer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(validerButtonType, ButtonType.CANCEL);

        // Mise en page du formulaire
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        // Spinners avec (min, max, defaut)
        Spinner<Integer> lengthSpinner = new Spinner<>(10, 200, 50);
        Spinner<Integer> lanesSpinner = new Spinner<>(1, 10, 3);

        gridPane.add(new Label("Longueur de la route (cases) :"), 0, 0);
        gridPane.add(lengthSpinner, 1, 0);
        gridPane.add(new Label("Nombre de voies :"), 0, 1);
        gridPane.add(lanesSpinner, 1, 1);

        dialog.getDialogPane().setContent(gridPane);

        // Conversion du résultat au clic sur "Créer"
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == validerButtonType) {
                return new int[]{lengthSpinner.getValue(), lanesSpinner.getValue()};
            }
            return null;
        });

        // showAndWait() bloque l'exécution jusqu'à ce que l'utilisateur ferme la fenêtre
        return dialog.showAndWait();
    }
}