package vue;

import controler.TrafficSimulationController;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modele.CellType;
import modele.Grid;
import modele.Simulation;
import modele.SimulationSaver;

import java.util.List;
import java.util.Optional;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showMainMenu();
    }

    /**
     * Displays the main menu: New Simulation or Load.
     */
    private void showMainMenu() {
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;");

        Label titleLabel = new Label("TRAFFIC SIMULATOR");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ECF0F1; -fx-padding: 0 0 20px 0;");

        Button btnNewSim = new Button("New Simulation (Empty)");
        btnNewSim.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #16A085; -fx-text-fill: white; -fx-cursor: hand;");
        btnNewSim.setOnAction(e -> {
            SimulationConfigDialog.show().ifPresent(dimensions -> {
                int length = dimensions[0];
                int lanes = dimensions[1];
                launchNewSimulation(length, lanes);
            });
        });

        Button btnLoadSim = new Button("Load Simulation");
        btnLoadSim.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #3498DB; -fx-text-fill: white; -fx-cursor: hand;");
        btnLoadSim.setOnAction(e -> handleLoadSimulation());

        menuRoot.getChildren().addAll(titleLabel, btnNewSim, btnLoadSim);

        Scene scene = new Scene(menuRoot, 1024, 768);
        primaryStage.setTitle("Traffic Simulator - Home");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.show();
    }

    private void handleLoadSimulation() {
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

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(fileName -> {
            Grid loadedGrid = SimulationSaver.loadSimulation(fileName);
            if (loadedGrid != null) {
                launchSimulation(loadedGrid, loadedGrid.getLength(), loadedGrid.getLanes());
            } else {
                System.err.println("Error: Unable to load the file.");
            }
        });
    }

    private void launchNewSimulation(int length, int lanes) {
        Grid grid = new Grid(length, lanes);
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                grid.getCells()[l][p].setType(CellType.GRASS);
            }
        }
        launchSimulation(grid, length, lanes);
    }

    private void launchSimulation(Grid grid, int length, int lanes) {
        double cellSize = 12.0;

        Simulation simulation = new Simulation();
        SimulationTheme theme = SimulationTheme.createModernTheme();
        TrafficCanvasView view = new TrafficCanvasView(length, lanes, cellSize, theme);
        TrafficSimulationController controller = new TrafficSimulationController(simulation, grid, view, cellSize);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #34495E;");

        ScrollPane canvasScrollPane = new ScrollPane(view);
        canvasScrollPane.setPannable(true);
        canvasScrollPane.setFitToWidth(true);
        canvasScrollPane.setFitToHeight(true);

        javafx.scene.layout.StackPane centerContainer = new javafx.scene.layout.StackPane(view);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setStyle("-fx-background-color: #34495E;");

        canvasScrollPane.setContent(centerContainer);
        canvasScrollPane.setStyle(
                "-fx-background: #34495E;" +
                        "-fx-background-color: #34495E;" +
                        "-fx-viewport-background: #34495E;" +
                        "-fx-border-color: transparent;"
        );

        root.setCenter(canvasScrollPane);

        root.setRight(controller.getStatsView());
        controller.getStatsView().setPrefWidth(400);

        VBox toolbar = new VBox(10);
        toolbar.setAlignment(Pos.CENTER);
        toolbar.setStyle("-fx-padding: 15px; -fx-background-color: #1A252F;");

        ScrollPane toolbarScroll = new ScrollPane(toolbar);
        toolbarScroll.setFitToWidth(true);
        toolbarScroll.setFitToHeight(false);
        toolbarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        toolbarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        toolbarScroll.setPannable(true);
        toolbarScroll.setPrefHeight(120);
        toolbarScroll.setStyle("-fx-background: #1A252F; -fx-background-color: #1A252F; -fx-border-color: transparent;");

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

        // --- CONTROLS ---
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

        Label spawnLabel = new Label("Spawn: 10%");
        spawnLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");
        Slider spawnSlider = new Slider(0.0, 1.0, 0.1);
        spawnSlider.setPrefWidth(140);
        spawnSlider.setStyle("-fx-cursor: hand;");
        spawnSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double taux = newVal.doubleValue();
            modele.rules.EntryRule.setTauxApparition(taux);
            spawnLabel.setText(String.format("Spawn: %.0f%%", taux * 100));
        });

        // --- SIMULATION SPEED (FPS) ---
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

        // Action Buttons
        Button btnPause = new Button("Pause / Play");
        btnPause.setStyle("-fx-base: #E67E22; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnPause.setOnAction(e -> controller.setPaused(!controller.isPaused()));

        Button btnStep = new Button("Tick (Step)");
        btnStep.setStyle("-fx-font-weight: bold; -fx-cursor: hand;");
        btnStep.setOnAction(e -> controller.step());

        Button btnSave = new Button("Save");
        btnSave.setStyle("-fx-base: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnSave.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog("my_simulation");
            dialog.setTitle("Save simulation");
            dialog.setHeaderText("Enter your save name:");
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

        Button btnMenu = new Button("Main Menu");
        btnMenu.setStyle("-fx-base: #C0392B; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnMenu.setOnAction(e -> {
            controller.stop();
            showMainMenu();
        });

        Button btnResize = new Button("Dimensions");
        btnResize.setStyle("-fx-base: #9B59B6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnResize.setOnAction(e -> {
            boolean wasPaused = controller.isPaused();
            controller.setPaused(true);

            SimulationConfigDialog.show().ifPresent(dimensions -> {
                int newLength = dimensions[0];
                int newLanes = dimensions[1];

                grid.resize(newLength, newLanes);

                TrafficCanvasView newView = new TrafficCanvasView(newLength, newLanes, cellSize, theme);

                javafx.scene.layout.StackPane resizeContainer = new javafx.scene.layout.StackPane(newView);
                resizeContainer.setAlignment(Pos.CENTER);
                resizeContainer.setStyle("-fx-background-color: #34495E;");

                canvasScrollPane.setContent(resizeContainer);

                controller.stop();
                launchSimulation(grid, newLength, newLanes);
            });
        });

        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);
        controlRow.getChildren().addAll(probaLabel, probaSlider, spawnLabel, spawnSlider, speedLabel, speedSlider, btnPause, btnStep, btnSave, btnMenu, btnResize);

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