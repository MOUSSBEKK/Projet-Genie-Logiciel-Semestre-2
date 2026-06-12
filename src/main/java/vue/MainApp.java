package vue;

import controler.TrafficSimulationController;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import modele.CellType;
import modele.Grid;
import modele.Simulation;
import modele.SimulationSaver;


import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Main JavaFX application class managing the graphical interface, 
 * the main menu, and the layout configurations for the traffic simulator.
 */
public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showMainMenu();
    }

    /**
     * Displays the sleek main menu: New Simulation (Sandbox) or Load.
     */
    private void showMainMenu() {
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;");

        Label titleLabel = new Label("TRAFFIC SIMULATOR");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ECF0F1; -fx-padding: 0 0 20px 0;");

        // BUTTON: NEW SIMULATION (Directly launches an empty grid)
        Button btnNewSim = new Button("New Simulation (Empty)");
        btnNewSim.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #16A085; -fx-text-fill: white; -fx-cursor: hand;");
        btnNewSim.setOnAction(e -> launchSimulation(null));

        // BUTTON: LOAD SIMULATION
        Button btnLoadSim = new Button("Load a Simulation");
        btnLoadSim.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #3498DB; -fx-text-fill: white; -fx-cursor: hand;");
        btnLoadSim.setOnAction(e -> handleLoadSimulation());

        menuRoot.getChildren().addAll(titleLabel, btnNewSim, btnLoadSim);

        Scene scene = new Scene(menuRoot, 1024, 768);
        primaryStage.setTitle("Traffic Simulator - Home");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.show();
    }

    /**
     * Handles the dialog box to load a saved grid.
     */
    private void handleLoadSimulation() {
    // Retrieves the list of existing .save files
    List<String> sauvegardes = SimulationSaver.getSavedFilesList();

    if (sauvegardes.isEmpty()) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Loading");
        alert.setHeaderText(null);
        alert.setContentText("No save files found in the directory '" + SimulationSaver.SAVE_DIR + "'.");
        alert.showAndWait();
        return;
    }

    // Creates the choice dialog box with the first save file selected by default
    ChoiceDialog<String> dialog = new ChoiceDialog<>(sauvegardes.get(0), sauvegardes);
    dialog.setTitle("Load a simulation");
    dialog.setHeaderText("Select your save file:");
    dialog.setContentText("File:");

    // Displays the dialog box
    Optional<String> result = dialog.showAndWait();
    
    result.ifPresent(fileName -> {
        Grid loadedGrid = SimulationSaver.loadSimulation(fileName);
        if (loadedGrid != null) {
            launchSimulation(loadedGrid);
        } else {
            System.err.println("Error: Unable to load the file.");
        }
    });
}

    /**
     * Initializes and launches the simulation.
     * @param savedGrid If null, creates a new empty sandbox. Otherwise, loads the provided grid.
     */
    private void launchSimulation(Grid savedGrid) {
        int length = 120;
        int lanes = 7;
        double cellSize = 12.0;

        Grid grid;

        if (savedGrid != null) {
            // Use the grid loaded from the file
            grid = savedGrid;
            length = grid.getLength();  
            lanes = grid.getLanes();  
        } else {
            // Pure Sandbox Mode: New grid entirely filled with grass
            grid = new Grid(length, lanes);
            for (int l = 0; l < lanes; l++) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.GRASS);
                }
            }
        }

        Simulation simulation = new Simulation();
        SimulationTheme theme = SimulationTheme.createModernTheme();
        TrafficCanvasView view = new TrafficCanvasView(length, lanes, cellSize, theme);
        TrafficSimulationController controller = new TrafficSimulationController(simulation, grid, view, cellSize);

        // --- INTERFACE LAYOUT (BorderPane) ---
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #34495E;");
        root.setCenter(view);

        root.setRight(controller.getStatsView());
        controller.getStatsView().setPrefWidth(400);

        // Toolbar
        VBox toolbar = new VBox(10);
        toolbar.setAlignment(Pos.CENTER);
        toolbar.setStyle("-fx-padding: 15px; -fx-background-color: #1A252F;");

        ScrollPane toolbarScroll = new ScrollPane(toolbar);

        toolbarScroll.setFitToWidth(true);
        toolbarScroll.setFitToHeight(false);

        toolbarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        toolbarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        toolbarScroll.setPannable(true);
        toolbarScroll.setPrefHeight(120); // adjust according to your needs
        toolbarScroll.setStyle( "-fx-background: #1A252F;" + "-fx-background-color: #1A252F;" + "-fx-border-color: transparent;");

        ToggleGroup toolGroup = new ToggleGroup();

        HBox toolRow = new HBox(12);
        toolRow.setAlignment(Pos.CENTER_LEFT);

        String[] tools = {"CAR","TRUCK","BUS","ERASE","ROAD","GRASS","WALL","ENTRY","ENTRY_AGRESSIVE","ENTRY_CALM","ENTRY_PANICKED","ENTRY_CRAZY","EXIT"};

        for (String tool : tools) {
            ToggleButton btn = new ToggleButton(tool);
            btn.setToggleGroup(toolGroup);
            btn.setStyle("-fx-font-weight: bold; -fx-padding: 8px 15px; -fx-cursor: hand;");
            if ("CAR".equals(tool)) {
                btn.setSelected(true);
            }
            btn.setOnAction(e -> controller.setCurrentTool(tool));
            toolRow.getChildren().add(btn);
        }
        toolbar.getChildren().add(toolRow);

        // Braking setting
        Label probaLabel = new Label("Braking: 20%");
        probaLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");

        Slider probaSlider = new Slider(0.0, 1.0, 0.2);
        probaSlider.setPrefWidth(140);
        probaSlider.setStyle("-fx-cursor: hand;");
        probaSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double proba = newVal.doubleValue();
            simulation.setProbabiliteFreinage(proba);
            probaLabel.setText(String.format("Braking: %.0f%%", proba * 100));
        });


        // NEW: Spawn rate setting
        Label spawnLabel = new Label("Spawn Rate: 10%");
        spawnLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");

        Slider spawnSlider = new Slider(0.0, 1.0, 0.1); // Min 0, Max 1, Initial value 0.1
        spawnSlider.setPrefWidth(140);
        spawnSlider.setStyle("-fx-cursor: hand;");
        spawnSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double taux = newVal.doubleValue();
            // Direct call to the static method created in EntryRule
            modele.rules.EntryRule.setTauxApparition(taux);
            spawnLabel.setText(String.format("Spawn Rate: %.0f%%", taux * 100));
        });


        // Action buttons
        Button btnPause = new Button("Pause / Play");
        btnPause.setStyle("-fx-base: #E67E22; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnPause.setOnAction(e -> controller.setPaused(!controller.isPaused()));

        Button btnStep = new Button("Tick (Step)");
        btnStep.setStyle("-fx-font-weight: bold; -fx-cursor: hand;");
        btnStep.setOnAction(e -> controller.step());

        // SAVE BUTTON
        Button btnSave = new Button("Save");
        btnSave.setStyle("-fx-base: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnSave.setOnAction(e -> {
            // Creates a text input dialog box
            TextInputDialog dialog = new TextInputDialog("my_simulation");
            dialog.setTitle("Save the simulation");
            dialog.setHeaderText("Enter your save file name:");
            dialog.setContentText("File name:");

            Optional<String> result = dialog.showAndWait();
            
            if (result.isPresent() && !result.get().trim().isEmpty()) {
                String nomFichier = result.get().trim();
                boolean reussi = SimulationSaver.saveSimulation(grid, nomFichier);
                
                if (reussi) {
                    System.out.println("Simulation saved as: " + nomFichier);
                }
            }
        });

        Button btnMenu = new Button("Back to Menu");
        btnMenu.setStyle("-fx-base: #C0392B; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnMenu.setOnAction(e -> {
            controller.stop();
            showMainMenu();
        });


        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);

        controlRow.getChildren().addAll(probaLabel,probaSlider,spawnLabel,spawnSlider,btnPause,btnStep,btnSave,btnMenu);

        toolbar.getChildren().add(controlRow);
        root.setBottom(toolbarScroll);


        Scene simScene = new Scene(root);
        primaryStage.setScene(simScene);
        primaryStage.setFullScreen(true);

        controller.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}