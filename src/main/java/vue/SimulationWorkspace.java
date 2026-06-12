package vue;

import controler.TrafficSimulationController;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import modele.Grid;
import modele.Simulation;

public class SimulationWorkspace {

    public static Scene createScene(MainApp app, Grid grid, int length, int lanes) {
        double cellSize = 12.0;

        Simulation simulation = new Simulation();
        SimulationTheme theme = SimulationTheme.createModernTheme();
        TrafficCanvasView view = new TrafficCanvasView(length, lanes, cellSize, theme);
        TrafficSimulationController controller = new TrafficSimulationController(simulation, grid, view, cellSize);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #34495E;");

        // Configuration du Canvas et centrage
        ScrollPane canvasScrollPane = new ScrollPane();
        canvasScrollPane.setPannable(true);
        canvasScrollPane.setFitToWidth(true);
        canvasScrollPane.setFitToHeight(true);

        StackPane centerContainer = new StackPane(view);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setStyle("-fx-background-color: #34495E;");

        canvasScrollPane.setContent(centerContainer);
        canvasScrollPane.setStyle("-fx-background: #34495E; -fx-background-color: #34495E; -fx-viewport-background: #34495E; -fx-border-color: transparent;");

        root.setCenter(canvasScrollPane);

        // Panneau des statistiques (Droite)
        root.setRight(controller.getStatsView());
        controller.getStatsView().setPrefWidth(400);

        // Barre d'outils (Bas) avec les callbacks du routeur (MainApp)
        SimulationToolbar toolbar = new SimulationToolbar(
                controller,
                simulation,
                grid,
                () -> { controller.stop(); app.showMainMenu(); },
                () -> { controller.setPaused(true); GridGeometryHandler.handleResizePrompt(app, controller, grid); }
        );
        root.setBottom(toolbar);

        controller.start();
        return new Scene(root);
    }
}