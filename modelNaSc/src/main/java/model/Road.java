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

    /**
     * Helper to calculate the distance to the next car for the slowDown() method of cells
     * @param pos position of current car
     * @return the distance to the next car, the length of the cells array if there is none
     */
    private int distanceToNextCar(int pos){
        for (int i=0; i<length; i++){
            if(!cells[(pos + i) % length].isEmpty()){
                return i;
            }
        }
        return length; // returns length if no other car is found
    }

    /**
     * A complete step of the sim using the 4 rules
     */
    public void step(){
        // Create a new array to avoid updates based on already moved cars
        Cell[] next = new Cell[length];
        for (int i=0; i<length; i++){
            Cell c = cells[i];
            next[i]= new Cell(c.isEmpty(),c.getSpeed(),c.getBrakeProb());
        }

        for (int i=0; i<length; i++){
            if(!cells[i].isEmpty()){
                next[i].accelerate(maxSpeed);
                next[i].slowDown(distanceToNextCar(i));
                next[i].randomize();

                int newPos = (i+next[i].getSpeed()) % length;
                next[newPos].setEmpty(false);
                next[newPos].setSpeed(next[i].getSpeed());

                next[i].setEmpty(true);
                next[i].setSpeed(0);
            }
        }
        this.cells=next;
    }

    /**
     * toString method for roads
     * Empty cells are represented as '.', and cars are represented by their speed digit
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Cell cell : cells) {
            if (cell.isEmpty()) {
                sb.append('.');
            } else {
                sb.append(cell.getSpeed());
            }
        }
        return sb.toString();
    }
}
