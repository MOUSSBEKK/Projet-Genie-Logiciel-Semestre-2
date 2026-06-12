package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Rule managing the acceleration phase of the Nagel-Schreckenberg model.
 * If a vehicle has enough clear space ahead, it increases its speed
 * until reaching its maximum speed.
 */
public class AccelerationRule implements Rule {

    /**
     * Tries to accelerate the vehicle at the given position if the lane is clear.
     * This method first checks that we are dealing with the front of the vehicle
     * (for multi-cell vehicles like trucks or buses).
     *
     * @param currentGrid The current simulation grid.
     * @param nextGrid    The grid of the next simulation state (not modified here, acceleration applies to the vehicle object itself).
     * @param x           Longitudinal position on the lane.
     * @param y           Lane index.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;
        int targetLane = v.getY();

        // ⭐ LONG VEHICLES SAFETY: Head Filter ⭐
        // If the loop passes over the middle or rear of a long vehicle, we stop.
        // This prevents the vehicle from accelerating multiple times per turn or auto-detecting itself.
        if (v.getX() != x) return;
        int currentSpeed = v.getSpeed();
        int acceleration = v.getAcceleration();
        int maxSpeed = v.getMaxSpeed();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // We observe obstacles ONLY in currentGrid starting from the HEAD cell (x)
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[targetLane][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- ACCELERATION ZONE ---
        if (distanceToAhead >= L_sa) {
            // We directly update the vehicle object's speed.
            // DecelerationRule, which runs right after in the same loop, will read this new value!
            v.setSpeed(Math.min(currentSpeed + acceleration, maxSpeed));
        }
    }
}