package controler;

import javafx.animation.AnimationTimer;

import modele.Grid;
import modele.Simulation;
import modele.statistics.AverageSpeedMetric;
import modele.statistics.DensityMetric;
import modele.statistics.StatisticsManager;

import vue.TrafficCanvasView;
import vue.TrafficStatsView;

public class TrafficSimulationController {
    private final Simulation simulation;
    private final Grid grid;
    private final TrafficCanvasView view;
    private AnimationTimer gameLoop;
    private long lastUpdate = 0;

    private boolean isPaused = false;

    private final StatisticsManager statsManager;
    private TrafficStatsView statsView;

    // --- NEW ATTRIBUTES FOR THE EDITOR ---
    private final double cellSize;
    private String currentTool = "CAR"; // Default tool

    // Logical interval: 200 ms
    private final double updateIntervalNanos = 200_000_000;

    // --- CONSTRUCTOR ---
    public TrafficSimulationController(Simulation simulation, Grid grid, TrafficCanvasView view, double cellSize) {
        this.simulation = simulation;
        this.grid = grid;
        this.view = view;
        this.cellSize = cellSize;

        this.statsManager = new StatisticsManager();

        // Register all desired metrics
        this.statsManager.registerMetric(new AverageSpeedMetric());
        this.statsManager.registerMetric(new DensityMetric());

        this.simulation.addObserver(this.statsManager);

        this.statsView = new TrafficStatsView(this.statsManager);

        initLoop();
        initMouseInteraction();
    }

    // --- LA MÉTHODE MISE À JOUR POUR LES CLICS SOURIS ---
    private void initMouseInteraction() {
        this.view.setOnMouseClicked(event -> {
            // Convert pixels to grid coordinates
            int pos = (int) (event.getX() / cellSize);
            int lane = (int) (event.getY() / cellSize);

            // Check if the click is within the grid boundaries
            if (lane >= 0 && lane < grid.getCells().length && pos >= 0 && pos < grid.getLength()) {

                // ⭐ NOUVEAU : Gestion du polymorphisme des véhicules ⭐
                if ("CAR".equals(currentTool)) {
                    // Attention: dans Grid, placeCar devra maintenant faire un "new Car(pos, lane, 0)"
                    grid.placeCar(lane, pos, 0);
                } /* TODO : Complete truck and bus
                else if ("TRUCK".equals(currentTool)) {
                    // À implémenter dans Grid -> instancie un new Truck(pos, lane, 0)
                    grid.placeTruck(lane, pos, 0);
                } else if ("BUS".equals(currentTool)) {
                    // À implémenter dans Grid -> instancie un new Bus(pos, lane, 0)
                    grid.placeBus(lane, pos, 0);
                }*/

                // --- OUTILS DE DÉCOR ---
                else if ("ERASE".equals(currentTool)) {
                    // LA GOMME ABSOLUE : Enlève la voiture ET remet de l'asphalte
                    grid.removeCar(lane, pos);
                    grid.getCells()[lane][pos].setType(modele.CellType.ROAD);
                } else if ("ROAD".equals(currentTool)) {
                    grid.getCells()[lane][pos].setType(modele.CellType.ROAD);
                } else if ("GRASS".equals(currentTool)) {
                    grid.getCells()[lane][pos].setType(modele.CellType.GRASS);
                } else if ("WALL".equals(currentTool)) {
                    grid.getCells()[lane][pos].setType(modele.CellType.WALL);
                } else if ("ENTRY".equals(currentTool)) {
                    grid.getCells()[lane][pos].setType(modele.CellType.ENTRY);
                } else if ("EXIT".equals(currentTool)) {
                    grid.getCells()[lane][pos].setType(modele.CellType.EXIT);
                }

                // Redraw immediately if the game is paused so we can see our clicks
                if (isPaused()) {
                    view.render(grid, 1.0);
                }
            }
        });
    }

    public void setCurrentTool(String tool) {
        this.currentTool = tool;
    }

    // --- PREVIOUS METHODS (Unchanged) ---
    private void initLoop() {
        this.gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }

                if (!isPaused) {
                    if (now - lastUpdate >= updateIntervalNanos) {
                        simulation.update(grid);
                        // update graphics
                        statsView.updateRealTime(simulation.getCurrentTick(), statsManager);
                        lastUpdate = now;
                    }

                    double progress = (now - lastUpdate) / updateIntervalNanos;
                    if (progress > 1.0) progress = 1.0;
                    view.render(grid, progress);
                }
            }
        };
    }

    public void start() { gameLoop.start(); }
    public void stop() { gameLoop.stop(); }

    public boolean isPaused() {
        return isPaused;
    }

    public void setPaused(boolean paused) {
        this.isPaused = paused;
        if (paused) {
            view.render(grid, 1.0);
        } else {
            lastUpdate = 0;
        }
    }

    public void step() {
        if (isPaused) {
            simulation.update(grid);
            statsView.updateRealTime(simulation.getCurrentTick(), statsManager);
            view.render(grid, 1.0);
        }
    }

    public TrafficStatsView getStatsView() {
        return statsView;
    }

    public StatisticsManager getStatsManager() {
        return statsManager;
    }
}