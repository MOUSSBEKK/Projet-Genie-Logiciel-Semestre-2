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
}
