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

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showMainMenu();
    }

    /**
     * Affiche le menu principal épuré : Nouvelle Simulation (Bac à sable) ou Charger.
     */
    private void showMainMenu() {
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;");

        Label titleLabel = new Label("TRAFFIC SIMULATOR");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ECF0F1; -fx-padding: 0 0 20px 0;");

        // BOUTON : NOUVELLE SIMULATION (Lance directement la grille vide)
        Button btnNewSim = new Button("Nouvelle Simulation (Vide)");
        btnNewSim.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #16A085; -fx-text-fill: white; -fx-cursor: hand;");
        btnNewSim.setOnAction(e -> launchSimulation(null));

        // BOUTON : CHARGER SIMULATION
        Button btnLoadSim = new Button("Charger une Simulation");
        btnLoadSim.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #3498DB; -fx-text-fill: white; -fx-cursor: hand;");
        btnLoadSim.setOnAction(e -> handleLoadSimulation());

        menuRoot.getChildren().addAll(titleLabel, btnNewSim, btnLoadSim);

        Scene scene = new Scene(menuRoot, 1024, 768);
        primaryStage.setTitle("Traffic Simulator - Accueil");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.show();
    }

    /**
     * Gère la boîte de dialogue pour charger une grille sauvegardée.
     */
    private void handleLoadSimulation() {
    // Récupère la liste des fichiers .save existants
    List<String> sauvegardes = SimulationSaver.getSavedFilesList();

    if (sauvegardes.isEmpty()) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Chargement");
        alert.setHeaderText(null);
        alert.setContentText("Aucune sauvegarde trouvée dans le dossier '" + SimulationSaver.SAVE_DIR + "'.");
        alert.showAndWait();
        return;
    }

    // Crée la boîte de dialogue de choix avec la première sauvegarde sélectionnée par défaut
    ChoiceDialog<String> dialog = new ChoiceDialog<>(sauvegardes.get(0), sauvegardes);
    dialog.setTitle("Charger une simulation");
    dialog.setHeaderText("Sélectionnez votre fichier de sauvegarde :");
    dialog.setContentText("Fichier :");

    // Affiche la boîte de dialogue
    Optional<String> result = dialog.showAndWait();
    
    result.ifPresent(fileName -> {
        Grid loadedGrid = SimulationSaver.loadSimulation(fileName);
        if (loadedGrid != null) {
            launchSimulation(loadedGrid);
        } else {
            System.err.println("Erreur : Impossible de charger le fichier.");
        }
    });
}

    /**
     * Initialise et lance la simulation.
     * @param savedGrid Si null, crée un nouveau bac à sable vide. Sinon, charge la grille passée.
     */
    private void launchSimulation(Grid savedGrid) {
        int length = 120;
        int lanes = 7;
        double cellSize = 12.0;

        Grid grid;

        if (savedGrid != null) {
            // On utilise la grille chargée depuis le fichier
            grid = savedGrid;
            length = grid.getLength();  
            lanes = grid.getLanes();  
        } else {
            // Mode Bac à sable pur : Nouvelle grille entièrement remplie d'herbe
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

        // --- INTERFACE (BorderPane) ---
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #34495E;");
        root.setCenter(view);

        root.setRight(controller.getStatsView());
        controller.getStatsView().setPrefWidth(400);

        // Barre d'outils
        VBox toolbar = new VBox(10);
        toolbar.setAlignment(Pos.CENTER);
        toolbar.setStyle("-fx-padding: 15px; -fx-background-color: #1A252F;");

        ScrollPane toolbarScroll = new ScrollPane(toolbar);

        toolbarScroll.setFitToWidth(true);
        toolbarScroll.setFitToHeight(false);

        toolbarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        toolbarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        toolbarScroll.setPannable(true);
        toolbarScroll.setPrefHeight(120); // à ajuster selon vos besoin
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

        // Réglage du freinage
        Label probaLabel = new Label("Freinage : 20%");
        probaLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");

        Slider probaSlider = new Slider(0.0, 1.0, 0.2);
        probaSlider.setPrefWidth(140);
        probaSlider.setStyle("-fx-cursor: hand;");
        probaSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double proba = newVal.doubleValue();
            simulation.setProbabiliteFreinage(proba);
            probaLabel.setText(String.format("Freinage : %.0f%%", proba * 100));
        });


    // NOUVEAU : Réglage du taux d'apparition (Spawn)
        Label spawnLabel = new Label("Apparition : 10%");
        spawnLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 15px;");

        Slider spawnSlider = new Slider(0.0, 1.0, 0.1); // Min 0, Max 1, Valeur initiale 0.1
        spawnSlider.setPrefWidth(140);
        spawnSlider.setStyle("-fx-cursor: hand;");
        spawnSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double taux = newVal.doubleValue();
            // Appel direct à la méthode statique créée dans EntryRule
            modele.rules.EntryRule.setTauxApparition(taux);
            spawnLabel.setText(String.format("Apparition : %.0f%%", taux * 100));
        });




        // Boutons d'action
        Button btnPause = new Button("Pause / Play");
        btnPause.setStyle("-fx-base: #E67E22; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnPause.setOnAction(e -> controller.setPaused(!controller.isPaused()));

        Button btnStep = new Button("Tick (Step)");
        btnStep.setStyle("-fx-font-weight: bold; -fx-cursor: hand;");
        btnStep.setOnAction(e -> controller.step());

        // BOUTON DE SAUVEGARDE
        Button btnSave = new Button("Sauvegarder");
        btnSave.setStyle("-fx-base: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnSave.setOnAction(e -> {
            // Crée une boîte de dialogue pour entrer du texte
            TextInputDialog dialog = new TextInputDialog("ma_simulation");
            dialog.setTitle("Sauvegarder la simulation");
            dialog.setHeaderText("Entrez le nom de votre sauvegarde :");
            dialog.setContentText("Nom du fichier :");

            Optional<String> result = dialog.showAndWait();
            
            if (result.isPresent() && !result.get().trim().isEmpty()) {
                String nomFichier = result.get().trim();
                boolean reussi = SimulationSaver.saveSimulation(grid, nomFichier);
                
                if (reussi) {
                    System.out.println("Simulation sauvegardée sous le nom : " + nomFichier);
                }
            }
        });

        Button btnMenu = new Button("Retour Menu");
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