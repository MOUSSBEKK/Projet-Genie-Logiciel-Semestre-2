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

        // 2. Vérifier que la place nécessaire sur la voie de gauche est libre pour toute la longueur du véhicule
        Vehicle vHere = cell.getVehicule();
        int L = vHere.getLength();
        for (int i = 0; i < L; i++) {
            int idx = pos - i;
            if (idx < 0) idx = (idx % grid.getLength() + grid.getLength()) % grid.getLength();
            if (grid.getCells()[leftLane][idx].isVehicule()) return;
        }

        // --- NOUVEAU RADAR ---
        int spaceAheadCurrent = getSpaceAhead(grid, lane, pos);
        Vehicle vehicleAhead = getVehicleAhead(grid, lane, pos, spaceAheadCurrent);

        // 3. Le véhicule a-t-il une VRAIE raison de dépasser ?
        if (wantsToChangeLane(v, spaceAheadCurrent, vehicleAhead)) {

            int spaceAheadLeft = getSpaceAhead(grid, leftLane, pos);
            int spaceBehindLeft = getSpaceBehind(grid, leftLane, pos);

            // 4. Le changement est-il sûr ?
            if (rationalLaneChanging(v, spaceAheadLeft, spaceBehindLeft) ||
                    forceLaneChanging(v, spaceAheadLeft, spaceBehindLeft)) {

                // --- ACTION : CHANGEMENT DE VOIE ---
                // On déplace toute la longueur du véhicule vers la voie de gauche
                for (int i = 0; i < L; i++) {
                    int idx = pos - i;
                    if (idx < 0) idx = (idx % grid.getLength() + grid.getLength()) % grid.getLength();
                    grid.getCells()[leftLane][idx].setVehicule(v);
                    if (grid.getCells()[lane][idx].getVehicule() == v) {
                        grid.getCells()[lane][idx].setVehicule(null);
                    }
                }
                v.setY(leftLane);
            }
        }
    }

    // --- NOUVELLE LOGIQUE D'INTENTION STRICTE ---
    private boolean wantsToChangeLane(Vehicle v, int distanceToAhead, Vehicle vehicleAhead) {
        // 1. Si je suis déjà à ma vitesse max, je n'ai aucune raison de dépasser.
        if (v.getSpeed() == v.getMaxSpeed()) {
            return false;
        }

        // 2. Si je ne suis pas bloqué physiquement par la distance de sécurité, je reste.
        int safeAccelDist = v.getSpeed() + v.getAcceleration() + 1;
        if (distanceToAhead >= safeAccelDist) {
            return false;
        }

        // 3. LA VRAIE CONDITION : Il DOIT y avoir quelqu'un devant qui me gêne.
        if (vehicleAhead != null) {
            // Je veux dépasser si la personne devant roule moins vite que ma vitesse cible (max)
            // OU si elle roule moins vite que ma vitesse actuelle (ce qui va m'obliger à freiner)
            return vehicleAhead.getSpeed() < v.getMaxSpeed() || vehicleAhead.getSpeed() < v.getSpeed();
        }

        // Si je suis bloqué (distance < safeAccelDist) mais qu'il n'y a pas de véhicule (cas très rare
        // lié à la taille de la grille), je ne dépasse pas par défaut.
        return false;
    }

    // --- RÈGLES DE SÉCURITÉ INCHANGÉES ---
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

    // --- OUTILS DE LECTURE (MIS À JOUR) ---
    private int getSpaceAhead(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        int distance = 1;
        while (distance <= length && !grid.getCells()[lane][(pos + distance) % length].isVehicule()) {
            distance++;
        }
        return distance;
    }

    // NOUVEAU : Récupère la référence du véhicule devant s'il y en a un
    private Vehicle getVehicleAhead(Grid grid, int lane, int pos, int distanceToAhead) {
        int length = grid.getLength();
        // Si la distance est supérieure ou égale à la longueur de la piste, la voie est vide
        if (distanceToAhead >= length) {
            return null;
        }
        int targetPos = (pos + distanceToAhead) % length;
        return grid.getCells()[lane][targetPos].getVehicule();
    }

    private int getSpaceBehind(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        int distance = 1;
        while (distance <= length && !grid.getCells()[lane][(pos - distance + length) % length].isVehicule()) {
            distance++;
        }
        return distance;
    }
}