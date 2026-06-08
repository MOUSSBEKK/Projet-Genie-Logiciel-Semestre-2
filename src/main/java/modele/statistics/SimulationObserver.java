package modele.statistics;

import modele.Grid;

/**
 * Interface d'observation du déroulement de la simulation.
 * Fait partie intégrante du design pattern Observer pour séparer le modèle (Simulation)
 * des statistiques et autres traitements qui surviennent après chaque tick.
 */
public interface SimulationObserver {
    
    /**
     * Méthode appelée (callback) automatiquement à chaque fin d'un pas de temps.
     *
     * @param tick Le numéro du tour (ou cycle) actuel qui vient de finir.
     * @param grid L'état consolidé de la grille à cet instant.
     */
    void onTickCompleted(int tick, Grid grid);
}
