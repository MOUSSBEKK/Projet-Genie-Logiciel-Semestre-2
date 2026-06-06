package modele.statistics;

import modele.Vehicle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AverageSpeedMetric implements TrafficMetric {
    private final Map<Integer, Double> history = new HashMap<>();

    @Override
    public void calculate(int tick, List<Vehicle> vehicles, int totalCells) {
        double avgSpeed = vehicles.stream()
                .mapToInt(Vehicle::getSpeed)
                .average()
                .orElse(0.0);
        history.put(tick, avgSpeed);
    }

    @Override
    public Map<Integer, Double> getHistory() { return history; }

    @Override
    public String getName() { return "Average speed (cases/tick)"; }
}