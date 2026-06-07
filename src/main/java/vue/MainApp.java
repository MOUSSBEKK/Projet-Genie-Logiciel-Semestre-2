package vue;

import controler.TrafficSimulationController;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modele.CellType;
import modele.Grid;
import modele.Simulation;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showMainMenu();
    }

    /**
     * Affiche le menu principal de l'application en plein écran.
     */
    private void showMainMenu() {
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;");

        Label titleLabel = new Label("TRAFFIC SIMULATOR");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ECF0F1; -fx-padding: 0 0 20px 0;");

        Button btnHighway = new Button("Exemple Autoroute");
        btnHighway.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #34495E; -fx-text-fill: white; -fx-cursor: hand;");
        btnHighway.setOnAction(e -> launchSimulation(false));

        Button btnSandbox = new Button("Bac à Sable (Vide)");
        btnSandbox.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: #16A085; -fx-text-fill: white; -fx-cursor: hand;");
        btnSandbox.setOnAction(e -> launchSimulation(true));

        menuRoot.getChildren().addAll(titleLabel, btnHighway, btnSandbox);

        Scene scene = new Scene(menuRoot, 1024, 768);
        primaryStage.setTitle("Traffic Simulator - Menu");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true); // Forçage du mode plein écran natif
        primaryStage.show();
    }

    /**
     * Initialise et lance l'interface de la simulation.
     * @param isSandbox true si l'utilisateur choisit le mode bac à sable vide, false pour l'autoroute.
     */
    private void launchSimulation(boolean isSandbox) {
        // Définition d'une grille longue (120 cases) avec le ratio d'origine (16 pixels)
        // 120 * 16 = 1920 pixels de large, idéal pour occuper un écran complet sans dézoomer.
        int length = 120;
        int lanes = 7;
        double cellSize = 12.0;

        Grid grid = new Grid(length, lanes);

        // --- CONFIGURATION INITIALISE DU TERRAIN ---
        if (isSandbox) {
            // Mode Bac à sable : Remplissage intégral d'herbe. Tout est modifiable/supprimable.
            for (int l = 0; l < lanes; l++) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.GRASS);
                }
            }
        } else {
            // Mode Autoroute : On initialise d'abord tout en herbe pour sculpter les axes propres
            for (int l = 0; l < lanes; l++) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.GRASS);
                }
            }

            // Axes principaux de l'autoroute (Voies indexées 2, 4 et 5)
            int[] mainLanes = {2, 4, 5};
            for (int l : mainLanes) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.ROAD);
                }
                // Sources de trafic continu à gauche et collecteurs de mémoire en bout de course à droite
                grid.getCells()[l][0].setType(CellType.ENTRY);
                grid.getCells()[l][length - 1].setType(CellType.EXIT);
            }

            // PREMIÈRE BRETELLE D'INSERTION (Voie indexée 1 -> Insertion vers la Voie 2)
            grid.getCells()[1][10].setType(CellType.ENTRY); // Entrée de la bretelle
            for (int p = 11; p < 50; p++) {
                grid.getCells()[1][p].setType(CellType.ROAD); // Voie d'accélération
            }
            grid.getCells()[1][50].setType(CellType.WALL); // Mur de fin : provoque le rabattement forcé

            // DEUXIÈME BRETELLE D'INSERTION (Voie indexée 3 -> Insertion vers la Voie 4)
            grid.getCells()[3][60].setType(CellType.ENTRY); // Entrée située plus loin sur le tracé
            for (int p = 61; p < 100; p++) {
                grid.getCells()[3][p].setType(CellType.ROAD); // Voie d'accélération
            }
            grid.getCells()[3][100].setType(CellType.WALL); // Mur de fin : provoque le rabattement forcé
        }

        Simulation simulation = new Simulation();
        SimulationTheme theme = SimulationTheme.createModernTheme();
        TrafficCanvasView view = new TrafficCanvasView(length, lanes, cellSize, theme);
        TrafficSimulationController controller = new TrafficSimulationController(simulation, grid, view, cellSize);

        // --- ENCAPSULATION DE L'INTERFACE (BorderPane) ---
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #34495E;");
        root.setCenter(view);

        // AJOUT DE LA VUE STATISTIQUE
        root.setRight(controller.getStatsView());
        //Gestion de la largeur de la vue statistique
        controller.getStatsView().setPrefWidth(400);

        // Barre d'outils inférieure (Contrôles et Pinceaux)
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER);
        toolbar.setStyle("-fx-padding: 15px; -fx-background-color: #1A252F;");

        // Groupe exclusif pour les outils de dessin
        ToggleGroup toolGroup = new ToggleGroup();

        // ⭐ NOUVEAU : Ajout de "TRUCK" et "BUS" dans le tableau d'outils ! ⭐
        String[] tools = {"CAR", "TRUCK", "BUS", "ERASE", "ROAD", "GRASS", "WALL", "ENTRY", "EXIT"};

        for (String tool : tools) {
            ToggleButton btn = new ToggleButton(tool);
            btn.setToggleGroup(toolGroup);
            btn.setStyle("-fx-font-weight: bold; -fx-padding: 8px 15px; -fx-cursor: hand;");
            if ("CAR".equals(tool)) {
                btn.setSelected(true); // Sélection par défaut
            }
            btn.setOnAction(e -> controller.setCurrentTool(tool));
            toolbar.getChildren().add(btn);
        }

        // --- ZONE DE RÉGLAGE DYNAMIQUE DU FREINAGE ---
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

        // --- BOUTONS DE CONTRÔLE DE FLUX ---
        Button btnPause = new Button("Pause / Play");
        btnPause.setStyle("-fx-base: #E67E22; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnPause.setOnAction(e -> controller.setPaused(!controller.isPaused()));

        Button btnStep = new Button("Tick (Step)");
        btnStep.setStyle("-fx-font-weight: bold; -fx-cursor: hand;");
        btnStep.setOnAction(e -> controller.step());

        Button btnMenu = new Button("Retour Menu");
        btnMenu.setStyle("-fx-base: #C0392B; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnMenu.setOnAction(e -> {
            controller.stop(); // Interruption propre de la boucle d'animation
            showMainMenu();
        });

        // Assemblage final des commandes dans la barre inférieure
        toolbar.getChildren().addAll(probaLabel, probaSlider, btnPause, btnStep, btnMenu);
        root.setBottom(toolbar);

        Scene simScene = new Scene(root);
        primaryStage.setScene(simScene);
        primaryStage.setFullScreen(true); // Maintien de l'affichage plein écran

        controller.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}