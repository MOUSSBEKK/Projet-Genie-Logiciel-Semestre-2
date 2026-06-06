package modele;

public class Deceleration implements Rule {

    @Override
    public void apply(Grid grid, int positionX, int positionY){

        Cell cell = grid.getCells()[positionY][positionX];
        Vehicle vehicle = cell.getVehicule();

        if(vehicle != null ){

            int newSpeed = vehicle.getSpeed();
            int distance = grid.distanceNextCar(cell);

            if (newSpeed > distance){
                vehicle.setSpeed(distance);
            }

        }

    }
    
}