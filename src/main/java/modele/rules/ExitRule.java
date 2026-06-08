package modele.rules;

import modele.*;

/**
 * Règle de suppression des véhicules ("Garbage Collector" des acteurs de la simulation).
 * Surveille les cellules de type {@link CellType#EXIT} et marque les véhicules l'ayant 
 * atteinte comme étant sortis, de sorte à ce qu'ils ne soient pas recopiés
 * dans la grille du futur par la {@link MovementRule}.
 */
public class ExitRule implements Rule {
    
    /**
     * Identifie si un véhicule est sur une case de sortie.
     * Si c'est le cas (et si c'est bien l'avant du véhicule long qui a franchi la sortie),
     * son flag `exited` passe à true.
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    Non utilisée ici.
     * @param x           Position longitudinale.
     * @param y           Voie courante.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        // Si la cellule est une sortie et contient un véhicule
        if (cell.getType() == CellType.EXIT && cell.isVehicle()) {
            Vehicle v = cell.getVehicle();

            // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
            if (v.getX() != x || v.getY() != y) return;

            // On ne détruit pas la currentGrid ! On marque juste le véhicule pour la MovementRule
            v.setExited(true);
        }
    }
}