package model;

public class Road {
    private int length;
    private int maxSpeed;
    private Cell[] cells;

    public Road(int length, int maxSpeed, double brakeProb){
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
        double space = (double) length / carCount;
        for (int i = 0; i < carCount; i++) {
            placeCar((int) Math.round(i * space) % length, 0);
        }
    }

    /**
     * Helper to calculate the distance to the next car for the slowDown() method of cells
     * @param pos position of current car
     * @return the distance to the next car, the length of the cells array if there is none
     */
    private int distanceToNextCar(int pos){
        for (int i=1; i<length; i++){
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
        Cell[] next = new Cell[length];
        for (int i = 0; i < length; i++){
            next[i] = new Cell(cells[i].getBrakeProb());
        }

        for (int i = 0; i < length; i++){
            if(!cells[i].isEmpty()){
                cells[i].accelerate(maxSpeed);
                cells[i].slowDown(distanceToNextCar(i));
                cells[i].randomize();

                int newPos = (i + cells[i].getSpeed()) % length;
                next[newPos].setEmpty(false);
                next[newPos].setSpeed(cells[i].getSpeed());
            }
        }
        this.cells = next;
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
