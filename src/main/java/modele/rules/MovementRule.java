package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;
import modele.CellType;

/**
 * Rule managing the actual movement of vehicles on the grid.
 * Builds the future state by placing the vehicle (along with its entire length)
 * on its new cell. Validates the absence of collisions
 * and handles lane-change rollbacks in case the target lane turns out to be occupied in the future.
 */
public class MovementRule implements Rule {
    /**
     * Applies the final movement rule.
     * Records the newly calculated position of the vehicle in the future physical grid (nextGrid)
     * while verifying that placement is possible for the full length of the vehicle.
     *
     * @param currentGrid The current simulation grid.
     * @param nextGrid    The next state grid, onto which vehicles are concretely moved.
     * @param x           Current longitudinal position.
     * @param y           Current lane.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell currentCell = currentGrid.getCells()[y][x];
        if (!currentCell.isVehicle()) return;

        Vehicle v = currentCell.getVehicle();

        // LONG VEHICLES SAFETY: The vehicle is only processed by its head
        if (v.getX() != x) return;

        // EXIT SAFETY: If the vehicle is already marked as exited, we stop
        if (v.isExited()) return;

        int length = currentGrid.getLength();
        int targetLane = v.getY(); // Requested lane (potentially modified by the lane change rule)
        int requestedSpeed = v.getSpeed();

        // 1. TRAJECTORY VERIFICATION ON THE TARGET LANE
        int safeDistance = 0;
        boolean collisionDetected = false;

        for (int d = 1; d <= requestedSpeed; d++) {
            int checkX = (x + d) % length;

            // Case A: Obstacle (wall, grass, car) -> We stop BEFORE the cell
            if (nextGrid.getCells()[targetLane][checkX].isObstacle()) {
                collisionDetected = true;
                break;
            }

            // The cell is valid, we add it to the travelable distance
            safeDistance++;

            // Case B: Exit -> We stop ON the cell (we do not go any further)
            if (nextGrid.getCells()[targetLane][checkX].isExit()) {
                break;
            }
        }

        // 2. CONFLICT MANAGEMENT AND SAFE FALLBACK TO THE ORIGINAL LANE
        if (collisionDetected) {
            // If the issue occurred during a lane change, we return to the starting lane
            if (targetLane != y) {
                v.setY(y);
                targetLane = y;

                // We entirely recalculate the available trajectory on the original lane
                safeDistance = 0;
                for (int d = 1; d <= requestedSpeed; d++) {
                    int checkX = (x + d) % length;

                    if (nextGrid.getCells()[targetLane][checkX].isObstacle()) {
                        break;
                    }

                    safeDistance++;

                    if (nextGrid.getCells()[targetLane][checkX].isExit()) {
                        break;
                    }
                }
            }
        }

        // We apply the validated final speed (limited by an obstacle or an exit)
        v.setSpeed(safeDistance);
        int newX = (x + v.getSpeed()) % length;

        // 3. PLACEMENT OF THE ENTIRE BODY IN THE FUTURE GRID (nextGrid)

        for (int i = 0; i < v.getLength(); i++) {
            
            int bodyX = (newX - i + length)%length;
            if(bodyX>length && nextGrid.getCells()[targetLane][length-1].getType() == CellType.EXIT){
                bodyX = length-1;
            }
            else{
                bodyX = bodyX %length;
            }
            nextGrid.getCells()[targetLane][bodyX].setVehicle(v);
        }

        // 4. LOGICAL COORDINATES UPDATE
        v.setX(newX);
    }
}