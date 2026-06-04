package modele;

public class Movement implements Rule {

    @Override
    public void apply(Grid grid, int positionX, int positionY){

        Cell cell = grid.getCells()[positionY][positionX];
        Vehicle vehicle = cell.getVehicule();

        if(vehicle != null ){

            int newX = vehicle.getX() + vehicle.getSpeed();

            newX = newX % grid.getLength();
            vehicle.setX(newX);

        }

    }
    
}
