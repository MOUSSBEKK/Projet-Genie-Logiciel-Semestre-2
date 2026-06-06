package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class MovementRule implements Rule {
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Vehicle v = currentGrid.getCells()[y][x].getVehicle();
        if (v == null) return;

        int length = currentGrid.getLength();
        int newX = (x + v.getSpeed()) % length;
        int targetLane = v.getY(); // La voie potentiellement modifiée par ChangingLaneRule

        // VÉRIFICATION DE SÉCURITÉ : La case est-elle libre dans la grille du futur ?
        if (nextGrid.getCells()[targetLane][newX].isObstacle()) {
            // Collision détectée ! On annule le changement de voie pour ce tick.
            v.setY(y); // On rétablit la voie originale
            targetLane = y;
            newX = (x + v.getSpeed()) % length; // Recalcul de la position sur la voie originale
        }

        // Placement final sécurisé
        nextGrid.getCells()[targetLane][newX].setVehicle(v);
        v.setX(newX);
    }
}