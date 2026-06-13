package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Rule managing the return of vehicles to the right lanes (slower lanes).
 * In accordance with traffic laws (in many countries), if the right lane is free
 * and there is no danger (vehicle approaching quickly from behind), the vehicle moves back to the right.
 */
public class RabattementRule implements Rule {

    /**
     * Applies the lane return logic.
     * If the lane to the right of the current lane is accessible and safe
     * (sufficient space ahead and behind), the vehicle is assigned to it.
     *
     * @param currentGrid The current simulation grid.
     * @param nextGrid    Unmodified here.
     * @param x           Current longitudinal position.
     * @param y           Index of the current lane.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();

        // Head Filter
        if (v.getX() != x) return;
        if (v.getY() !=y) return;

        int rightLane = y + 1;

        // 1. Border check
        if (rightLane >= currentGrid.getCells().length) return;

        // 2. Side space check
        if (!isSideClear(currentGrid, rightLane, x, v.getLength())) return;

        // 3. Traffic analysis on the right lane
        int spaceAheadRight = getSpaceAhead(currentGrid, rightLane, x);

        int rearPos = (x - v.getLength() + 1 + currentGrid.getLength()) % currentGrid.getLength();
        int spaceBehindRight = getSpaceBehind(currentGrid, rightLane, rearPos);

        // 4. Decision: Try a rational and safe lane return first
        boolean canChange = rationalLaneChanging(v, spaceAheadRight, spaceBehindRight);

        // If it is denied, the Aggressive driver forces the return (cutting someone off)
        if (!canChange && v.getBehavior() == Vehicle.Behavior.AGRESSIVE) {
            canChange = forceLaneChanging(v, spaceAheadRight, spaceBehindRight);
        }

        if (canChange) {
            v.setY(rightLane);
        }
    }

    private boolean isSideClear(Grid grid, int lane, int pos, int length) {
        for (int i = 0; i < length; i++) {
            int idx = (pos - i + grid.getLength()) % grid.getLength();
            if (grid.getCells()[lane][idx].isObstacle()) return false;
        }
        return true;
    }

    // --- DECISION LOGIC ---
    private boolean rationalLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        int safeDistanceFront = v.getSpeed() + 1;
        boolean isSafeAhead = spaceAhead >= safeDistanceFront;

        // A safe distance at the rear is required so as not to cause inconvenience
        int safeDistanceBack = Math.max(v.getSpeed(), 2);
        boolean isSafeBehind = spaceBehind >= safeDistanceBack;

        return isSafeAhead && isSafeBehind;
    }

    /**
     * Forcing rule to return to the right lane.
     * The crazy driver just ensures they do not rear-end the car ahead of them.
     * They will aggressively cut back into the lane even if they completely cut off the vehicle behind.
     */
    private boolean forceLaneChanging(Vehicle v, int spaceAhead, int spaceBehind) {
        // As long as the cell is not physically occupied, they merge.
         return spaceAhead >= v.getSpeed() && spaceBehind >= 1;
    }

    // --- UTILITY READ METHODS ---
    private int getSpaceAhead(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos + d) % length].isObstacle()) return d - 1;
        }
        return length;
    }

    private int getSpaceBehind(Grid grid, int lane, int pos) {
        int length = grid.getLength();
        for (int d = 1; d <= length; d++) {
            if (grid.getCells()[lane][(pos - d + length) % length].isObstacle()) return d - 1;
        }
        return length;
    }
}