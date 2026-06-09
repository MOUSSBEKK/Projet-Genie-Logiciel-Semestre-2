package modele.statistics;
import modele.*;

public class StatisticsConfigurator {

    public static void configure(StatisticsManager manager) {
        // 1. Total
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.TOTAL, null, "Total"));

        // 2. Comptage
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.COUNT, Car.class, "Voitures"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.COUNT, Bus.class, "Bus"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.COUNT, Truck.class, "Camions"));

        // 3. Pourcentages
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.PERCENTAGE, Car.class, "% Voitures"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.PERCENTAGE, Bus.class, "% Bus"));
        manager.registerMetric(new VehicleCategoryMetric(VehicleCategoryMetric.Mode.PERCENTAGE, Truck.class, "% Camions"));

        // 4. Vitesse et densité
        manager.registerMetric(new AverageSpeedMetric());
        manager.registerMetric(new DensityMetric());
    }
}