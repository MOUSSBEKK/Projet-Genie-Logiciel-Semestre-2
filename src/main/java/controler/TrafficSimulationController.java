package controler;

import javafx.animation.AnimationTimer;
import modele.Grid;
import modele.Simulation;
import vue.TrafficCanvasView;

public class TrafficSimulationController {
    private final Simulation simulation;
    private final Grid grid;
    private final TrafficCanvasView view;
    private AnimationTimer gameLoop;
    private long lastUpdate = 0;

    // Intervalle entre chaque "tick" de l'automate (ici 200 ms = 5 FPS)
    private final double updateIntervalNanos = 200_000_000;

    public TrafficSimulationController(Simulation simulation, Grid grid, TrafficCanvasView view) {
        this.simulation = simulation;
        this.grid = grid;
        this.view = view;
        initLoop();
    }

    private void initLoop() {
        this.gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastUpdate >= updateIntervalNanos) {
                    // 1. Calculer le nouvel état de la grille métier
                    simulation.update(grid);

                    // 2. Ordonner à la vue de se redessiner
                    view.render(grid);

                    lastUpdate = now;
                }
            }
        };
    }

    public void start() { gameLoop.start(); }
    public void stop() { gameLoop.stop(); }
}