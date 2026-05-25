
import java.util.Random;

public class Cell {
    // maxSpeed will be an attribute of the road
    private int speed;
    // A cell is either empty or contains one car
    private boolean isEmpty;
    // Corresponds to the randomization step : probability that the car speed will decrement at each update
    private double brakeProb;
    // for randomization, shared for mem usage
    private static final Random random = new Random();

    private Vehicle vehicle;


    public Cell(boolean isEmpty, int speed, double brakeProb){
        this.isEmpty =isEmpty;
        this.speed=speed;
        this.brakeProb = brakeProb;
        this.vehicle = null;
    }
    public Cell(double brakeProb){
        this(true,0,brakeProb);
    }

    public boolean isEmpty(){
        return this.vehicle == null;
    }
    public void setEmpty(boolean empty){
        this.isEmpty = empty;
    }

    public double getBrakeProb() {
        return brakeProb;
    }

    public void setBrakeProb(double brakeProb) {
        this.brakeProb = brakeProb;
    }

    public int getSpeed(){
        return this.speed;
    }
    public void setSpeed(int newSpeed){
        this.speed = Math.max(newSpeed, 0);
    }

    public void accelerate(int maxSpeed){
        if(this.speed+1 <= maxSpeed){
            setSpeed(this.speed+1);
        }
    }
    public void slowDown(int distance){
        if(speed>=distance){
            setSpeed(distance-1);
        }
    }

    public Vehicle getVehicle(){
        return this.vehicle;
    }

    public void setVehicle(Vehicle vehicle){
        this.vehicle = vehicle;
    }


    public void randomize(){
        if(!isEmpty && speed>0 && random.nextFloat()<brakeProb){
            speed--;
        }
    }

    @Override
    public String toString(){
        String state="";
        if (this.isEmpty){
            state = "empty";
        }else{
            state = "filled";
        }
        return speed + " ; " + state;
    }
}