package model;

import java.util.Random;

public class Road {
    private int length;
    private int maxSpeed;
    private Cell[] cells;

    public Road(int length, int maxSpeed, float brakeProb){
        this.length = length;
        this.maxSpeed = maxSpeed;
        this.cells = new Cell[length];

        for (int i = 0 ; i<length ; i++){
            cells[i] = new Cell(brakeProb);
        }
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(int maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public Cell[] getCells() {
        return cells;
    }

    public void setCells(Cell[] cells) {
        this.cells = cells;
    }

    public void placeCar(int pos, int speed){
        if(cells[pos].isEmpty()){
            cells[pos].setEmpty(false);
            cells[pos].setSpeed(speed);
        }
    }

    public void reset(){
        for (int i = 0; i<length; i++){
            cells[i].setEmpty(true);
            cells[i].setSpeed(0);
        }
    }

    /**
     * fills the road with equally spaced cars
     * @param carCount number of cars to add
     */
    public void fill(int carCount){
        reset();
        int space = length/carCount;
        for (int i = 0; i<carCount; i++){
            placeCar(i*space, 0);
        }
    }


}
