import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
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

    // Le thème est partagé par toutes les routes
    private final SimulationTheme theme = SimulationTheme.createModernTheme();
    private final double cellSize = 16.0;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Centre de Contrôle du Trafic Routier");

        // --- ROUTE 1 : L'Autoroute Fluide (3 voies) ---
        Grid gridAutoroute = new Grid(90, 3);
        populateRandomTraffic(gridAutoroute, 0.15, 5); // 15% de densité, vitesse max 5
        TrafficCanvasView viewAutoroute = new TrafficCanvasView(90, 3, cellSize, theme);
        TrafficSimulationController ctrlAutoroute = new TrafficSimulationController(new Simulation(), gridAutoroute, viewAutoroute);

        // --- ROUTE 2 : Le Périphérique Bouchonné (4 voies) ---
        Grid gridPeriph = new Grid(90, 4);
        populateRandomTraffic(gridPeriph, 0.60, 2); // 60% de densité (bouchon !), vitesse max 2
        TrafficCanvasView viewPeriph = new TrafficCanvasView(90, 4, cellSize, theme);
        TrafficSimulationController ctrlPeriph = new TrafficSimulationController(new Simulation(), gridPeriph, viewPeriph);

        // --- ROUTE 3 : La Route Départementale (1 voie) ---
        Grid gridCampagne = new Grid(90, 1);
        populateRandomTraffic(gridCampagne, 0.05, 4); // 5% de densité, vitesse max 4
        TrafficCanvasView viewCampagne = new TrafficCanvasView(90, 1, cellSize, theme);
        TrafficSimulationController ctrlCampagne = new TrafficSimulationController(new Simulation(), gridCampagne, viewCampagne);

        // --- CONSTRUCTION DE L'INTERFACE (VBox empile les éléments verticalement) ---
        VBox root = new VBox(20); // 20 pixels d'espace entre chaque élément
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setBackground(new Background(new BackgroundFill(Color.web("#1A252F"), null, null)));

        // Ajout des titres et des Canvas dans la vue principale
        root.getChildren().addAll(
                createTitle("Autoroute A15 (Fluide)"), viewAutoroute,
                createTitle("Périphérique (Fort Trafic)"), viewPeriph,
                createTitle("Route Départementale"), viewCampagne
        );

        // Lancement de tous les contrôleurs d'animation en parallèle !
        ctrlAutoroute.start();
        ctrlPeriph.start();
        ctrlCampagne.start();

        // Affichage de la fenêtre
        Scene scene = new Scene(root, (90 * cellSize) + 100, 550);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    /**
     * Méthode utilitaire pour générer des étiquettes (titres) modernes.
     */
    private Label createTitle(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.web("#ECF0F1"));
        label.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        return label;
    }

    /**
     * Méthode magique pour remplir une route aléatoirement.
     * @param density Probabilité d'apparition d'une voiture sur une case (ex: 0.2 = 20%)
     * @param maxSpeed Vitesse initiale attribuée aux voitures
     */
    private void populateRandomTraffic(Grid grid, double density, int maxSpeed) {
        Random rand = new Random();
        for (int lane = 0; lane < grid.getCells().length; lane++) {
            for (int pos = 0; pos < grid.getLength(); pos++) {
                if (rand.nextDouble() < density) {
                    // On attribue une vitesse aléatoire entre 0 et la vitesse max souhaitée
                    grid.placeCar(lane, pos, rand.nextInt(maxSpeed + 1));
                }
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}