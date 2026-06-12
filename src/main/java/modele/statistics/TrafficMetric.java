package modele.statistics;

import modele.Vehicle;

import java.util.List;
import java.util.Map;

/**
 * Interface defining the common properties and methods
 * for all statistics calculators (traffic metrics) in the simulation.
 */
public interface TrafficMetric {

    /**
     * Calculates the metric value for the current tick
     * and records it internally in its history.
     *
     * @param tick       The turn number for which to perform the calculation.
     * @param vehicles   The global list of vehicles present on the grid.
     * @param totalCells The total number of cells (grid size) to use as a divisor if needed.
     */
    void calculate(int tick, List<Vehicle> vehicles, int totalCells);

    /**
     * Retrieves the entire set of pre-calculated data since the beginning of the simulation.
     *
     * @return A Map linking the tick number (key) to its corresponding double statistical value (value).
     */
    Map<Integer, Double> getHistory(); // KEY: current tick ; VALUE: statistic

    /**
     * @return The readable name of the metric (useful for the UI or logs).
     */
    String getName();

    default boolean isDisplayableAsGraph() {
        return true; // By default, everything is a graph
    }
}