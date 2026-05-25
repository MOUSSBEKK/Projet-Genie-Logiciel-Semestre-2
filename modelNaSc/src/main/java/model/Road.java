package model;

public class Road {
    private int length;
    private int laneCount;
    private int maxSpeed;
    private Cell[][] cells;

    public Road(int laneCount, int length, int maxSpeed, double brakeProb){
        this.laneCount = laneCount;
        this.length = length;
        this.maxSpeed = maxSpeed;
        this.cells = new Cell[laneCount][length];

        for (int i = 0; i<laneCount; i++){
            for (int j = 0 ; j<length ; j++){
                cells[i][j] = new Cell(brakeProb);
            }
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

    public Cell[][] getCells() {
        return cells;
    }

    public void setCells(Cell[][] cells) {
        this.cells = cells;
    }

    public void placeCar(int lane, int pos, int speed){
        if(cells[lane][pos].isEmpty()){
            cells[lane][pos].setEmpty(false);
            cells[lane][pos].setSpeed(speed);
        }
    }

    public void reset(){
        for (int i = 0; i<laneCount; i++){
            for (int j = 0; j<length; j++){
                cells[i][j].setEmpty(true);
                cells[i][j].setSpeed(0);
            }
        }

    }

    /**
     * fills the road with equally spaced cars
     * @param carCount number of cars to add
     * @param lane lane to fill
     */
    public void fill(int lane, int carCount){
        reset();
        double space = (double) length / carCount;

        for (int i = 0; i < carCount; i++) {
            placeCar(lane,(int) Math.round(i * space) % length, 0);
        }
    }

    /**
     * Method to calculate the distance to the next car for the slowDown() method of cells
     * @param lane lane of the current car
     * @param pos position of current car
     * @return the distance to the next car, the length of the cells array if there is none
     */
    private int distanceToNextCar(int lane, int pos){
        for (int i=1; i<length; i++){
            if(!cells[lane][(pos + i) % length].isEmpty()){
                return i;
            }
        }
        return length; // returns length if no other car is found
    }

    /**
     * Method to calculate the distance to the prev car
     * @param lane lane of the current car
     * @param pos position of current car
     * @return the distance to the prev car, the length of the cells array if there is none
     */
    private int distanceToPrevCar(int lane, int pos){
        for (int i=1; i<length; i++){
            if(!cells[lane][(pos - i) % length].isEmpty()){
                return i;
            }
        }
        return length; // returns length if no other car is found
    }

    /**
     * A complete step of the sim using the 4 rules
     */
    public void step(){
        Cell[][] next = new Cell[laneCount][length];
        for (int i = 0; i < laneCount; i++){
            for (int j=0; j<length; j++){
                next[i][j] = new Cell(cells[i][j].getBrakeProb());
            }
        }

        for (int i = 0; i < laneCount; i++){
            for (int j=0; j<length; j++){
                if(!cells[i][j].isEmpty()){
                    cells[i][j].accelerate(maxSpeed);
                    cells[i][j].slowDown(distanceToNextCar(i,j));
                    cells[i][j].randomize();

                    int newPos = (j + cells[i][j].getSpeed()) % length;
                    next[i][newPos].setEmpty(false);
                    next[i][newPos].setSpeed(cells[i][j].getSpeed());
                }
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
        sb.repeat('=',length);
        sb.append('\n');
        for (int i = 0; i < laneCount; i++){
            for (int j=0; j<length; j++){
                if (cells[i][j].isEmpty()) {
                    sb.append('.');
                } else {
                    sb.append(cells[i][j].getSpeed());
                }
            }
            if(i < laneCount-1){
                sb.append('\n');
            }
        }
        sb.append('\n');
        sb.repeat('=',length);
        return sb.toString();
    }
}
