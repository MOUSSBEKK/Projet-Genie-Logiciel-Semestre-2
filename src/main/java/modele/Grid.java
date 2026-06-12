package modele;

import java.io.Serializable;

/**
 * Represents the complete simulation grid (cellular automaton).
 * Manages a two-dimensional matrix of cells (length x number of lanes)
 * and handles the addition/removal of different types of vehicles.
 */
public class Grid implements Serializable {
    private static final long serialVersionUID = 1L;
    private int length;       // Road length
    private int laneCount;    // Number of lanes
    private Cell[][] cells;   // The matrix (Cellular automaton)

    /**
     * Initializes a new grid with a given length and number of lanes.
     * The grid is filled with empty cells by default.
     *
     * @param length The length of the road in number of cells.
     * @param laneCount The number of lanes (vertical index).
     */
    public Grid(int length, int laneCount) {
        this.length = length;
        this.laneCount = laneCount;
        // Initialization of the 2D array [Lanes][Length]
        this.cells = new Cell[laneCount][length];
        reset(); // The grid is filled with empty cells
    }
    public int getLanes(){
        return laneCount;
    }


    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public Cell[][] getCells() {
        return cells;
    }

    public void setCells(Cell[][] cells) {
        this.cells = cells;
    }


    public void placeCar(int lane, int pos, int speed) {
        if (isValidPosition(lane, pos)) {
            Car car = new Car(pos, lane, speed);
            addVehicleToCells(car);
        }
    }

    public void placeTruck(int lane, int pos, int speed) {
        if (isValidPosition(lane, pos)) {
            Truck truck = new Truck(pos, lane, speed);
            addVehicleToCells(truck);
        }
    }

    public void placeBus(int lane, int pos, int speed) {
        if (isValidPosition(lane, pos)) {
            Bus bus = new Bus(pos, lane, speed);
            addVehicleToCells(bus);
        }
    }

    // Internal utility method to centralize the cell occupation logic
    private void addVehicleToCells(Vehicle newVehicle) {
        int pos = newVehicle.getX();
        int lane = newVehicle.getY();
        int L = newVehicle.getLength();

        for (int i = 0; i < L; i++) {
            int idx = pos - i;
            if (idx < 0) break; // Do not write outside the grid (start of the road)
            this.cells[lane][idx].setVehicle(newVehicle);
        }
    }

    public void removeCar(int lane, int pos) {
        if (isValidPosition(lane, pos)) {
            Vehicle v = this.cells[lane][pos].getVehicle();
            if (v == null) return;

            int vehiclePos = v.getX();
            int L = v.getLength();

            for (int i = 0; i < L; i++) {
                int idx = vehiclePos - i;
                if (idx < 0) break;
                // Ensure that only THE reference of THIS vehicle is removed
                // (useful in case cells overlap due to a bug)
                if (this.cells[lane][idx].getVehicle() == v) {
                    this.cells[lane][idx].setVehicle(null);
                }
            }
        }
    }

    // --- UTILITIES ---
    public void reset() {
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                // The Cell constructor already initializes vehiclePresent to null
                this.cells[lane][pos] = new Cell(pos, lane);
            }
        }
    }

    // Minor method to streamline coordinate checks (if lane >= 0...)
    private boolean isValidPosition(int lane, int pos) {
        return lane >= 0 && lane < laneCount && pos >= 0 && pos < length;
    }
}