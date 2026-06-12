package modele.statistics;

import modele.*;

/**
 * Configuration class responsible for registering all the tracking metrics 
 * into the StatisticsManager for the traffic simulation.
 */
public class StatisticsConfigurator {

    /**
     * Configures the provided statistics manager by registering vehicle counters,
     * category percentages, average speeds, and density metrics.
     *
     * @param manager The statistics manager where metrics will be registered.
     */
    public static void configure(StatisticsManager manager) {
        // 1. Total
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.TOTAL, null, "Total"));

        // 2. Count
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.COUNT, Car.class, "Cars"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.COUNT, Bus.class, "Buses"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.COUNT, Truck.class, "Trucks"));

        // 3. Percentages
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.PERCENTAGE, Car.class, "% Cars"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.PERCENTAGE, Bus.class, "% Buses"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.PERCENTAGE, Truck.class, "% Trucks"));

        // 4. Speed and density
        manager.registerMetric(new AverageSpeedMetric());
        manager.registerMetric(new DensityMetric());
    }
}