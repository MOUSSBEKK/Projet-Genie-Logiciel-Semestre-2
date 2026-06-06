package modele;

public class Acceleration implements Rule {
    
    @Override
    public void apply(Grid grid, int positionX, int positionY){

        Cell cell = grid.getCells()[positionY][positionX];
        Vehicle vehicle = cell.getVehicule();

        if(vehicle != null ){
            int newSpeed = vehicle.getSpeed();
            if(newSpeed < cell.getMaxSpeed()){
                newSpeed++;
                vehicle.setSpeed(newSpeed);
            }
        }

    }

}
