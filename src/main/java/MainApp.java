import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import modele.Grid;
import modele.Simulation;
import vue.SimulationTheme;
import vue.TrafficCanvasView;
import controler.TrafficSimulationController;

import java.util.Random;

public class MainApp extends Application {

    private final SimulationTheme theme = SimulationTheme.createModernTheme();
    private final double cellSize = 16.0;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Traffic Control Center & Analytics");

        Simulation simHighway = new Simulation();
        Simulation simRingRoad = new Simulation();
        Simulation simLocalRoad = new Simulation();

        // --- ROAD 1: Highway (Light Traffic) ---
        Grid gridHighway = new Grid(90, 3);
        populateRandomTraffic(gridHighway, 0.08, 5);
        TrafficCanvasView viewHighway = new TrafficCanvasView(90, 3, cellSize, theme);
        viewHighway.setCursor(Cursor.CROSSHAIR); // Curseur cible par défaut
        TrafficSimulationController ctrlHighway = new TrafficSimulationController(simHighway, gridHighway, viewHighway, cellSize);

        // --- ROAD 2: Ring Road (Heavy Traffic) ---
        Grid gridRingRoad = new Grid(90, 4);
        populateRandomTraffic(gridRingRoad, 0.18, 5);
        TrafficCanvasView viewRingRoad = new TrafficCanvasView(90, 4, cellSize, theme);
        viewRingRoad.setCursor(Cursor.CROSSHAIR); // Curseur cible par défaut
        TrafficSimulationController ctrlRingRoad = new TrafficSimulationController(simRingRoad, gridRingRoad, viewRingRoad, cellSize);

        // --- ROAD 3: Local Road (Single Lane) ---
        Grid gridLocalRoad = new Grid(90, 1);
        populateRandomTraffic(gridLocalRoad, 0.05, 4);
        TrafficCanvasView viewLocalRoad = new TrafficCanvasView(90, 1, cellSize, theme);
        viewLocalRoad.setCursor(Cursor.CROSSHAIR); // Curseur cible par défaut
        TrafficSimulationController ctrlLocalRoad = new TrafficSimulationController(simLocalRoad, gridLocalRoad, viewLocalRoad, cellSize);

        // --- LEFT LAYOUT: Simulation and roads ---
        VBox leftLayout = new VBox(20);
        leftLayout.setAlignment(Pos.CENTER);
        leftLayout.setPadding(new Insets(30, 30, 10, 30));
        leftLayout.setBackground(new Background(new BackgroundFill(Color.web("#1A252F"), null, null)));

        leftLayout.getChildren().addAll(
                createTitle("Highway A15 (Free Flow)"), viewHighway,
                createTitle("Ring Road (Heavy Traffic)"), viewRingRoad,
                createTitle("Country Road"), viewLocalRoad
        );

        // --- RIGHT LAYOUT: Analytics ---
        TabPane statsTabPane = new TabPane();
        statsTabPane.setPrefWidth(450);
        statsTabPane.setStyle("-fx-background-color: #2C3E50; -fx-border-color: #34495E; -fx-border-width: 0 0 0 2;");

        statsTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Onglet 1 : Highway
        Tab tabHighway = new Tab("Highway", ctrlHighway.getStatsView());

        // Onglet 2 : Ring Road
        Tab tabRingRoad = new Tab("Ring Road", ctrlRingRoad.getStatsView());

        // Onglet 3 : Country Road
        Tab tabLocalRoad = new Tab("Country Road", ctrlLocalRoad.getStatsView());

        statsTabPane.getTabs().addAll(tabHighway, tabRingRoad, tabLocalRoad);

        // --- DASHBOARD: CONTROLS ---
        HBox dashboard = new HBox(15);
        dashboard.setAlignment(Pos.CENTER);
        dashboard.setPadding(new Insets(20));
        dashboard.setStyle("-fx-background-color: #2C3E50; -fx-border-color: #34495E; -fx-border-width: 2 0 0 0;");

        // Play/Pause Button
        Button btnPlayPause = new Button("⏸ Pause");
        btnPlayPause.setCursor(Cursor.HAND);
        btnPlayPause.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 8 15;");

        // Step Button
        Button btnStep = new Button("⏭ Step by step");
        btnStep.setCursor(Cursor.HAND);
        btnStep.setDisable(true);
        btnStep.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 8 15;");

        // --- NEW SANDBOX TOOLS ---
        Button btnToolCar = new Button("Place Car");
        btnToolCar.setCursor(Cursor.HAND);
        btnToolCar.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-border-color: white; -fx-border-width: 2;");

        Button btnToolEraser = new Button("Eraser");
        btnToolEraser.setCursor(Cursor.HAND);
        btnToolEraser.setStyle("-fx-background-color: #7F8C8D; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5;");

        // Tool Logic - Voiture
        btnToolCar.setOnAction(e -> {
            ctrlHighway.setCurrentTool("CAR");
            ctrlRingRoad.setCurrentTool("CAR");
            ctrlLocalRoad.setCurrentTool("CAR");

            // Changement des curseurs pour le placement
            viewHighway.setCursor(Cursor.CROSSHAIR);
            viewRingRoad.setCursor(Cursor.CROSSHAIR);
            viewLocalRoad.setCursor(Cursor.CROSSHAIR);

            btnToolCar.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-border-color: white; -fx-border-width: 2;");
            btnToolEraser.setStyle("-fx-background-color: #7F8C8D; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-border-width: 0;");
        });

        // Tool Logic - Gomme
        btnToolEraser.setOnAction(e -> {
            ctrlHighway.setCurrentTool("ERASE");
            ctrlRingRoad.setCurrentTool("ERASE");
            ctrlLocalRoad.setCurrentTool("ERASE");

            // Changement des curseurs pour la gomme
            viewHighway.setCursor(Cursor.OPEN_HAND);
            viewRingRoad.setCursor(Cursor.OPEN_HAND);
            viewLocalRoad.setCursor(Cursor.OPEN_HAND);

            btnToolEraser.setStyle("-fx-background-color: #2C3E50; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-border-color: white; -fx-border-width: 2;");
            btnToolCar.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-border-width: 0;");
        });

        // Play/Pause Logic
        btnPlayPause.setOnAction(e -> {
            boolean newState = !ctrlHighway.isPaused();

            ctrlHighway.setPaused(newState);
            ctrlRingRoad.setPaused(newState);
            ctrlLocalRoad.setPaused(newState);

            if (newState) {
                btnPlayPause.setText("▶ Resume");
                btnPlayPause.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 8 15;");
                btnStep.setDisable(false);
                btnStep.setStyle("-fx-background-color: #F39C12; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 8 15;");
            } else {
                btnPlayPause.setText("⏸ Pause");
                btnPlayPause.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 8 15;");
                btnStep.setDisable(true);
                btnStep.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 5; -fx-padding: 8 15;");
            }
        });

        // Step Button Logic
        btnStep.setOnAction(e -> {
            ctrlHighway.step();
            ctrlRingRoad.step();
            ctrlLocalRoad.step();
        });

        Label sliderLabel = new Label("  |  Unexpected braking probability:");
        sliderLabel.setTextFill(Color.WHITE);
        sliderLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        Slider probaSlider = new Slider(0.0, 0.8, 0.2);
        probaSlider.setShowTickLabels(true);
        probaSlider.setShowTickMarks(true);
        probaSlider.setMajorTickUnit(0.2);
        probaSlider.setPrefWidth(250);

        probaSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            double newProba = newValue.doubleValue();
            simHighway.setProbabiliteFreinage(newProba);
            simRingRoad.setProbabiliteFreinage(newProba);
            simLocalRoad.setProbabiliteFreinage(newProba);
        });

        // Ajout de tous les boutons au dashboard
        dashboard.getChildren().addAll(btnPlayPause, btnStep, btnToolCar, btnToolEraser, sliderLabel, probaSlider);
        leftLayout.getChildren().add(dashboard);

        // --- MASTER CONTAINER ---
        HBox masterLayout = new HBox();
        masterLayout.getChildren().addAll(leftLayout, statsTabPane);

        // Start simulations
        ctrlHighway.start();
        ctrlRingRoad.start();
        ctrlLocalRoad.start();

        Scene scene = new Scene(masterLayout, (90 * cellSize) + 100 + 450, 750);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private Label createTitle(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.web("#ECF0F1"));
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        return label;
    }

    private void populateRandomTraffic(Grid grid, double density, int maxSpeed) {
        Random rand = new Random();
        for (int lane = 0; lane < grid.getCells().length; lane++) {
            for (int pos = 0; pos < grid.getLength(); pos++) {
                if (rand.nextDouble() < density) {
                    grid.placeCar(lane, pos, rand.nextInt(maxSpeed + 1));
                }
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}