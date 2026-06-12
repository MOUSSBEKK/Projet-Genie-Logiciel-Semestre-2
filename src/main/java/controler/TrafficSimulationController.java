package controler;

import modele.Grid;
import modele.Simulation;
import modele.statistics.*;
import vue.TrafficCanvasView;
import vue.TrafficStatsView;

/**
 * Primary Controller and architectural Orchestrator mapping the MVC components.
 * <p>
 * This class acts as a central hub (Facade) that initializes the statistics pipeline,
 * boots up the rendering loop, and routes user input events from the View to the specific
 * subsystem handlers (like the {@link GridEditor} or {@link SimulationLoop}) without
 * containing complex business logic itself.
 * </p>
 * * @author YourName
 * @version 2.0
 */
public class TrafficSimulationController {
    private final Grid grid;
    private final TrafficCanvasView view;

    private final StatisticsManager statsManager;
    private final TrafficStatsView statsView;

    private final GridEditor editor;
    private final SimulationLoop loop;

    /**
     * Constructs and wires all vital subsystems necessary for the simulation environment.
     *
     * @param simulation the core business model handling traffic logic
     * @param grid       the target matrix grid holding infrastructure and layout
     * @param view       the graphical canvas receiving drawing commands
     * @param cellSize   the pixel scale dimension of a single grid cell
     */
    public TrafficSimulationController(Simulation simulation, Grid grid, TrafficCanvasView view, double cellSize) {
        this.grid = grid;
        this.view = view;

        // 1. Initialize statistics and telemetry data pipeline
        this.statsManager = new StatisticsManager();
        StatisticsConfigurator.configure(this.statsManager);
        simulation.addObserver(this.statsManager); // Subscribe the manager to logical ticks
        this.statsView = new TrafficStatsView(this.statsManager);

        // 2. Initialize logical subsystems (SRP isolated classes)
        this.editor = new GridEditor(grid, cellSize);
        this.loop = new SimulationLoop(simulation, grid, view, statsView, statsManager);

        // 3. Bind UI event listeners
        initMouseInteraction();
    }

    /**
     * Attaches mouse event listeners to the canvas view and delegates the payload
     * coordinates to the editor utility.
     */
    private void initMouseInteraction() {
        // Triggered upon the initial click contact
        view.setOnMousePressed(event -> {
            editor.resetBrushSafety(); // Reset redundant-paint guards
            applyToolAndRender(event.getX(), event.getY());
        });

        // Triggered continuously while the mouse is dragged across the canvas
        view.setOnMouseDragged(event -> {
            applyToolAndRender(event.getX(), event.getY());
        });
    }

    /**
     * Wraps the editor application logic and ensures the canvas updates if
     * modifications occur while the game loop is frozen.
     *
     * @param x the raw horizontal pixel coordinate
     * @param y the raw vertical pixel coordinate
     */
    private void applyToolAndRender(double x, double y) {
        boolean gridChanged = editor.applyTool(x, y);

        // If the board mutated and the time loop is paused, force an immediate visual update
        if (gridChanged && loop.isPaused()) {
            view.render(grid, 1.0);
        }
    }

    // ==========================================================
    // --- DELEGATION & PASS-THROUGH METHODS ---
    // ==========================================================

    /** Translates the tool selection request to the underlying GridEditor. */
    public void setCurrentTool(String tool) { editor.setCurrentTool(tool); }

    /** Starts the continuous game engine loop. */
    public void start() { loop.start(); }

    /** Stops the continuous game engine loop. */
    public void stop() { loop.stop(); }

    /** Prompts the engine to process exactly one logic tick. */
    public void step() { loop.step(); }

    /** @return true if the engine loop is halted */
    public boolean isPaused() { return loop.isPaused(); }

    /** @param paused state requested (true for halt, false for resume) */
    public void setPaused(boolean paused) { loop.setPaused(paused); }

    /** @param fps the target processing speed framerate */
    public void setSpeedFPS(double fps) { loop.setSpeedFPS(fps); }

    /** @return the initialized user interface side-panel containing telemetry graphics */
    public TrafficStatsView getStatsView() { return statsView; }

    /** @return the backend telemetry accumulator */
    public StatisticsManager getStatsManager() { return statsManager; }
}