package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Asymmetric lane-changing rule (Overtaking from the left in the classic example).
 * The vehicle evaluates if the left lane is accessible and if it is beneficial to move into it
 * to overtake a slower vehicle or avoid being blocked.
 */
public class ChangingLaneRule implements Rule {

    /**
     * Applies the lane-changing rule (overtaking).
     * Modifies the y-attribute of the targeted vehicle if the algorithm decides
     * that a lane change is both possible and beneficial.
     *
     * @param currentGrid The current simulation grid.
     * @param nextGrid    Unmodified here, only used symbolically by the interface.
     * @param x           Longitudinal position of the vehicle's head.
     * @param y           Current lane.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();

        // Head Filter
        if (v.getX() != x) return;
        if(v.getY() !=y) return;

        int targetLane = y + 1;

        // 1. Border check
        if (targetLane >= currentGrid.getCells().length) return;

        // 2. Check that the side area is clear
        if (!isSideClear(currentGrid, targetLane, x, v.getLength())) return;

        // 3. Traffic analysis
        int spaceAheadCurrent = getSpaceAhead(currentGrid, y, x);
        Vehicle vehicleAhead = getVehicleAhead(currentGrid, y, x, spaceAheadCurrent);

        // If the vehicle wants to change lanes...
        if (wantsToChangeLane(v, spaceAheadCurrent, vehicleAhead)) {
            int spaceAheadLeft = getSpaceAhead(currentGrid, targetLane, x);
            int rearPos = (x - v.getLength() + 1 + currentGrid.getLength()) % currentGrid.getLength();
            int spaceBehindLeft = getSpaceBehind(currentGrid, targetLane, rearPos);

            // 4. Decision: Try a rational merge first
            boolean canChange = rationalLaneChanging(v, spaceAheadLeft, spaceBehindLeft);

            // If the rational merge fails, only an AGGRESSIVE driver is allowed to force it
            if (!canChange && v.getBehavior() == Vehicle.Behavior.AGRESSIVE) {
                canChange = forceLaneChanging(v, spaceAheadLeft, spaceBehindLeft);
            }

            if (canChange) {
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

    // --- INTENTION LOGIC ---
    private boolean wantsToChangeLane(Vehicle v, int distanceToAhead, Vehicle vehicleAhead) {

        // 1. Blocked by an obstacle
        int criticalDist = v.getSpeed() + 1;
        if (distanceToAhead <= criticalDist) {
            return true;
        }

        // 2. Blocked by a slower vehicle
        if (vehicleAhead != null && vehicleAhead.getSpeed() < v.getSpeed()) {
            return true;
        }

        return false;
    }

    // --- DECISION LOGIC ---
    private boolean rationalLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        return spaceAhead >= (v.getSpeed() + v.getAcceleration() + 1) &&
                spaceBehind >= (v.getMaxSpeed() + 1);
    }


    private boolean forceLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        // The Aggressive driver accepts that the vehicle behind them is very close
        return spaceAhead >= (v.getSpeed() + v.getAcceleration() + 1) &&
                spaceBehind >= v.getSpeed(); // Reduced safety margin
    }

    // --- UTILITY READ METHODS ---
    private int getSpaceAhead(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos + d) % length].isObstacle()) return d - 1;
        }
        return length;
    }

    private Vehicle getVehicleAhead(Grid grid, int lane, int pos, int dist) {
        if (dist >= grid.getLength()) return null;
        // Add +1 to target the cell AFTER the empty space
        return grid.getCells()[lane][(pos + dist + 1) % grid.getLength()].getVehicle();
    }

    private int getSpaceBehind(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos - d + length) % length].isObstacle()) return d - 1;
        }
        return length;
    }
}