package modele.statistics;

import modele.Vehicle;
import modele.Car;
import modele.Truck;
import modele.Bus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Métrique flexible permettant de calculer le nombre total de véhicules,
 * le nombre de véhicules d'une classe spécifique, ou leur pourcentage.
 */
public class VehicleCategoryMetric implements TrafficMetric {

    public enum Mode {
        TOTAL,
        COUNT,
        PERCENTAGE
    }

    private final Map<Integer, Double> history;
    private final Mode mode;
    // On demande explicitement une classe qui hérite de Vehicle (ex: Car.class)
    private final Class<? extends Vehicle> targetClass;
    private final String name;

    /**
     * Constructeur.
     * @param mode        Le type de calcul (TOTAL, COUNT, PERCENTAGE).
     * @param targetClass La classe Java à cibler (peut être null si mode = TOTAL).
     * @param name        Le nom lisible pour l'interface graphique.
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
            // isInstance() remplace le "instanceof" pour vérifier dynamiquement la classe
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
    //TODO: Faire en sorte de ne pas avoir à réecrire cette méthode si on a d'autres stats pour lesquelles on en veut pas de graphique
    @Override
    public boolean isDisplayableAsGraph() {
        return false;
    }
}