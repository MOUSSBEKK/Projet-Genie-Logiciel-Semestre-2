package modele.statistics;

import modele.Vehicle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DensityMetric implements TrafficMetric {
    private final Map<Integer, Double> history = new HashMap<>();

    @Override
    public void calculate(int tick, List<Vehicle> vehicles, int totalCells) {
        double density = (double) vehicles.size() / totalCells;
        history.put(tick, density); // ratio between 0.0 and 1.0
    }

    @Override
    public Map<Integer, Double> getHistory() { return history; }

    @Override
    public String getName() { return "Global density"; }
}