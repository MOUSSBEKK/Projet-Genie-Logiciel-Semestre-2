package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class AccelerationRule implements Rule {

    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        // Pour rester cohérent avec ton ancien code : y = lane, x = pos
        Cell cell = currentGrid.getCells()[y][x];

        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        int currentSpeed = v.getSpeed();
        int acceleration = v.getAcceleration();
        int maxSpeed = v.getMaxSpeed();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // On observe les obstacles UNIQUEMENT dans la currentGrid (le présent figé)
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[y][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- ZONE D'ACCÉLÉRATION ---
        if (distanceToAhead >= L_sa) {
            // On met à jour directement la vitesse.
            // La DecelerationRule qui passera juste après lira cette nouvelle valeur !
            v.setSpeed(Math.min(currentSpeed + acceleration, maxSpeed));
        }
    }
}