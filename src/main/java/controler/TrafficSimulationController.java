package controler;

import javafx.animation.AnimationTimer;

import modele.Grid;
import modele.Simulation;
import modele.statistics.*;

import vue.TrafficCanvasView;
import vue.TrafficStatsView;

/**
 * Contrôleur principal de l'application de simulation de trafic.
 * Fait le lien entre le Modèle (Simulation, Grid) et la Vue (TrafficCanvasView, TrafficStatsView).
 * Il gère la boucle de jeu (AnimationTimer JavaFX), l'état du jeu (Pause/Resume)
 * et les interactions utilisateur via la souris (Éditeur de carte/véhicules).
 */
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

    // Variables pour le mode "Pinceau" afin d'éviter de spammer la même case
    private int lastPaintedLane = -1;
    private int lastPaintedPos = -1;

    // Logical interval: 200 ms (5 frames par seconde pour la mise à jour logique)
    private double updateIntervalNanos = 200_000_000;

    // --- CONSTRUCTOR ---
    public TrafficSimulationController(Simulation simulation, Grid grid, TrafficCanvasView view, double cellSize) {
        this.simulation = simulation;
        this.grid = grid;
        this.view = view;
        this.cellSize = cellSize;

        this.statsManager = new StatisticsManager();
        StatisticsConfigurator.configure(this.statsManager);
        this.simulation.addObserver(this.statsManager);
        this.statsView = new TrafficStatsView(this.statsManager);

        initLoop();
        initMouseInteraction();
    }

    /**
     * Configure l'écouteur d'événements de la souris.
     * Utilise Pressed et Dragged pour créer un effet "Pinceau".
     */
    private void initMouseInteraction() {
        // 1. Quand on clique (le premier contact)
        this.view.setOnMousePressed(event -> {
            // On réinitialise les coordonnées de sécurité pour forcer l'action
            lastPaintedLane = -1;
            lastPaintedPos = -1;
            applyTool(event.getX(), event.getY());
        });

        // 2. Quand on maintient le clic et qu'on bouge la souris (le mode pinceau)
        this.view.setOnMouseDragged(event -> {
            applyTool(event.getX(), event.getY());
        });
    }

    /**
     * Applique l'outil sélectionné aux coordonnées X et Y données.
     */
    private void applyTool(double x, double y) {
        // Convertir les pixels en coordonnées de grille
        int pos = (int) (x / cellSize);
        int lane = (int) (y / cellSize);

        // Sécurité mode pinceau : si on est toujours sur la même case, on annule pour ne pas la surcharger
        if (lane == lastPaintedLane && pos == lastPaintedPos) {
            return;
        }

        // Vérifier si le clic est bien dans les limites de la grille
        if (lane >= 0 && lane < grid.getCells().length && pos >= 0 && pos < grid.getLength()) {

            // On enregistre cette case comme étant la dernière modifiée
            lastPaintedLane = lane;
            lastPaintedPos = pos;

            modele.CellType typeCellule = grid.getCells()[lane][pos].getType();

            // ⭐ GESTION DES VÉHICULES (CAR, TRUCK, BUS) ⭐
            if ("CAR".equals(currentTool) || "TRUCK".equals(currentTool) || "BUS".equals(currentTool)) {

                // On vérifie que la cellule est bien une route
                if (typeCellule == modele.CellType.ROAD) {
                    if ("CAR".equals(currentTool)) {
                        grid.placeCar(lane, pos, 0);
                    } else if ("TRUCK".equals(currentTool)) {
                        grid.placeTruck(lane, pos, 0);
                    } else if ("BUS".equals(currentTool)) {
                        grid.placeBus(lane, pos, 0);
                    }
                }
            }

            // --- OUTILS DE DÉCOR ---
            else if ("ERASE".equals(currentTool)) {
                grid.removeCar(lane, pos);
                grid.getCells()[lane][pos].setType(modele.CellType.ROAD);
            } else if ("ROAD".equals(currentTool)) {
                grid.getCells()[lane][pos].setType(modele.CellType.ROAD);
            } else if ("GRASS".equals(currentTool)) {
                grid.removeCar(lane, pos);
                grid.getCells()[lane][pos].setType(modele.CellType.GRASS);
            } else if ("WALL".equals(currentTool)) {
                grid.removeCar(lane, pos);
                grid.getCells()[lane][pos].setType(modele.CellType.WALL);
            } else if ("ENTRY".equals(currentTool)) {
                grid.getCells()[lane][pos].setType(modele.CellType.ENTRY);
            } else if ("EXIT".equals(currentTool)) {
                grid.getCells()[lane][pos].setType(modele.CellType.EXIT);
            }

            // ⭐ GÉNÉRATEURS SPÉCIFIQUES ⭐
            else if ("ENTRY_AGRESSIVE".equals(currentTool)) {
                grid.getCells()[lane][pos].setType(modele.CellType.ENTRY_AGRESSIVE);
            } else if ("ENTRY_CALM".equals(currentTool)) {
                grid.getCells()[lane][pos].setType(modele.CellType.ENTRY_CALM);
            } else if ("ENTRY_PANICKED".equals(currentTool)) {
                grid.getCells()[lane][pos].setType(modele.CellType.ENTRY_PANICKED);
            } else if ("ENTRY_CRAZY".equals(currentTool)) {
                grid.getCells()[lane][pos].setType(modele.CellType.ENTRY_CRAZY);
            }

            // Redessiner immédiatement si le jeu est en pause
            if (isPaused()) {
                view.render(grid, 1.0);
            }
        }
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

    /**
     * Adjusts the simulation speed by modifying the time between each tick.
     * @param fps The desired number of frames (ticks) per second.
     */
    public void setSpeedFPS(double fps) {
        // 1 second = 1,000,000,000 nanoseconds
        this.updateIntervalNanos = 1_000_000_000.0 / fps;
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