package vue;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modele.Grid;
import modele.Simulation;
import controler.TrafficSimulationController;
import modele.CellType;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showMainMenu();
    }

    // Affiche le menu d'accueil plein écran
    private void showMainMenu() {
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;");

        Button btnHighway = new Button("Exemple Autoroute");
        btnHighway.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 300px; -fx-base: #34495E; -fx-text-fill: white;");
        btnHighway.setOnAction(e -> launchSimulation(false));

        Button btnSandbox = new Button("Bac à Sable (Vide)");
        btnSandbox.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 300px; -fx-base: #16A085; -fx-text-fill: white;");
        btnSandbox.setOnAction(e -> launchSimulation(true));

        menuRoot.getChildren().addAll(btnHighway, btnSandbox);

        Scene scene = new Scene(menuRoot, 1024, 768);
        primaryStage.setTitle("Traffic Simulator - Menu");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true); // Forçage du Plein Écran
        primaryStage.show();
    }

    // Initialise et lance la simulation selon le mode choisi
    private void launchSimulation(boolean isSandbox) {
        // ⭐ CONSTRUIRE UNE GRILLE GÉANTE SANS DÉZOOMER ⭐
        // length = 120 avec cellSize = 16.0 occupe exactement 1920 pixels de large
        int length = 120;
        int lanes = 7;
        double cellSize = 16.0;

        Grid grid = new Grid(length, lanes);

        // --- LOGIQUE DE SCULPTURE DU TERRAIN ---
        if (isSandbox) {
            // Mode Bac à sable : Un champ d'herbe vierge où tout est modifiable/supprimable
            for (int l = 0; l < lanes; l++) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.GRASS);
                }
            }
        } else {
            // Mode Autoroute : Initialisation par défaut en herbe pour dessiner nos axes
            for (int l = 0; l < lanes; l++) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.GRASS);
                }
            }

            // A. Les 3 Voies Principales de l'Autoroute (Voies 2, 4 et 5)
            int[] mainLanes = {2, 4, 5};
            for (int l : mainLanes) {
                for (int p = 0; p < length; p++) {
                    grid.getCells()[l][p].setType(CellType.ROAD);
                }
                // Générateurs de flux continu à gauche et destructeurs à droite
                grid.getCells()[l][0].setType(CellType.ENTRY);
                grid.getCells()[l][length - 1].setType(CellType.EXIT);
            }

            // B. PREMIÈRE VOIE D'INSERTION (Voie 1 - Se fond dans la Voie Principale 2)
            grid.getCells()[1][10].setType(CellType.ENTRY); // Spawn de la première bretelle
            for (int p = 11; p < 50; p++) {
                grid.getCells()[1][p].setType(CellType.ROAD); // Voie d'accélération
            }
            grid.getCells()[1][50].setType(CellType.WALL); // Fin de la bretelle : force l'insertion à gauche

            // C. DEUXIÈME VOIE D'INSERTION (Voie 3 - Se fond dans la Voie Principale 4)
            grid.getCells()[3][60].setType(CellType.ENTRY); // Spawn de la deuxième bretelle plus loin
            for (int p = 61; p < 100; p++) {
                grid.getCells()[3][p].setType(CellType.ROAD); // Voie d'accélération
            }
            grid.getCells()[3][100].setType(CellType.WALL); // Fin de la bretelle : force l'insertion à gauche
        }

        Simulation simulation = new Simulation();
        SimulationTheme theme = SimulationTheme.createModernTheme();
        TrafficCanvasView view = new TrafficCanvasView(length, lanes, cellSize, theme);
        TrafficSimulationController controller = new TrafficSimulationController(simulation, grid, view, cellSize);

        // --- STRUCTURATION DE L'INTERFACE DE SIMULATION (BorderPane) ---
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #34495E;");
        root.setCenter(view);

        // Barre d'outils inférieure pour peindre/gommer le terrain
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER);
        toolbar.setStyle("-fx-padding: 15px; -fx-background-color: #1A252F;");

        ToggleGroup toolGroup = new ToggleGroup();
        String[] tools = {"CAR", "ERASE", "ROAD", "GRASS", "WALL", "ENTRY", "EXIT"};

        for (String tool : tools) {
            ToggleButton btn = new ToggleButton(tool);
            btn.setToggleGroup(toolGroup);
            btn.setStyle("-fx-font-weight: bold; -fx-padding: 8px 15px;");
            if ("CAR".equals(tool)) {
                btn.setSelected(true);
            }
            btn.setOnAction(e -> controller.setCurrentTool(tool));
            toolbar.getChildren().add(btn);
        }

        Button btnPause = new Button("Pause / Play");
        btnPause.setStyle("-fx-base: #E67E22; -fx-text-fill: white;");
        btnPause.setOnAction(e -> controller.setPaused(!controller.isPaused()));

        Button btnStep = new Button("Tick (Step)");
        btnStep.setOnAction(e -> controller.step());

        Button btnMenu = new Button("Retour Menu");
        btnMenu.setStyle("-fx-base: #C0392B; -fx-text-fill: white;");
        btnMenu.setOnAction(e -> {
            controller.stop();
            showMainMenu();
        });

        toolbar.getChildren().addAll(btnPause, btnStep, btnMenu);
        root.setBottom(toolbar);

        Scene simScene = new Scene(root);
        primaryStage.setScene(simScene);
        primaryStage.setFullScreen(true); // Conserve le mode plein écran natif

        controller.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}