package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Braking (deceleration) rule managing compliance with safety distances.
 * A vehicle will adapt its speed or brake sharply depending on the distance
 * separating it from the obstacle or the nearest vehicle in the same lane.
 */
public class DecelerationRule implements Rule {

    /**
     * Applies the braking logic.
     * Measures the distance ahead of the current vehicle's head in its target lane
     * and reduces the speed if necessary (cruise maintenance, gentle braking,
     * or emergency braking).
     *
     * @param currentGrid The current simulation grid.
     * @param nextGrid    Unused/unmodified in this method (internal state change of the vehicle).
     * @param x           Current longitudinal position of the analyzed cell.
     * @param y           Index of the current lane.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        // y = lane, x = pos
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // ⭐ LONG VEHICLES SAFETY: Head Filter ⭐
        // This is WHERE we prevent the truck from seeing its own head as an obstacle.
        // We only trigger the braking radar if we are on the "front" cell.
        if (v.getX() != x) return;

        int targetLane = v.getY();

        // The rule uses the current speed (which may have been modified by AccelerationRule just before)
        int currentSpeed = v.getSpeed();

        int acceleration = v.getAcceleration();
        int L_sa = currentSpeed + acceleration + 1;
        int L_sk = currentSpeed + 1;
        int L_sd = currentSpeed;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // We observe the available space ONLY in the currentGrid from the head (x)
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[targetLane][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- BRAKING ZONES / ADAPTATION ---
        if (distanceToAhead >= L_sk && distanceToAhead < L_sa) {
            v.setSpeed(currentSpeed); // Cruise speed maintained
        }
        else if (distanceToAhead >= L_sd && distanceToAhead < L_sk) {
            v.setSpeed(Math.max(currentSpeed - acceleration, 0)); // Gentle braking
        }
        else if (distanceToAhead < L_sd) {
            v.setSpeed(Math.max(distanceToAhead - 1, 0)); // Emergency braking
        }
    }
}