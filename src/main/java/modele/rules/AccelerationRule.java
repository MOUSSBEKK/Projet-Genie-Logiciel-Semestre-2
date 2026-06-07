package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class AccelerationRule implements Rule {

    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;
        int targetLane = v.getY();

        // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
        // Si la boucle passe sur le milieu ou l'arrière du véhicule long, on s'arrête.
        // Cela évite que le véhicule n'accélère plusieurs fois par tour ou ne s'auto-détecte.
        if (v.getX() != x) return;
        int currentSpeed = v.getSpeed();
        int acceleration = v.getAcceleration();
        int maxSpeed = v.getMaxSpeed();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // On observe les obstacles UNIQUEMENT dans la currentGrid depuis la case de la TÊTE (x)
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[targetLane][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- ZONE D'ACCÉLÉRATION ---
        if (distanceToAhead >= L_sa) {
            // On met à jour directement la vitesse de l'objet véhicule.
            // La DecelerationRule qui passera juste après dans la même boucle lira cette nouvelle valeur !
            v.setSpeed(Math.min(currentSpeed + acceleration, maxSpeed));
        }
    }
}