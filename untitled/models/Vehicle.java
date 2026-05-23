public abstract class Vehicle {

    private static int counter = 0;
    private int id;
    private int currentSpeed;
    private int maxSpeed;
    private float reactionTime;
    private float obedienceRate;
    private Behavior behavior;
    private VehicleType type;
    private VehicleState state;


    public Vehicle(int currentSpeed, int maxSpeed, float reactionTime, float obedienceRate, Behavior behavior, VehicleType type, VehicleState state) {
        counter++;
        this.id = counter;
        this.currentSpeed = currentSpeed;
        this.maxSpeed = maxSpeed;
        this.reactionTime = reactionTime;
        this.obedienceRate = obedienceRate;
        this.behavior = behavior;
        this.type = type;
        this.state = state;
    }


    public abstract int getLengthInCells();   // a chnager en fonction de longueur du vehicule choisis Ex : camion 2 CASES par exemple


    public int getId() {
        return id;
    }

    public int getCurrentSpeed() {
        return currentSpeed;
    }

    public void setCurrentSpeed(int currentSpeed) {
        this.currentSpeed = currentSpeed;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(int maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public float getReactionTime() {
        return reactionTime;
    }

    public void setReactionTime(float reactionTime) {
        this.reactionTime = reactionTime;
    }

    public float getObedienceRate() {
        return obedienceRate;
    }

    public void setObedienceRate(float obedienceRate) {
        this.obedienceRate = obedienceRate;
    }

    public Behavior getBehavior() {
        return behavior;
    }

    public void setBehavior(Behavior behavior) {
        this.behavior = behavior;
    }

    public VehicleType getType() {
        return type;
    }

    public void setType(VehicleType type) {
        this.type = type;
    }

    public VehicleState getState() {
        return state;
    }

    public void setState(VehicleState state) {
        this.state = state;
    }


    @Override

    public String toString(){
        return " Vehicle id : " + id + "current speed : " + currentSpeed + " state of the car " + state + " behavior of the driver" + behavior;
    }

}