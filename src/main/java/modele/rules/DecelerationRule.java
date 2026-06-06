package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class DecelerationRule implements Rule {

    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        // y = lane, x = pos
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // La règle utilise simplement la vitesse actuelle (qui vient peut-être de l'AccelerationRule)
        int currentSpeed = v.getSpeed();

        int acceleration = v.getAcceleration();
        int L_sa = currentSpeed + acceleration + 1;
        int L_sk = currentSpeed + 1;
        int L_sd = currentSpeed;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // On observe l'espace disponible UNIQUEMENT dans la currentGrid
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[y][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- ZONES DE FREINAGE / ADAPTATION ---
        if (distanceToAhead >= L_sk && distanceToAhead < L_sa) {
            v.setSpeed(currentSpeed); // Vitesse de croisière maintenue
        }
        else if (distanceToAhead >= L_sd && distanceToAhead < L_sk) {
            v.setSpeed(Math.max(currentSpeed - acceleration, 0)); // Freinage doux
        }
        else if (distanceToAhead < L_sd) {
            v.setSpeed(Math.max(distanceToAhead - 1, 0)); // Freinage d'urgence
        }
    }
}