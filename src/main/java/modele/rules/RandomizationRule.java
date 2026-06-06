package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class RandomizationRule implements Rule {
    private double probaFreinage = 0.2;

    public void setProbaFreinage(double proba) {
        this.probaFreinage = proba;
    }

    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        // y = lane, x = pos
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // On prend la vitesse telle qu'elle a été calculée par Accel/Decel
        int currentSpeed = v.getSpeed();

        int acceleration = v.getAcceleration();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // On recalcule la distance en observant strictement currentGrid
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[y][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- RALENTISSEMENT ALÉATOIRE ---
        double probaActuelle = (v.getBehavior() == Vehicle.Behavior.CRAZY) ? 0.50 : probaFreinage;

        // Dans ta logique, le ralentissement aléatoire ne s'applique que si la voie est libre
        if (distanceToAhead >= L_sa) {
            if (Math.random() < probaActuelle) {
                // On ralentit à partir de la vitesse finale actuelle
                v.setSpeed(Math.max(v.getSpeed() - acceleration, 0));
            }
        }
    }
}