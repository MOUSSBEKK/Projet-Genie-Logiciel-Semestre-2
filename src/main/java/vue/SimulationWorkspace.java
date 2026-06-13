package vue;

import app.MainApp;
import controler.GridGeometryController;
import controler.PersistenceController;
import controler.TrafficSimulationController;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import modele.Grid;
import modele.Simulation;

/**
 * An orchestrator and structural assembly factory class responsible for generating
 * the simulation stage's workspace environment view.
 * <p>
 * This class instantiates the required MVC components, arranges the layout blocks
 * (Canvas centerpiece, Right-side telemetry stats, and Bottom utility toolbar),
 * injects the lifecycle control handlers, and wraps them inside a clean JavaFX {@link Scene}.
 * </p>
 */
public class SimulationWorkspace {

    /**
     * Instantiates the core simulation runtime dependencies and builds the structured
     * user interface layout hierarchy for the active workspace stage.
     *
     * @param app                 the main application routing instance managing window stage transitions
     * @param gridGeometryController the active controller managing structural grid lifecycle actions
     * @param grid                the core grid database tracking road lanes and vehicle coordinates
     * @param length              the horizontal cell quantity representing road width
     * @param lanes               the vertical level quantity representing lane capacity counts
     * @return a fully populated, configured, and running active workspace {@link Scene}
     */
    public static Scene createScene(MainApp app, GridGeometryController gridGeometryController, Grid grid, int length, int lanes) {
        // Geometric cell rendering dimension scale factor
        double cellSize = 12.0;

        // --- CORE RUNTIME INITIALIZATION (MVC Assembly) ---
        Simulation simulation = new Simulation();
        SimulationTheme theme = SimulationTheme.createModernTheme();
        TrafficCanvasView view = new TrafficCanvasView(length, lanes, cellSize, theme);
        TrafficSimulationController controller = new TrafficSimulationController(simulation, grid, view, cellSize);

        // --- INFRASTRUCTURE SERVICES SETUP ---
        PersistenceDialogService dialogueService = new PersistenceDialogService();
        PersistenceController persistenceController = new PersistenceController(app, dialogueService);

        // Core layout border wrapper node
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #34495E;");

        // --- GRID CANVAS VIEW & SCROLLPANE ARCHITECTURE (Center Zone) ---
        ScrollPane canvasScrollPane = new ScrollPane();
        canvasScrollPane.setPannable(true); // Allow structural panning drag actions via cursor click
        canvasScrollPane.setFitToWidth(true);
        canvasScrollPane.setFitToHeight(true);

        // Center container stack pane wrapping the drawing board viewport canvas
        StackPane centerContainer = new StackPane(view);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setStyle("-fx-background-color: #34495E;");

        // Apply specialized structural style rules to clean native scroll pane visibility
        canvasScrollPane.setContent(centerContainer);
        canvasScrollPane.setStyle(
                "-fx-background: #34495E;" +
                        "-fx-background-color: #34495E;" +
                        "-fx-viewport-background: #34495E;" +
                        "-fx-border-color: transparent;"
        );



        canvasScrollPane.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, event -> {

            // Si vous voulez obliger l'utilisateur à maintenir CTRL pour zoomer (décommentez la ligne du if)
            // if (event.isControlDown()) {

            double zoomFactor = 1.1; // Facteur d'intensité du zoom (10% par cran)
            double currentScale = view.getScaleX();

            if (event.getDeltaY() > 0) {
                // Molette vers le haut = Zoom avant
                view.setScaleX(currentScale * zoomFactor);
                view.setScaleY(currentScale * zoomFactor);
            } else if (event.getDeltaY() < 0) {
                // Molette vers le bas = Zoom arrière
                double newScale = currentScale / zoomFactor;
                if (newScale > 0.1) { // Limite pour ne pas devenir minuscule/invisible
                    view.setScaleX(newScale);
                    view.setScaleY(newScale);
                }
            }

            // Très important : empêche le ScrollPane d'utiliser la molette pour défiler la page de haut en bas
            event.consume();

            // }
        });



        root.setCenter(canvasScrollPane);

        // --- TELEMETRY GRAPHICS & DATA SUMMARY (Right Zone) ---
        root.setRight(controller.getStatsView());
        controller.getStatsView().setPrefWidth(400);

        // --- CONTROL OPERATIONS PANEL TOOLBAR (Bottom Zone) ---
        SimulationToolbar toolbar = new SimulationToolbar(
                controller,
                persistenceController,
                simulation,
                grid,
                () -> {
                    controller.stop();
                    app.showMainMenu();
                },
                () -> {
                    controller.setPaused(true);

                    gridGeometryController.requestAndResizeGrid(controller, grid);
                }
        );
        root.setBottom(toolbar);

        // Launch background core controller application scheduler threads
        controller.start();

        return new Scene(root);
    }
}