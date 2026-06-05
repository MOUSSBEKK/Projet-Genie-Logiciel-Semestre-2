package modele.statistics;

import modele.Grid;

public interface SimulationObserver {
    void onTickCompleted(int tick, Grid grid);
}
