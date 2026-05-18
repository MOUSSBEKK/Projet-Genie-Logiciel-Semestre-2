package model;

public class Cell {
    // maxSpeed will be an attribute of the road
    private int speed;
    // A cell is either empty or contains one car
    private boolean isEmpty;

    public Cell(){
        this.isEmpty =true;
        this.speed=0;
    }

    public boolean isEmpty(){
        return this.isEmpty;
    }
    public void setEmpty(boolean empty){
        this.isEmpty = empty;
    }

    public int getSpeed(){
        return this.speed;
    }
    public void setSpeed(int newSpeed){
        if(newSpeed<0){
            this.speed=0;
        }
        else {
            this.speed = newSpeed;
        }
    }

    public void accelerate(int maxSpeed){
        if(this.speed+1 <= maxSpeed){
            setSpeed(this.speed+1);
        }
    }
    public void slowDown(int distance){
        if(speed>distance){
            setSpeed(distance);
        }
    }
}
