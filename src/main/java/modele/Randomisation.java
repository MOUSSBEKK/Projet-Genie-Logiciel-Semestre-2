package modele;

public class Randomisation implements Rule {

    private double probaFreinage = 0.2;

    @Override
    public void apply(Grid grid, int positionX, int positionY){

        Cell cell = grid.getCells()[positionY][positionX];
        Vehicle vehicle = cell.getVehicule();

        if(vehicle != null ){

            int newSpeed = vehicle.getSpeed();

            if (newSpeed > 0 && Math.random() < this.probaFreinage) { 
                newSpeed--;
                vehicle.setSpeed(newSpeed);
            }
        }

    }

    public void setProbaFreinage(double proba) {
        this.probaFreinage = proba;
    }
    
}
