package modele.statistics;

import modele.Vehicle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Metric that calculates and maintains the history of the average speed 
 * of all active vehicles in the simulation at each time step.
 */
public class AverageSpeedMetric implements TrafficMetric {
    private final Map<Integer, Double> history = new HashMap<>();

    /**
     * Calculates the average speed of all active vehicles for the current tick
     * and stores the result in the history.
     *
     * @param tick       The current time step of the simulation.
     * @param vehicles   The list of all active vehicles currently on the grid.
     * @param totalCells The total number of cells in the simulation grid.
     */
    @Override
    public void calculate(int tick, List<Vehicle> vehicles, int totalCells) {
        double avgSpeed = vehicles.stream()
                .mapToInt(Vehicle::getSpeed)
                .average()
                .orElse(0.0);
        history.put(tick, avgSpeed);
    }

    /**
     * Returns the recorded history of the average speed values over time.
     *
     * @return A map linking each simulation tick to its corresponding average speed.
     */
    @Override
    public Map<Integer, Double> getHistory() { return history; }

    /**
     * Returns the display name of this metric.
     *
     * @return The metric name as a String.
     */
    @Override
    public String getName() { return "Average speed (cells/tick)"; }
}