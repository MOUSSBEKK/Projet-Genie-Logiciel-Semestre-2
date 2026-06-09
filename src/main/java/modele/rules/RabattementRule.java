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

        // Filtre de la Tête
        if (v.getX() != x) return;

        int rightLane = y - 1;

        // 1. Vérification des bordures
        if (rightLane < 0) return;

        // 2. Vérification de l'espace latéral
        if (!isSideClear(currentGrid, rightLane, x, v.getLength())) return;

        // 3. Analyse du trafic sur la voie de droite
        int spaceAheadRight = getSpaceAhead(currentGrid, rightLane, x);

        int rearPos = (x - v.getLength() + 1 + currentGrid.getLength()) % currentGrid.getLength();
        int spaceBehindRight = getSpaceBehind(currentGrid, rightLane, rearPos);

        // 4. Décision : On tente d'abord un rabattement rationnel et sécurisé
        boolean canChange = rationalLaneChanging(v, spaceAheadRight, spaceBehindRight);

        // Si c'est refusé, le conducteur Agressif force le rabattement (queue de poisson)
        if (!canChange && v.getBehavior() == Vehicle.Behavior.AGRESSIVE) {
            canChange = forceLaneChanging(v, spaceAheadRight, spaceBehindRight);
        }

        if (canChange) {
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

    // --- LOGIQUE DE DÉCISION ---
    private boolean rationalLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        int safeDistanceFront = v.getSpeed() + 1;
        boolean isSafeAhead = spaceAhead >= safeDistanceFront;

        // On exige une distance sécurisée à l'arrière pour ne pas gêner
        int safeDistanceBack = Math.max(v.getSpeed(), 2);
        boolean isSafeBehind = spaceBehind >= safeDistanceBack;

        return isSafeAhead && isSafeBehind;
    }

    /**
     *  Règle de forcing pour se rabattre.
     * Le conducteur fou s'assure juste de ne pas emboutir la voiture devant lui.
     * Il se rabat agressivement même s'il coupe complètement la route à celui de derrière.
     */
    private boolean forceLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        // spaceBehind >= 1 signifie qu'il ignore la vitesse de celui qui arrive derrière.
        // Tant que la case n'est pas physiquement occupée, il s'insère.
        return spaceAhead >= (v.getSpeed() + 1) && spaceBehind >= 1;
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