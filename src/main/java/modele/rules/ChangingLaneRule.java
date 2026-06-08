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

        // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
        // Si la case actuelle n'est pas la "tête" du véhicule, on ignore.
        // Cela empêche le véhicule d'évaluer un dépassement plusieurs fois par tour !
        if (v.getX() != x) return;

        int targetLane = y + 1; // On tente de monter d'une voie

        // 1. Vérification des bordures
        if (targetLane >= currentGrid.getCells().length) return;

        // 2. Vérification que la zone latérale est libre dans la grille actuelle
        // (Ta méthode gérait déjà parfaitement toute la longueur !)
        if (!isSideClear(currentGrid, targetLane, x, v.getLength())) return;

        // 3. Analyse du trafic
        int spaceAheadCurrent = getSpaceAhead(currentGrid, y, x);
        Vehicle vehicleAhead = getVehicleAhead(currentGrid, y, x, spaceAheadCurrent);

        if (wantsToChangeLane(v, spaceAheadCurrent, vehicleAhead)) {
            int spaceAheadLeft = getSpaceAhead(currentGrid, targetLane, x);

            // Le calcul depuis l'arrière du véhicule est correct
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
        int criticalDist = v.getSpeed() + 1;

        if (distanceToAhead <= criticalDist) {
            return true;
        }

        // 2. Si on est libre, on ne change que si on peut aller plus vite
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