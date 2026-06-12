package controler;

import javafx.animation.AnimationTimer;
import modele.Grid;
import modele.Simulation;
import modele.statistics.StatisticsManager;
import vue.TrafficCanvasView;
import vue.TrafficStatsView;

/**
 * Service class responsible for managing the background JavaFX AnimationTimer lifecycle.
 * Handles the calculation of frames-per-second (FPS), triggering logical simulation ticks,
 * pushing rendering updates, and managing pause/play states.
 * * @author YourName
 * @version 1.0
 */
public class SimulationLoop {
    private final Simulation simulation;
    private final Grid grid;
    private final TrafficCanvasView view;
    private final TrafficStatsView statsView;
    private final StatisticsManager statsManager;

    private AnimationTimer gameLoop;
    private long lastUpdate = 0;
    private boolean isPaused = false;

    // Interval delta threshold required to trigger a new logical update (Default: 5 FPS)
    private double updateIntervalNanos = 200_000_000;

    /**
     * Constructs the continuous rendering and logic loop.
     *
     * @param simulation   the core traffic model engine
     * @param grid         the spatial matrix containing cells and vehicles
     * @param view         the graphical rendering canvas
     * @param statsView    the sidebar UI displaying real-time graphs
     * @param statsManager the backend data accumulator for telemetry
     */
    public SimulationLoop(Simulation simulation, Grid grid, TrafficCanvasView view,
                          TrafficStatsView statsView, StatisticsManager statsManager) {
        this.simulation = simulation;
        this.grid = grid;
        this.view = view;
        this.statsView = statsView;
        this.statsManager = statsManager;

        initLoop();
    }

    /**
     * Initializes the underlying JavaFX AnimationTimer with synchronized logic and render paths.
     */
    private void initLoop() {
        this.gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // First frame initialization setup
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                if (!isPaused) {
                    // Check if enough time has passed to trigger the next logical tick
                    if (now - lastUpdate >= updateIntervalNanos) {
                        simulation.update(grid);
                        statsView.updateRealTime(simulation.getCurrentTick(), statsManager);
                        lastUpdate = now;
                    }

                    // Calculate sub-tick fractional progress for smooth animations
                    double progress = (now - lastUpdate) / updateIntervalNanos;
                    if (progress > 1.0) progress = 1.0; // Clamp value to prevent overshooting

                    // Push rendering sequence to the canvas
                    view.render(grid, progress);
                }
            }
        };
    }

    /** Starts the underlying thread timer. */
    public void start() { gameLoop.start(); }

    /** Stops the underlying thread timer. */
    public void stop() { gameLoop.stop(); }

    /**
     * Adjusts the speed of the simulation by redefining the nanosecond gap between updates.
     *
     * @param fps the target logical frames per second
     */
    public void setSpeedFPS(double fps) {
        // 1 second equals 1,000,000,000 nanoseconds
        this.updateIntervalNanos = 1_000_000_000.0 / fps;
    }

    /**
     * @return true if the engine is currently halted; otherwise false
     */
    public boolean isPaused() { return isPaused; }

    /**
     * Toggles the active execution state of the engine loop.
     *
     * @param paused boolean flag requesting halt (true) or playback (false)
     */
    public void setPaused(boolean paused) {
        this.isPaused = paused;
        if (paused) {
            // Force a clean static render snapshot when freezing the timeline
            view.render(grid, 1.0);
        } else {
            // Reset the delta timer upon resuming to prevent massive time jumps
            lastUpdate = 0;
        }
    }

    /**
     * Manually advances the simulation logic by a single tick while paused.
     */
    public void step() {
        if (isPaused) {
            simulation.update(grid);
            statsView.updateRealTime(simulation.getCurrentTick(), statsManager);
            view.render(grid, 1.0);
        }
    }
}