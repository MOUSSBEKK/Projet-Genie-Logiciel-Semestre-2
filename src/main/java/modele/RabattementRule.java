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

        // 2. VÉRIFICATION CRUCIALE : vérifier la place nécessaire pour toute la longueur du véhicule
        int L = v.getLength();
        for (int i = 0; i < L; i++) {
            int idx = pos - i;
            if (idx < 0) idx = (idx % grid.getLength() + grid.getLength()) % grid.getLength();
            if (grid.getCells()[rightLane][idx].isVehicule()) return;
        }

        int spaceAheadRight = getSpaceAhead(grid, rightLane, pos);
        int spaceBehindRight = getSpaceBehind(grid, rightLane, pos);

        // 3. Le rabattement est-il sûr ?
        if (rationalLaneChanging(v, spaceAheadRight, spaceBehindRight)) {

            // --- ACTION : RABATTEMENT --- (déplacer toute la longueur)
            for (int i = 0; i < L; i++) {
                int idx = pos - i;
                if (idx < 0) idx = (idx % grid.getLength() + grid.getLength()) % grid.getLength();
                grid.getCells()[rightLane][idx].setVehicule(v);
                if (grid.getCells()[lane][idx].getVehicule() == v) {
                    grid.getCells()[lane][idx].setVehicule(null);
                }
            }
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
        while (distance <= length && !grid.getCells()[lane][(pos + distance) % length].isVehicule()) {
            distance++;
        }
        return distance;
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