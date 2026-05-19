public class Vehicle {

    private static int counter = 0;
    private int id;
    private int positionInEdge;
    private float currentSpeed;
    private float desiredSpeed;
    private float reactionTime;
    private float obedienceRate;

    enum Behavior {
        CALM,
        STRESSED,
        PANICKED,
        CRAZY;
    }

    private Behavior behavior;

    public Vehicle(int positionInEdge, float currentSpeed, float desiredSpeed, float reactionTime, float obedienceRate, Behavior behavior) {
        counter += 1;
        this.id = counter;
        this.positionInEdge = positionInEdge;
        this.currentSpeed = currentSpeed;
        this.desiredSpeed = desiredSpeed;
        this.reactionTime = reactionTime;
        this.obedienceRate = obedienceRate;
        this.behavior = behavior;
    }










    


    @Override

    public String toString(){

        return " Vehicle num " + id + " in position " + positionInEdge + " has the currentspeed of " + currentSpeed + " desire to drive at the speed of " + desiredSpeed + " has a reaction time of " + reactionTime + " has an obedience rate of " + obedienceRate + " its behavior is " + behavior;

    }





    @Override

    public boolean equals( Object obj){

        if ( this == obj){
            return true;
        }

        if (!(obj instanceof Vehicle) || obj == null){
            return false;
        }

        Vehicle other = (Vehicle) obj;

        return other.id == this.id;

    }


    @Override
    public int hashCode() {
        // Use the same field(s) used in equals()
        return Integer.hashCode(id);
    }




}