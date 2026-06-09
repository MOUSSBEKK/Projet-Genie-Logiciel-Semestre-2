package modele.statistics;

import modele.Vehicle;

import java.util.List;
import java.util.Map;

/**
 * Interface définissant les propriétés et méthodes communes
 * de tous les calculateurs de statistiques (métriques de trafic) de la simulation.
 */
public interface TrafficMetric {

    /**
     * Calcule la valeur de la métrique pour le tick courant
     * et l'enregistre de manière interne dans son historique.
     *
     * @param tick       Le numéro du tour pour lequel effectuer le calcul.
     * @param vehicles   La liste globale des véhicules présents sur la grille.
     * @param totalCells Le nombre de cellules totales (taille de grille) à utiliser comme diviseur si besoin.
     */
    void calculate(int tick, List<Vehicle> vehicles, int totalCells);

    /**
     * Récupère l'intégralité des données pré-calculées depuis le début de la simulation.
     *
     * @return Une Map (Dictionnaire) liant le numéro de tick (clé) à sa valeur statistique double (valeur).
     */
    Map<Integer, Double> getHistory(); // KEY: current tick ; VALUE: statistic

    /**
     * @return Le nom lisible de la métrique (utile pour l'UI ou les logs).
     */
    String getName();

    default boolean isDisplayableAsGraph() {
        return true; // Par défaut, tout est un graphique
    }
}