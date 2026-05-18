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
        this.speed = Math.max(newSpeed, 0);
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

    @Override

    String toString(){
        String s ="";
        String state="";
        if (this.isEmpty){
            state = "empty";
        }else{
            state = "filled";
        }
        return " This cell have a speed of" + speed + "and its state is " + state;
    }
}
