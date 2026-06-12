package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Randomization rule (random deceleration) inherent to the Nagel-Schreckenberg model.
 * Models the imperfection of human behavior, causing spontaneous slowdowns
 * without any physical reason (creating shockwaves or "phantom traffic jams").
 */
public class RandomizationRule implements Rule {
    private double probaFreinage = 0.2;

    /**
     * Adjusts the base probability of a random deceleration.
     * @param proba The new probability (between 0.0 and 1.0).
     */
    public void setProbaFreinage(double proba) {
        this.probaFreinage = proba;
    }

    /**
     * Applies the randomization rule.
     * If the vehicle is in a clear situation but draws a value below `probaFreinage`,
     * its speed is arbitrarily decreased. The probability can vary according to the `Behavior`.
     *
     * @param currentGrid The current grid.
     * @param nextGrid    Unmodified.
     * @param x           Observed x position on the grid.
     * @param y           Observed y lane.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // Head Filter
        if (v.getX() != x || v.getY() != y) return;

        int currentSpeed = v.getSpeed();
        int acceleration = v.getAcceleration();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        while (distanceToAhead <= L_sa && !currentGrid.getCells()[y][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- DETERMINATION OF PROBABILITY AND BRAKING FORCE ---
        double probaActuelle = probaFreinage;
        int forceFreinage = acceleration; // Standard braking (losing 1 acceleration level)

        switch (v.getBehavior()) {
            case PANICKED:
                // The panicked driver brakes much more often (e.g., probability multiplied by 2.5, capped at 80%)
                probaActuelle = Math.min(0.80, probaFreinage * 2.5);
                break;

            case CRAZY:
                // The crazy driver has a high probability of braking (e.g., 50%)
                // But above all, they slam on the brakes: their braking force is multiplied
                probaActuelle = 0.50;
                forceFreinage = acceleration * 3; // Sudden, harsh braking
                break;

            case DISTRACTED:
            case CALM:
            default:
                // Standard behavior
                break;
        }

        // --- RANDOM DECELERATION ---
        if (distanceToAhead >= L_sa) {
            if (Math.random() < probaActuelle) {
                // Apply speed reduction according to the defined force
                v.setSpeed(Math.max(v.getSpeed() - forceFreinage, 0));
            }
        }
    }
}