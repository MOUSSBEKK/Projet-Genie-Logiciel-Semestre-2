package modele.rules;

import modele.Cell;
import modele.CellType;
import modele.Grid;
import modele.Vehicle;



public class BreakingRule implements Rule {


    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {

        double prob = Math.random();


            Cell cell = currentGrid.getCells()[y][x];
            if (!cell.isVehicle()) return;

            Vehicle v = cell.getVehicle();
            if (v == null) return;

            if ( v.getState() == Vehicle.VehicleState.BREAK){
                v.setSpeed(v.getSpeed() - 2);
            }
            if ( prob < 0.00001) {

                if (v.getState() == Vehicle.VehicleState.GOOD_CONDITION) {
                    v.setState(Vehicle.VehicleState.BREAK);
                }

            }

    }
}
