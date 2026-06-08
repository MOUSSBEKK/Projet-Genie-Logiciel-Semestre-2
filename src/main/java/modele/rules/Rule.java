package modele.rules;

import modele.Grid;

/**
 * Interface représentant une règle d'évolution de l'automate cellulaire.
 * Chaque règle implémente une étape logique (accélération, mouvement, changement de voie...)
 * du modèle de simulation du trafic, calculant l'état t+1 à partir de l'état t.
 */
public interface Rule {
    
    /**
     * Applique la règle sur une cellule spécifique de la grille.
     *
     * @param currentGrid La grille dans son état actuel (instant t).
     * @param nextGrid    La grille dans son état futur (instant t+1), modifiée par cette règle.
     * @param x           La coordonnée horizontale (position sur la voie) de la cellule à traiter.
     * @param y           La coordonnée verticale (numéro de voie) de la cellule à traiter.
     */
    void apply(Grid currentGrid, Grid nextGrid, int x, int y);
}