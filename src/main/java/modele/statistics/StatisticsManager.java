package modele.statistics;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

import java.util.ArrayList;
import java.util.List;

/**
 * Metric management class or service attached as an Observer.
 * Gathers all metrics implementing {@link TrafficMetric} 
 * and ensures they receive the necessary data for each tick
 * (UTILITY: grid traversal is performed only once here to avoid redundancy).
 */
public class StatisticsManager implements SimulationObserver {
    private final List<TrafficMetric> metrics = new ArrayList<>();

    /**
     * Registers a new type of metric to track at each tick.
     * @param metric The component implementing TrafficMetric.
     */
    public void registerMetric(TrafficMetric metric) {
        metrics.add(metric);
    }

    /**
     * Extracts the raw list of all vehicles on the grid and triggers 
     * the individual calculation of each registered metric.
     *
     * @param tick The number of the turn that just completed.
     * @param grid The consolidated state of the automaton calculated for this tick.
     */
    @Override
    public void onTickCompleted(int tick, Grid grid) {
        // Use a Set to guarantee the uniqueness of vehicles
        java.util.Set<Vehicle> uniqueVehicles = new java.util.HashSet<>();
        Cell[][] cells = grid.getCells();
        int totalCells = grid.getLength() * cells.length;

        for (int l = 0; l < cells.length; l++) {
            for (int p = 0; p < cells[l].length; p++) {
                if (cells[l][p].isVehicle()) {
                    uniqueVehicles.add(cells[l][p].getVehicle());
                }
            }
        }

        // Convert to a List to comply with your TrafficMetric interface
        List<Vehicle> activeVehicles = new ArrayList<>(uniqueVehicles);

        for (TrafficMetric metric : metrics) {
            metric.calculate(tick, activeVehicles, totalCells);
        }
    }

    /**
     * @return The complete list of all registered metric objects.
     */
    public List<TrafficMetric> getMetrics() {
        return metrics;
    }
}