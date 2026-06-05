package modele.statistics;

import modele.Vehicle;

import java.util.List;
import java.util.Map;

public interface TrafficMetric {
    void calculate(int tick, List<Vehicle> vehicles, int totalCells);
    Map<Integer, Double> getHistory(); // KEY: current tick ; VALUE: statistic
    String getName();
}