package vue;

import app.MainApp;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Visual representation of the application's home screen / main landing menu.
 * This class is strictly responsible for layout construction and binding UI actions
 * to their respective functional service handlers.
 * * It complies with the Single Responsibility Principle (SRP) by isolating the
 * presentation of the menu from the underlying routing logic and data persistence.
 * * @author YourName
 * @version 1.1
 */
public class MainMenuView {

    /**
     * Constructs and configures the main menu scene layout.
     * Sets up the layout container, typography, color schemes, and user action hooks.
     *
     * @param app the main application router instance used to navigate scenes
     * @return a fully constructed {@link Scene} containing the main menu interface
     */
    public static Scene createScene(MainApp app) {
        // Vertical layout container with 25px spacing between components
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;"); // Deep slate blue background

        // Main header title label styling
        Label titleLabel = new Label("TRAFFIC SIMULATOR");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ECF0F1; -fx-padding: 0 0 20px 0;");

        // "New Simulation" action button configuration
        Button btnNewSim = createMenuButton("New Simulation (Empty)", "#16A085");
        btnNewSim.setOnAction(e -> GridGeometryHandler.handleCreateNewPrompt(app));

        // "Load Simulation" action button configuration
        Button btnLoadSim = createMenuButton("Load Simulation", "#3498DB");
        btnLoadSim.setOnAction(e -> SimulationPersistenceHandler.handleLoad(app));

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