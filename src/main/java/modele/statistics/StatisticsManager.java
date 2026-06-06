package modele.statistics;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

import java.util.ArrayList;
import java.util.List;

// UTILITY: one loop for all metrics
public class StatisticsManager implements SimulationObserver {
    private final List<TrafficMetric> metrics = new ArrayList<>();

    public void registerMetric(TrafficMetric metric) {
        metrics.add(metric);
    }

    @Override
    public void onTickCompleted(int tick, Grid grid) {
        List<Vehicle> activeVehicles = new ArrayList<>();
        Cell[][] cells = grid.getCells();
        int totalCells = grid.getLength() * cells.length;

        for (int l = 0; l < cells.length; l++) {
            for (int p = 0; p < cells[l].length; p++) {
                if (cells[l][p].isVehicule()) {
                    activeVehicles.add(cells[l][p].getVehicule());
                }
            }
        }

        // metrics computing
        for (TrafficMetric metric : metrics) {
            metric.calculate(tick, activeVehicles, totalCells);
        }
    }

    public List<TrafficMetric> getMetrics() {
        return metrics;
    }
}