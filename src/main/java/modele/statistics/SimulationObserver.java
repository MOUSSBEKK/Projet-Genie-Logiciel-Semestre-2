package modele.statistics;

import modele.Grid;

/**
 * Interface for observing the execution of the simulation.
 * It is an integral part of the Observer design pattern to decouple the model (Simulation)
 * from statistics and other treatments occurring after each tick.
 */
public interface SimulationObserver {
    
    /**
     * Callback method automatically called at the end of each time step.
     *
     * @param tick The number of the current turn (or cycle) that just completed.
     * @param grid The consolidated state of the grid at this specific time.
     */
    void onTickCompleted(int tick, Grid grid);
}