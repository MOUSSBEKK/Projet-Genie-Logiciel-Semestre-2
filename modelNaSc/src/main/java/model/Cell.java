package model;

import java.util.Random;

public class Cell {
    // maxSpeed will be an attribute of the road
    private int speed;
    // A cell is either empty or contains one car
    private CellType type;
    // Corresponds to the randomization step : probability that the car speed will decrement at each update
    private double brakeProb;
    // for randomization, shared for mem usage
    private static final Random random = new Random();

    public Cell(CellType type, int speed, double brakeProb){
        this.type = type;
        this.speed=speed;
        this.brakeProb = brakeProb;
    }
    public Cell(double brakeProb){
        this(CellType.EMPTY, 0, brakeProb);
    }

    public boolean isEmpty(){
        return this.type == CellType.EMPTY;
    }
    public void setEmpty(boolean empty){
        this.type = empty ? CellType.EMPTY : CellType.FILLED_WITH_CAR;
    }

    public CellType getType() {
        return this.type;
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

    public void randomize(){
        if(type != CellType.EMPTY && speed>0 && random.nextFloat()<brakeProb){
            speed--;
        }
    }

    @Override
    public String toString(){
        String state = type.getDescription();
        return speed + " ; " + state;
    }
}
