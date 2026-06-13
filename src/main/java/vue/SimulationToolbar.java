package vue;

import controler.PersistenceController;
import controler.TrafficSimulationController;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import modele.Grid;
import modele.Simulation;

/**
 * A custom control panel component extending {@link ScrollPane}.
 * <p>
 * This toolbar acts strictly as a visual presentation container within the MVC architecture.
 * It complies with the Single Responsibility Principle (SRP) by offloading structural behaviors,
 * model data mutations, and infrastructure persistence tasks directly to dedicated controllers
 * or encapsulated execution hooks.
 * </p>
 */
public class SimulationToolbar extends ScrollPane {

    /**
     * Constructs and initializes the layout, styling, drawing tool toggles, and parameter sliders.
     *
     * @param controller            the central controller running the simulation lifecycle loop
     * @param persistenceController the controller managing infrastructure storage transactions
     * @param simulation            the active simulation model state wrapper
     * @param grid                  the layout board model tracking spatial configurations
     * @param onReturnMenu          a callback task triggered when returning to the landing view
     * @param onResize              a callback task triggered when requesting a workspace dimension update
     */
    public SimulationToolbar(TrafficSimulationController controller,
                             PersistenceController persistenceController,
                             Simulation simulation,
                             Grid grid,
                             Runnable onReturnMenu,
                             Runnable onResize) {

        // Vertical container hosting both the tools row and the controls row
        VBox toolbar = new VBox(10);
        toolbar.setAlignment(Pos.CENTER);
        toolbar.setStyle("-fx-padding: 15px; -fx-background-color: #1A252F;");

        // Self-configure ScrollPane attributes to ensure horizontal layout flexibility
        this.setFitToWidth(true);
        this.setFitToHeight(false);
        this.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        this.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        this.setPannable(true);
        this.setPrefHeight(120);
        this.setStyle("-fx-background: #1A252F; -fx-background-color: #1A252F; -fx-border-color: transparent;");

        // --- DRAWING TOOLBAR ---
        ToggleGroup toolGroup = new ToggleGroup();
        HBox toolRow = new HBox(12);
        toolRow.setAlignment(Pos.CENTER_LEFT);

        // List of all accessible item types for placement/manipulation
        String[] tools = {"CAR","TRUCK","BUS","ERASE","ROAD","GRASS","WALL","ENTRY","ENTRY_AGRESSIVE","ENTRY_CALM","ENTRY_PANICKED","ENTRY_CRAZY","EXIT"};

        // Programmatically generate individual tool selection toggles
        for (String tool : tools) {
            ToggleButton btn = new ToggleButton(tool);
            btn.setToggleGroup(toolGroup);
            btn.setStyle("-fx-font-weight: bold; -fx-padding: 8px 15px; -fx-cursor: hand;");

            // Default select the CAR tool upon entry
            if ("CAR".equals(tool)) btn.setSelected(true);

            // Notify the controller of drawing strategy mutations
            btn.setOnAction(e -> controller.setCurrentTool(tool));
            toolRow.getChildren().add(btn);
        }
        toolbar.getChildren().add(toolRow);

        // --- VARIABLE SLIDERS & CORE UTILITIES ---
        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);

        // Slider 1: Random deceleration braking threshold probability
        Label probaLabel = new Label("Braking: 20%");
        probaLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");
        Slider probaSlider = new Slider(0.0, 1.0, 0.2);
        probaSlider.setPrefWidth(140);
        probaSlider.setStyle("-fx-cursor: hand;");
        probaSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double proba = newVal.doubleValue();
            // Delegated to simulation model through direct method hook
            simulation.setProbabiliteFreinage(proba);
            probaLabel.setText(String.format("Braking: %.0f%%", proba * 100));
        });

        // Slider 2: Entry point vehicle spawn rate percentage
        Label spawnLabel = new Label("Spawn: 10%");
        spawnLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");
        Slider spawnSlider = new Slider(0.0, 1.0, 0.1);
        spawnSlider.setPrefWidth(140);
        spawnSlider.setStyle("-fx-cursor: hand;");
        spawnSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double taux = newVal.doubleValue();
            // TODO: Ideally move this global static mutator 'EntryRule.setTauxApparition'
            // inside a dedicated SimulationConfig service or Controller to avoid static coupling.
            modele.rules.EntryRule.setTauxApparition(taux);
            spawnLabel.setText(String.format("Spawn: %.0f%%", taux * 100));
        });

        // Slider 3: Target processing loops execution frame rate limit (FPS)
        Label speedLabel = new Label("Speed: 5 FPS");
        speedLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");
        Slider speedSlider = new Slider(1.0, 60.0, 5.0);
        speedSlider.setPrefWidth(140);
        speedSlider.setStyle("-fx-cursor: hand;");
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double fps = newVal.doubleValue();
            controller.setSpeedFPS(fps);
            speedLabel.setText(String.format("Speed: %02d FPS", (int) fps));
        });

        // --- TRANSACTION AND CONTROL ACTION BUTTONS ---
        Button btnPause = createStyledButton("Pause / Play", "#E67E22");
        btnPause.setOnAction(e -> controller.setPaused(!controller.isPaused()));

        Button btnStep = createStyledButton("Tick (Step)", "#7F8C8D");
        btnStep.setOnAction(e -> controller.step());

        Button btnSave = createStyledButton("Save", "#27AE60");
        btnSave.setOnAction(e -> persistenceController.handleSaveSimulation(grid));

        Button btnMenu = createStyledButton("Main Menu", "#C0392B");
        btnMenu.setOnAction(e -> onReturnMenu.run());

        Button btnResize = createStyledButton("Dimensions", "#9B59B6");
        btnResize.setOnAction(e -> onResize.run());

        // Assemble the final utility control structure hierarchy
        controlRow.getChildren().addAll(probaLabel, probaSlider, spawnLabel, spawnSlider, speedLabel, speedSlider, btnPause, btnStep, btnSave, btnMenu, btnResize);
        toolbar.getChildren().add(controlRow);

        this.setContent(toolbar);
    }

    /**
     * Factory method intended to simplify explicit theme coloring on uniform control actions
     *
     * @param text     the label text displayed on the surface of the button
     * @param colorHex a hex color token defining the -fx-base style attribute
     * @return a stylized JavaFX {@link Button} instance
     */
    private Button createStyledButton(String text, String colorHex) {
        Button btn = new Button(text);
        btn.setStyle("-fx-base: " + colorHex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        return btn;
    }
}