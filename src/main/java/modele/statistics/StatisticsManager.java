package modele.statistics;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

import java.util.ArrayList;
import java.util.List;

/**
 * Service ou classe de gestion des métriques rattaché en tant qu'Observateur.
 * Rassemble toutes les métriques implémentant {@link TrafficMetric} 
 * et s'assure qu'elles disposent bien des données nécessaires pour chaque tick
 * (UTILITY: parcours de la grille réalisé une seule fois ici pour éviter la redondance).
 */
public class StatisticsManager implements SimulationObserver {
    private final List<TrafficMetric> metrics = new ArrayList<>();

    /**
     * Enregistre un nouveau type de métrique à suivre à chaque tick.
     * @param metric Le composant implémentant TrafficMetric.
     */
    public void registerMetric(TrafficMetric metric) {
        metrics.add(metric);
    }

    /**
     * Extrait la liste brute de tous les véhicules sur la grille et déclenche 
     * le calcul individuel de chaque métrique enregistrée.
     *
     * @param tick Le numéro du tour venant de se terminer.
     * @param grid L'état consolidé de l'automate calculé pour ce tick.
     */
    @Override
    public void onTickCompleted(int tick, Grid grid) {
        // Utiliser un Set pour garantir l'unicité des véhicules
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

        // Convertir en List pour respecter ton interface TrafficMetric
        List<Vehicle> activeVehicles = new ArrayList<>(uniqueVehicles);

        for (TrafficMetric metric : metrics) {
            metric.calculate(tick, activeVehicles, totalCells);
        }
    }

    /**
     * @return La liste complète de tous les objets de métriques enregistrés.
     */
    public List<TrafficMetric> getMetrics() {
        return metrics;
    }
}