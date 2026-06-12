package modele.rules;

import modele.*;

/**
 * Vehicle removal rule ("Garbage Collector" of the simulation actors).
 * Monitors cells of type {@link CellType#EXIT} and marks vehicles that have 
 * reached them as exited, so that they are not copied 
 * into the future grid by the {@link MovementRule}.
 */
public class ExitRule implements Rule {
    
    /**
     * Identifies if a vehicle is on an exit cell.
     * If so (and if it is indeed the front of the long vehicle that crossed the exit),
     * its `exited` flag is set to true.
     *
     * @param currentGrid The current simulation grid.
     * @param nextGrid    Unused here.
     * @param x           Longitudinal position.
     * @param y           Current lane.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        // If the cell is an exit and contains a vehicle
        if (cell.getType() == CellType.EXIT && cell.isVehicle()) {
            Vehicle v = cell.getVehicle();

            // ⭐ LONG VEHICLES SAFETY: Head Filter ⭐
            if (v.getX() != x || v.getY() != y) return;

            // We do not destroy the currentGrid! We just mark the vehicle for the MovementRule
            v.setExited(true);
        }
    }
}