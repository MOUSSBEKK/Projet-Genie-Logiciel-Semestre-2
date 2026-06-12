package vue;

import controler.TrafficSimulationController;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import modele.Grid;
import modele.Simulation;

public class SimulationToolbar extends ScrollPane {

    public SimulationToolbar(TrafficSimulationController controller, Simulation simulation, Grid grid, Runnable onReturnMenu, Runnable onResize) {
        VBox toolbar = new VBox(10);
        toolbar.setAlignment(Pos.CENTER);
        toolbar.setStyle("-fx-padding: 15px; -fx-background-color: #1A252F;");

        this.setFitToWidth(true);
        this.setFitToHeight(false);
        this.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        this.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        this.setPannable(true);
        this.setPrefHeight(120);
        this.setStyle("-fx-background: #1A252F; -fx-background-color: #1A252F; -fx-border-color: transparent;");

        // --- OUTILS DE DESSIN ---
        ToggleGroup toolGroup = new ToggleGroup();
        HBox toolRow = new HBox(12);
        toolRow.setAlignment(Pos.CENTER_LEFT);

        String[] tools = {"CAR","TRUCK","BUS","ERASE","ROAD","GRASS","WALL","ENTRY","ENTRY_AGRESSIVE","ENTRY_CALM","ENTRY_PANICKED","ENTRY_CRAZY","EXIT"};

        for (String tool : tools) {
            ToggleButton btn = new ToggleButton(tool);
            btn.setToggleGroup(toolGroup);
            btn.setStyle("-fx-font-weight: bold; -fx-padding: 8px 15px; -fx-cursor: hand;");
            if ("CAR".equals(tool)) btn.setSelected(true);
            btn.setOnAction(e -> controller.setCurrentTool(tool));
            toolRow.getChildren().add(btn);
        }
        toolbar.getChildren().add(toolRow);

        // --- SLIDERS ET BOUTONS ---
        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);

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

        // NOUVEAU SLIDER (Ajout de ton ami)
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

        Button btnPause = createStyledButton("Pause / Play", "#E67E22");
        btnPause.setOnAction(e -> controller.setPaused(!controller.isPaused()));

        Button btnStep = createStyledButton("Tick (Step)", "#7F8C8D");
        btnStep.setOnAction(e -> controller.step());

        Button btnSave = createStyledButton("Save", "#27AE60");
        btnSave.setOnAction(e -> SimulationPersistenceHandler.handleSave(grid));

        Button btnMenu = createStyledButton("Main Menu", "#C0392B");
        btnMenu.setOnAction(e -> onReturnMenu.run());

        Button btnResize = createStyledButton("Dimensions", "#9B59B6");
        btnResize.setOnAction(e -> onResize.run());

        controlRow.getChildren().addAll(probaLabel, probaSlider, spawnLabel, spawnSlider, speedLabel, speedSlider, btnPause, btnStep, btnSave, btnMenu, btnResize);
        toolbar.getChildren().add(controlRow);

        this.setContent(toolbar);
    }

    private Button createStyledButton(String text, String colorHex) {
        Button btn = new Button(text);
        btn.setStyle("-fx-base: " + colorHex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        return btn;
    }
}