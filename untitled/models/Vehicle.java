import java.util.Random;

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
    private int x ;
    private int y;
    private int acceleration;
    private int deceleration;
    private Random random = new Random();



    public Vehicle(int currentSpeed, int maxSpeed, float reactionTime, float obedienceRate, Behavior behavior, VehicleType type, VehicleState state , int x , int y , int acceleration , int deceleration) {
        counter++;
        this.id = counter;
        this.currentSpeed = currentSpeed;
        this.maxSpeed = maxSpeed;
        this.reactionTime = reactionTime;
        this.obedienceRate = obedienceRate;
        this.behavior = behavior;
        this.type = type;
        this.state = state;
        this.x = x;
        this.y = y;
        this.acceleration = acceleration;
        this.deceleration = deceleration;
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



    // RAJOUTER DES TEMPS DE REACTION ETC...

    public int calculateSafeAccelerationDistance(){

        return this.currentSpeed + this.acceleration +1; //  le  + 1 cest de la marge
    }


    public int calculateSafeKeepingDistance(){

        return this.currentSpeed +1;
    }


    public int calculateSafeDecelerationDistance(){

        return this.currentSpeed;
    }



    public void calculateNextSpeed( int distanceToAhead ){
        int L_sa = calculateSafeAccelerationDistance(); // distance dacceleration safe
        int L_sk = calculateSafeKeepingDistance() ; // distance pour garder sa vitesse
        int L_sd = calculateSafeDecelerationDistance(); // distance pour commencer le freinage

        int nextSpeed = this.currentSpeed;
        boolean itbrakes = false;


        if ( distanceToAhead >= L_sa){
            nextSpeed = Math.min(this.currentSpeed + this.acceleration , this.maxSpeed);
        }
        else if ( distanceToAhead >= L_sk && distanceToAhead < L_sa){

            nextSpeed = currentSpeed;
        }
        else if ( distanceToAhead >= L_sd && distanceToAhead < L_sk){

            nextSpeed = Math.max(this.currentSpeed - this.acceleration , 0 );
            itbrakes = true;
        }
        else if ( distanceToAhead < L_sd){
            nextSpeed = 0;
            itbrakes = true;

        }
        double probabilityR = 0.05;

        if ( this.behavior == behavior.CALM){
            probabilityR = 0.02;
        }
        else if ( this.behavior == behavior.DISTRACTED){
            probabilityR = 0.10;
        }
        else if ( this.behavior == behavior.PANICKED){
            probabilityR = 0.15;
        }
        else if ( this.behavior == behavior.CRAZY){
            probabilityR = 0.35;
        }

        if (!itbrakes && random.nextDouble() < probabilityR){

            nextSpeed = Math.max(nextSpeed - this.acceleration , 0);
        }

        this.currentSpeed = nextSpeed;


        if ( this.currentSpeed == 0){
            this.state = VehicleState.STOPPED;
        }else{
            this.state = VehicleState.GOOD_CONDITION;
        }

    }



    public boolean wantsToChangeLane(int distanceToAhead){

        boolean isSlowerThanMax = this.currentSpeed < this.maxSpeed;
        int L_sa = calculateSafeAccelerationDistance() ; // distance dacceleration safe

        boolean isBlockedAhead = distanceToAhead < L_sa;

        return isSlowerThanMax && isBlockedAhead;

    }


    public boolean  rationalLaneChanging(int spaceAheadInNewLane , int spaceBehindInNewLane){

        int L_sa_front = calculateSafeAccelerationDistance();
        boolean isSafeAhead = spaceAheadInNewLane >= L_sa_front;

        int L_sk_back = this.maxSpeed + 1;
        boolean isSafeBehind = spaceBehindInNewLane >= L_sk_back;

        return isSafeAhead && isSafeBehind;

    }


    public boolean forceLaneChanging(int spaceAheadInNewLane , int spaceBehindInNewLane){
        int L_sa_front = calculateSafeAccelerationDistance();
        boolean isSafeAhead = spaceAheadInNewLane >= L_sa_front;

        int L_sk_back = this.maxSpeed +1;
        int L_sd_back = this.maxSpeed;

        boolean isForcedButNotDeadly = spaceBehindInNewLane >= L_sd_back && spaceBehindInNewLane < L_sk_back;

        return isSafeAhead && isForcedButNotDeadly;
        

    }












    @Override

    public String toString(){
        return " Vehicle id : " + id + "current speed : " + currentSpeed + " state of the car " + state + " behavior of the driver" + behavior;
    }

}