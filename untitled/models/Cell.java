public class Cell {


    private int x;
    private int y;
    private boolean isRoad;
    private Direction flowDirection;
    private Vehicle currentVehicle;
    private TrafficSensor sensor;
    private VariableMessageSign vms;



    public Cell(int x, int y, boolean isRoad, Direction flowDirection) {
        this.x = x;
        this.y = y;
        this.isRoad = isRoad;
        this.flowDirection = flowDirection;
        this.currentVehicle = null;
        this.sensor = null;
        this.vms = null;
    }


    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isRoad() {
        return isRoad;
    }

    public Direction getFlowDirection() {
        return flowDirection;
    }

    public Vehicle getCurrentVehicle() {
        return currentVehicle;
    }

    public TrafficSensor getSensor() {
        return sensor;
    }

    public VariableMessageSign getVms() {
        return vms;
    }



    public void setRoad(boolean road) {
        isRoad = road;
    }

    public void setFlowDirection(Direction flowDirection) {
        this.flowDirection = flowDirection;
    }

    public void setCurrentVehicle(Vehicle currentVehicle) {
        this.currentVehicle = currentVehicle;
    }

    public void setSensor(TrafficSensor sensor) {
        this.sensor = sensor;
    }

    public void setVms(VariableMessageSign vms) {
        this.vms = vms;
    }



    @Override
    public String toString() {
        return "Cell{" + "x=" + x + ", y=" + y + ", isRoad=" + isRoad;
    }
}