package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Règle de changement de voie asymétrique (Dépassement par la gauche dans l'exemple classique).
 * Le véhicule évalue si la voie de gauche est accessible et s'il a intérêt à l'emprunter 
 * pour dépasser un véhicule plus lent ou éviter d'être bloqué.
 */
public class ChangingLaneRule implements Rule {

    /**
     * Applique la rège de changement de voie (dépassement).
     * Modifie l'attribut y du véhicule ciblé si l'algorithme décide
     * qu'un changement de voie est possible et bénéfique.
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    Non modifiée ici, seulement utilisée symboliquement par l'interface.
     * @param x           Position longitudinale de la tête du véhicule.
     * @param y           Voie courante.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();

        // Filtre de la Tête
        if (v.getX() != x) return;

        int targetLane = y + 1;

        // 1. Vérification des bordures
        if (targetLane >= currentGrid.getCells().length) return;

        // 2. Vérification que la zone latérale est libre
        if (!isSideClear(currentGrid, targetLane, x, v.getLength())) return;

        // 3. Analyse du trafic
        int spaceAheadCurrent = getSpaceAhead(currentGrid, y, x);
        Vehicle vehicleAhead = getVehicleAhead(currentGrid, y, x, spaceAheadCurrent);

        // Si le véhicule veut changer de voie...
        if (wantsToChangeLane(v, spaceAheadCurrent, vehicleAhead)) {
            int spaceAheadLeft = getSpaceAhead(currentGrid, targetLane, x);
            int rearPos = (x - v.getLength() + 1 + currentGrid.getLength()) % currentGrid.getLength();
            int spaceBehindLeft = getSpaceBehind(currentGrid, targetLane, rearPos);

            // 4. Décision : On tente d'abord une insertion rationnelle
            boolean canChange = rationalLaneChanging(v, spaceAheadLeft, spaceBehindLeft);

            // Si l'insertion rationnelle échoue, seul un conducteur FOU a le droit de forcer
            if (!canChange && v.getBehavior() == Vehicle.Behavior.AGRESSIVE) {
                canChange = forceLaneChanging(v, spaceAheadLeft, spaceBehindLeft);
            }

            if (canChange) {
                v.setY(targetLane);
            }
        }
    }

    private boolean isSideClear(Grid grid, int lane, int pos, int length) {
        for (int i = 0; i < length; i++) {
            int idx = (pos - i + grid.getLength()) % grid.getLength();
            if (grid.getCells()[lane][idx].isObstacle()) return false;
        }
        return true;
    }

    // --- LOGIQUE D'INTENTION ---
    private boolean wantsToChangeLane(Vehicle v, int distanceToAhead, Vehicle vehicleAhead) {
        // Le conducteur fou veut dépasser H24
        if (v.getBehavior() == Vehicle.Behavior.AGRESSIVE) {
            return true;
        }

        // 1. Bloqué par un obstacle
        int criticalDist = v.getSpeed() + 1;
        if (distanceToAhead <= criticalDist) {
            return true;
        }

        // 2. Bloqué par un véhicule plus lent
        if (vehicleAhead != null && vehicleAhead.getSpeed() < v.getSpeed()) {
            return true;
        }

        return false;
    }

    // --- LOGIQUE DE DÉCISION ---
    private boolean rationalLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        return spaceAhead >= (v.getSpeed() + v.getAcceleration() + 1) &&
                spaceBehind >= (v.getMaxSpeed() + 1);
    }


    private boolean forceLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        return spaceAhead >= (v.getSpeed() + v.getAcceleration() + 1) &&
                (spaceBehind >= v.getMaxSpeed() && spaceBehind < (v.getMaxSpeed() + 1));
    }

    // --- OUTILS DE LECTURE ---
    private int getSpaceAhead(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos + d) % length].isObstacle()) return d - 1;
        }
        return length;
    }

    private Vehicle getVehicleAhead(Grid grid, int lane, int pos, int dist) {
        if (dist >= grid.getLength()) return null;
        return grid.getCells()[lane][(pos + dist) % grid.getLength()].getVehicle();
    }

    private int getSpaceBehind(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos - d + length) % length].isObstacle()) return d - 1;
        }
        return length;
    }
}