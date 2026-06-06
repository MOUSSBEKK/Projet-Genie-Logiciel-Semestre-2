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

        // 2. ⭐ NOUVEAU : La place juste à droite (sur TOUTE la longueur du véhicule) est-elle occupée ? ⭐
        boolean sideIsClear = true;
        for (int i = 0; i < v.getLength(); i++) {
            int idx = pos - i;
            if (idx < 0) break; // Ne pas vérifier en dehors de la grille
            if (grid.getCells()[rightLane][idx].isObstacle()) {
                sideIsClear = false;
                break;
            }
        }
        if (!sideIsClear) return; // Si une case latérale est bloquée, on annule.

        int spaceAheadRight = getSpaceAhead(grid, rightLane, pos);

        // ⭐ NOUVEAU : Calculer l'espace arrière depuis l'ARRIÈRE du véhicule ⭐
        int rearPos = pos - v.getLength() + 1;
        if (rearPos < 0) {
            rearPos = (rearPos + grid.getLength()) % grid.getLength(); // Gestion de la route circulaire
        }
        int spaceBehindRight = getSpaceBehind(grid, rightLane, rearPos);

        // 3. Le rabattement est-il sûr ?
        if (rationalLaneChanging(v, spaceAheadRight, spaceBehindRight)) {

            // --- ⭐ ACTION : RABATTEMENT SUR TOUTE LA LONGUEUR ⭐ ---
            for (int i = 0; i < v.getLength(); i++) {
                int idx = pos - i;
                if (idx < 0) break;

                grid.getCells()[rightLane][idx].setVehicule(v); // Place le corps à droite
                grid.getCells()[lane][idx].setVehicule(null);   // Efface le corps de l'ancienne voie
            }

            v.setY(rightLane); // Met à jour la position logique de la voie
        }
    }

    // --- RÈGLES DE SÉCURITÉ (Inchangées) ---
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

    // --- OUTILS DE LECTURE (Inchangés) ---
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