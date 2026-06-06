package modele;

public class ChangingLaneRule implements Rules {

    @Override
    public void apply(int lane, int pos, Grid grid) {
        Cell cell = grid.getCells()[lane][pos];
        if (!cell.isVehicule()) return;

        Vehicle v = cell.getVehicule();
        int leftLane = lane + 1;

        // 1. Vérification des bordures
        if (leftLane >= grid.getCells().length) return;

        // 2. ⭐ NOUVEAU : La place juste à côté (sur TOUTE la longueur du véhicule) est-elle occupée ? ⭐
        boolean sideIsClear = true;
        for (int i = 0; i < v.getLength(); i++) {
            int idx = pos - i;
            if (idx < 0) break; // Ne pas vérifier en dehors de la grille (début de route)
            if (grid.getCells()[leftLane][idx].isObstacle()) {
                sideIsClear = false;
                break;
            }
        }
        if (!sideIsClear) return; // Si au moins une case latérale est bloquée, on annule.

        // --- RADAR AVANT ---
        int spaceAheadCurrent = getSpaceAhead(grid, lane, pos);
        Vehicle vehicleAhead = getVehicleAhead(grid, lane, pos, spaceAheadCurrent);

        // 3. Le véhicule a-t-il une VRAIE raison de dépasser ?
        if (wantsToChangeLane(v, spaceAheadCurrent, vehicleAhead)) {

            int spaceAheadLeft = getSpaceAhead(grid, leftLane, pos);

            // ⭐ NOUVEAU : Calculer l'espace arrière depuis l'ARRIÈRE du véhicule (et non l'avant) ⭐
            int rearPos = pos - v.getLength() + 1;
            if (rearPos < 0) {
                rearPos = (rearPos + grid.getLength()) % grid.getLength(); // Gestion sûre de la route circulaire
            }
            int spaceBehindLeft = getSpaceBehind(grid, leftLane, rearPos);

            // 4. Le changement est-il sûr ?
            if (rationalLaneChanging(v, spaceAheadLeft, spaceBehindLeft) ||
                    forceLaneChanging(v, spaceAheadLeft, spaceBehindLeft)) {

                // --- ⭐ ACTION : CHANGEMENT DE VOIE SUR TOUTE LA LONGUEUR ⭐ ---
                for (int i = 0; i < v.getLength(); i++) {
                    int idx = pos - i;
                    if (idx < 0) break;

                    grid.getCells()[leftLane][idx].setVehicule(v); // Place le corps à gauche
                    grid.getCells()[lane][idx].setVehicule(null);  // Efface le corps de l'ancienne voie
                }

                v.setY(leftLane); // Met à jour la coordonnée logique du véhicule
            }
        }
    }

    // --- LOGIQUE D'INTENTION STRICTE (Inchangée) ---
    private boolean wantsToChangeLane(Vehicle v, int distanceToAhead, Vehicle vehicleAhead) {
        if (v.getSpeed() == v.getMaxSpeed()) {
            return false;
        }

        int safeAccelDist = v.getSpeed() + v.getAcceleration() + 1;
        if (distanceToAhead >= safeAccelDist) {
            return false;
        }

        if (vehicleAhead != null) {
            return vehicleAhead.getSpeed() < v.getMaxSpeed() || vehicleAhead.getSpeed() < v.getSpeed();
        }

        if (distanceToAhead < safeAccelDist && vehicleAhead == null) {
            return true;
        }
        return false;
    }

    // --- RÈGLES DE SÉCURITÉ (Inchangées) ---
    private boolean rationalLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        int safeAccelDistFront = v.getSpeed() + v.getAcceleration() + 1;
        boolean isSafeAhead = spaceAhead >= safeAccelDistFront;

        int safeKeepingBack = v.getMaxSpeed() + 1;
        boolean isSafeBehind = spaceBehind >= safeKeepingBack;

        return isSafeAhead && isSafeBehind;
    }

    private boolean forceLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        int safeAccelDistFront = v.getSpeed() + v.getAcceleration() + 1;
        boolean isSafeAhead = spaceAhead >= safeAccelDistFront;

        int safeKeepingBack = v.getMaxSpeed() + 1;
        int safeDecelBack = v.getMaxSpeed();

        boolean isForcedButNotDeadly = spaceBehind >= safeDecelBack && spaceBehind < safeKeepingBack;
        return isSafeAhead && isForcedButNotDeadly;
    }

    // --- OUTILS DE LECTURE (Inchangés) ---
    private int getSpaceAhead(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        int distance = 1;
        while (distance <= length && !grid.getCells()[lane][(pos + distance) % length].isObstacle()) {
            distance++;
        }
        return distance;
    }

    private Vehicle getVehicleAhead(Grid grid, int lane, int pos, int distanceToAhead) {
        int length = grid.getLength();
        if (distanceToAhead >= length) {
            return null;
        }
        int targetPos = (pos + distanceToAhead) % length;
        return grid.getCells()[lane][targetPos].getVehicule();
    }

    private int getSpaceBehind(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        int distance = 1;
        while (distance <= length && !grid.getCells()[lane][(pos - distance + length) % length].isObstacle()) {
            distance++;
        }
        return distance;
    }
}