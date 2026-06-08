package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Règle gérant le rabattement des véhicules vers les voies de droite (voies lentes).
 * Conformément au code de la route (dans beaucoup de pays), si la voie de droite est libre
 * et qu'il n'y a pas de danger (véhicule arrivant vite par l'arrière), le véhicule se rabat.
 */
public class RabattementRule implements Rule {

    /**
     * Applique la logique de rabattement.
     * Si la voie à droite de la voie actuelle est accessible et sécurisée
     * (espace suffisant devant et derrière), le véhicule y est affecté.
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    Non modifiée ici.
     * @param x           Position longitudinale courante.
     * @param y           Index de la voie courante.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();

        // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
        // On ne déclenche l'évaluation que si la boucle se trouve sur l'avant du véhicule.
        if (v.getX() != x) return;

        int rightLane = y - 1;

        // 1. Vérification des bordures (si on est déjà sur la voie tout à droite)
        if (rightLane < 0) return;

        // 2. Vérification de l'espace latéral dans la grille actuelle (monde figé)
        if (!isSideClear(currentGrid, rightLane, x, v.getLength())) return;

        // 3. Analyse du trafic sur la voie de droite
        int spaceAheadRight = getSpaceAhead(currentGrid, rightLane, x);

        // Calcul de l'espace arrière depuis l'arrière du véhicule
        int rearPos = (x - v.getLength() + 1 + currentGrid.getLength()) % currentGrid.getLength();
        int spaceBehindRight = getSpaceBehind(currentGrid, rightLane, rearPos);

        // 4. Décision : On met à jour la cible (la MovementRule validera la collision)
        if (rationalLaneChanging(v, spaceAheadRight, spaceBehindRight)) {
            v.setY(rightLane);
        }
    }

    private boolean isSideClear(Grid grid, int lane, int pos, int length) {
        for (int i = 0; i < length; i++) {
            int idx = (pos - i + grid.getLength()) % grid.getLength();
            if (grid.getCells()[lane][idx].isObstacle()) return false;
        }
        return true;
    }

    private boolean rationalLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        int safeDistanceFront = v.getSpeed() + 1;
        boolean isSafeAhead = spaceAhead >= safeDistanceFront;

        int safeDistanceBack = Math.max(v.getSpeed(), 2);
        boolean isSafeBehind = spaceBehind >= safeDistanceBack;

        return isSafeAhead && isSafeBehind;
    }

    // --- OUTILS DE LECTURE ---
    private int getSpaceAhead(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos + d) % length].isObstacle()) return d - 1;
        }
        return length;
    }

    private int getSpaceBehind(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos - d + length) % length].isObstacle()) return d - 1;
        }
        return length;
    }
}