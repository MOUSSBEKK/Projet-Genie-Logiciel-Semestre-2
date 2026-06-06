package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class ChangingLaneRule implements Rule {

    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        int targetLane = y + 1; // On tente de monter d'une voie

        // 1. Vérification des bordures
        if (targetLane >= currentGrid.getCells().length) return;

        // 2. Vérification que la zone latérale est libre dans la grille actuelle
        if (!isSideClear(currentGrid, targetLane, x, v.getLength())) return;

        // 3. Analyse du trafic
        int spaceAheadCurrent = getSpaceAhead(currentGrid, y, x);
        Vehicle vehicleAhead = getVehicleAhead(currentGrid, y, x, spaceAheadCurrent);

        if (wantsToChangeLane(v, spaceAheadCurrent, vehicleAhead)) {
            int spaceAheadLeft = getSpaceAhead(currentGrid, targetLane, x);
            int rearPos = (x - v.getLength() + 1 + currentGrid.getLength()) % currentGrid.getLength();
            int spaceBehindLeft = getSpaceBehind(currentGrid, targetLane, rearPos);

            // 4. Décision : On met à jour la cible, la MovementRule validera la collision
            if (rationalLaneChanging(v, spaceAheadLeft, spaceBehindLeft) ||
                    forceLaneChanging(v, spaceAheadLeft, spaceBehindLeft)) {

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
        // 1. Si on est bloqué par un obstacle (véhicule devant), on veut dépasser !
        // On définit une "distance de freinage" critique
        int criticalDist = v.getSpeed() + 1;

        // Si la distance est inférieure à notre vitesse actuelle, on est en danger/bloqué
        if (distanceToAhead <= criticalDist) {
            return true;
        }

        // 2. Si on est libre, on ne change que si on peut aller plus vite (ton ancienne logique)
        if (vehicleAhead != null && vehicleAhead.getSpeed() < v.getSpeed()) {
            return true;
        }

        return false;
    }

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