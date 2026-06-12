package modele.statistics;

import modele.Vehicle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Metric that calculates and tracks the global traffic density 
 * within the simulation grid at each time step.
 */
public class DensityMetric implements TrafficMetric {
    private final Map<Integer, Double> history = new HashMap<>();

    /**
     * Calculates the global density for the current tick as the ratio 
     * of the number of active vehicles to the total number of cells in the grid.
     *
     * @param tick       The current time step of the simulation.
     * @param vehicles   The list of all active vehicles currently on the grid.
     * @param totalCells The total number of cells in the simulation grid.
     */
    @Override
    public void calculate(int tick, List<Vehicle> vehicles, int totalCells) {
        double density = (double) vehicles.size() / totalCells;
        history.put(tick, density); // ratio between 0.0 and 1.0
    }

    /**
     * Returns the recorded history of the global density values over time.
     *
     * @return A map linking each simulation tick to its corresponding density ratio.
     */
    @Override
    public Map<Integer, Double> getHistory() { return history; }

    /**
     * Returns the display name of this metric.
     *
     * @return The metric name as a String.
     */
    @Override
    public String getName() { return "Global density"; }
}