package modele;

public class RabattementRule implements Rules {

    @Override
    public void apply(int lane, int pos, Grid grid) {
        Cell cell = grid.getCells()[lane][pos];
        if (!cell.isVehicule()) return;

        Vehicle v = cell.getVehicule();
        int rightLane = lane - 1;

        // 1. Vérification des bordures (est-on déjà sur la voie tout à droite ?)
        if (rightLane < 0) return;

        // 2. VÉRIFICATION CRUCIALE : La case juste à droite est-elle occupée par une voiture ou un mur ?
        if (grid.getCells()[rightLane][pos].isObstacle()) return;

        int spaceAheadRight = getSpaceAhead(grid, rightLane, pos);
        int spaceBehindRight = getSpaceBehind(grid, rightLane, pos);

        // 3. Le rabattement est-il sûr ?
        if (rationalLaneChanging(v, spaceAheadRight, spaceBehindRight)) {

            // --- ACTION : RABATTEMENT ---
            grid.getCells()[rightLane][pos].setVehicule(v);
            grid.getCells()[lane][pos].setVehicule(null);
            v.setY(rightLane);
        }
    }

    private boolean rationalLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        // Pour se rabattre, on demande juste la distance de maintien (L_sk) au lieu de l'accélération
        int safeDistanceFront = v.getSpeed() + 1;
        boolean isSafeAhead = spaceAhead >= safeDistanceFront;

        // On est moins paranoïaque sur l'arrière : on exige un espace basé sur notre vitesse actuelle
        // (ou une petite valeur fixe) plutôt que la vitesse maximale absolue.
        int safeDistanceBack = Math.max(v.getSpeed(), 2); // Au moins 2 cases de marge
        boolean isSafeBehind = spaceBehind >= safeDistanceBack;

        return isSafeAhead && isSafeBehind;
    }

    private int getSpaceAhead(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        int distance = 1;
        while (distance <= length && !grid.getCells()[lane][(pos + distance) % length].isObstacle()) {
            distance++;
        }
        return distance;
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