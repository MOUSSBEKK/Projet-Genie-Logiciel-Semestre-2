package controler;

import javafx.animation.AnimationTimer;
import modele.CellType;
import modele.Grid;
import modele.Simulation;
import modele.rules.LooperRule;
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

    // Logical interval: 200 ms (5 frames par seconde pour la mise à jour logique)
    private final double updateIntervalNanos = 200_000_000;

    // --- ATTRIBUTES FOR LOOPER ---
    private int nextLooperId = 0;
    private boolean placingLooperPair = false;
    private int firstLooperX = -1;
    private int firstLooperY = -1;
    private boolean timePaused = false;

    // --- CONSTRUCTOR ---
    /**
     * Initialise le contrôleur, connecte le modèle et les vues, et configure la boucle de jeu.
     * Configure également le gestionnaire de statistiques avec ses différentes métriques.
     *
     * @param simulation Instance de la logique de simulation métier.
     * @param grid       Données de configuration de la carte (véhicules, décor).
     * @param view       Le canevas JavaFX pour le rendu graphique de la grille.
     * @param cellSize   La taille visuelle d'une cellule en pixels.
     */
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
     * Configure l'écouteur d'événements de clics de souris sur le canevas.
     * Convertit les pixels cliqués en coordonnées de grille et y applique l'outil sélectionné
     * par l'utilisateur (Placement de voiture, camion, bus, murs, etc.).
     */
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
                }  else if ("TRUCK".equals(currentTool)) {
                    // À implémenter dans Grid -> instancie un new Truck(pos, lane, 0)
                    grid.placeTruck(lane, pos, 0);
                } else if ("BUS".equals(currentTool)) {
                    // À implémenter dans Grid -> instancie un new Bus(pos, lane, 0)
                    grid.placeBus(lane, pos, 0);
                }

                // --- OUTILS DE DÉCOR ---
                else if ("ERASE".equals(currentTool)) {
                    // LA GOMME ABSOLUE : Enlève la voiture ET remet de l'asphalte
                    grid.removeCar(lane, pos);
                    if(grid.getCells()[lane][pos].getType()==modele.CellType.LOOPER && !this.placingLooperPair){
                        LooperRule loop = grid.getCells()[lane][pos].getLooper();
                        if(loop != null){
                            grid.getCells()[loop.getYotherLooper()][loop.getXotherLooper()].setType(modele.CellType.ROAD);    
                            grid.getCells()[loop.getYotherLooper()][loop.getXotherLooper()].setLooper(null);
                        }
                        grid.getCells()[lane][pos].setType(modele.CellType.ROAD);
                        grid.getCells()[lane][pos].setLooper(null);
                    }
                    else{ grid.getCells()[lane][pos].setType(modele.CellType.ROAD); }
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
                } else if ("LOOPER".equals(currentTool)) {
                    if(!placingLooperPair){
                        this.timePaused=isPaused();
                        setPaused(true);
                        this.placingLooperPair=true;
                        
                        this.firstLooperX = pos;
                        this.firstLooperY = lane;
                        
                        grid.getCells()[lane][pos].setType(modele.CellType.LOOPER);
                    }
                    else{
                        if(lane!=firstLooperY || pos!=firstLooperX){
                            grid.getCells()[lane][pos].setType(CellType.LOOPER);
                            
                            LooperRule l1 = new LooperRule();
                            l1.setIdentity(this.nextLooperId);
                            l1.setXotherLooper(pos);
                            l1.setYotherLooper(lane);
                            
                            grid.getCells()[firstLooperY][firstLooperX].setLooper(l1);

                            LooperRule l2 = new LooperRule();
                            l2.setIdentity(this.nextLooperId);
                            l2.setXotherLooper(firstLooperX);
                            l2.setYotherLooper(firstLooperY);
                            grid.getCells()[lane][pos].setLooper(l2);

                            placingLooperPair = false;
                            nextLooperId++;
                            firstLooperX = -1;
                            firstLooperY = -1;
                            setPaused(this.timePaused);


                        }
                    }
                    

                }

                // Redraw immediately if the game is paused so we can see our clicks
                if (isPaused()) {
                    view.render(grid, 1.0);
                }
            }
        });
    }

    public void setCurrentTool(String tool) {
        if(this.placingLooperPair && !"LOOPER".equals(tool)){
            return;
        }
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