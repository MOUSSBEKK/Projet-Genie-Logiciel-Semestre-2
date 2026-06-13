package vue;

import app.MainApp;
import controler.GridGeometryController;
import controler.PersistenceController;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Visual representation of the application's home screen / main landing menu.
 * <p>
 * This class complies with the Single Responsibility Principle (SRP) by isolating the
 * presentation layout of the main menu from any instantiation rules, workflow routers,
 * or infrastructure I/O interactions. It gathers user input data via dialog triggers
 * and immediately delegates the payload execution downstream to a specialized controller.
 * </p>
 */
public class MainMenuView {

    /**
     * Constructs and configures the main menu scene layout.
     * Sets up the layout container, typography, color schemes, and injects dependency controllers.
     *
     * @param app                 the main application router instance used to navigate scenes
     * @param lifecycleController the dedicated controller handling simulation grid creation lifecycles
     * @param persistenceController the controller managing infrastructure storage and file operations
     * @return a fully constructed {@link Scene} containing the main menu interface
     */
    public static Scene createScene(MainApp app, GridGeometryController lifecycleController, PersistenceController persistenceController) {
        // Vertical layout container with 25px spacing between components
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;"); // Deep slate blue background

        // Main header title label styling
        Label titleLabel = new Label("TRAFFIC SIMULATOR");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ECF0F1; -fx-padding: 0 0 20px 0;");

        // "New Simulation" action button configuration
        Button btnNewSim = createMenuButton("New Simulation (Empty)", "#16A085");
        btnNewSim.setOnAction(e -> {
            // Pure UI Responsibility: Trigger the dialog inside the View package layer
            SimulationConfigDialog.show().ifPresent(dimensions -> {
                int length = dimensions[0];
                int lanes = dimensions[1];

                lifecycleController.createNewGrid(length, lanes);
            });
        });

        // "Load Simulation" action button configuration
        Button btnLoadSim = createMenuButton("Load Simulation", "#3498DB");
        btnLoadSim.setOnAction(e -> {
            // FIX (SRP/DIP): Triggers the file selection, model loading and routing workflow via controller delegation
            persistenceController.handleLoadSimulation();
        });

        // Populate the root container with styled elements
        menuRoot.getChildren().addAll(titleLabel, btnNewSim, btnLoadSim);

        // Return the constructed scene with a standard fallback resolution
        return new Scene(menuRoot, 1024, 768);
    }

    /**
     * Factory method designed to maintain DRY (Don't Repeat Yourself) compliance
     * when generating standard navigation buttons for the main menu.
     *
     * @param text     the textual description displayed inside the button
     * @param colorHex the background hex color token used to style the button component
     * @return a standardized, custom-styled JavaFX {@link Button}
     */
    private static Button createMenuButton(String text, String colorHex) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: " + colorHex + "; -fx-text-fill: white; -fx-cursor: hand;");
        return btn;
    }
}