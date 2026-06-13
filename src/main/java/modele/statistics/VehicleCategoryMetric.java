package modele.statistics;

import modele.Vehicle;
import modele.Car;
import modele.Truck;
import modele.Bus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Flexible metric used to calculate the total number of vehicles,
 * the number of vehicles of a specific class, or their percentage.
 */
public class VehicleCategoryMetric implements TrafficMetric {

    public enum Mode {
        TOTAL,
        COUNT,
        PERCENTAGE
    }

    private final Map<Integer, Double> history;
    private final Mode mode;
    // Explicitly requesting a class that extends Vehicle (e.g., Car.class)
    private final Class<? extends Vehicle> targetClass;
    private final String name;

    /**
     * Constructor.
     * @param mode        The calculation type (TOTAL, COUNT, PERCENTAGE).
     * @param targetClass The Java class to target (can be null if mode = TOTAL).
     * @param name        The readable name for the graphical interface.
     */
    public VehicleCategoryMetric(Mode mode, Class<? extends Vehicle> targetClass, String name) {
        this.mode = mode;
        this.targetClass = targetClass;
        this.name = name;
        this.history = new HashMap<>();
    }

    @Override
    public void calculate(int tick, List<Vehicle> vehicles, int totalCells) {
        if (vehicles == null || vehicles.isEmpty()) {
            history.put(tick, 0.0);
            return;
        }

        double totalVehicles = vehicles.size();

        if (mode == Mode.TOTAL) {
            history.put(tick, totalVehicles);
            return;
        }

        double categoryCount = 0;
        for (Vehicle v : vehicles) {
            // isInstance() replaces "instanceof" to dynamically check the class
            if (targetClass != null && targetClass.isInstance(v)) {
                categoryCount++;
            }

        }

        if (mode == Mode.COUNT) {
            history.put(tick, categoryCount);

        } else if (mode == Mode.PERCENTAGE) {
            history.put(tick, (categoryCount / totalVehicles) * 100.0);
        }
    }

    @Override
    public Map<Integer, Double> getHistory() {
        return history;
    }

    @Override
    public String getName() {
        return name;
    }
    
    //TODO: Make it so this method doesn't need to be rewritten if we have other stats for which we don't want a graph
    @Override
    public boolean isDisplayableAsGraph() {
        return false;
    }
}