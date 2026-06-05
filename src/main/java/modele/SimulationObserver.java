package modele;

public interface SimulationObserver {
    void onTickCompleted(int tick, Grid grid);
}
