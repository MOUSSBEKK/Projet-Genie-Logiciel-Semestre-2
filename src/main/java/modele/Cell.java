package modele;

import java.io.Serializable;

/**
 * Represents an individual cell within the simulation grid.
 * A cell has coordinates (x,y), can contain a vehicle,
 * and is of a certain type (e.g., road, wall, grass).
 */
public class Cell implements Serializable {
    private static final long serialVersionUID = 1L;
    private int x;
    private int y;
    private Vehicle vehiclePresent;
    private int maxSpeed;
    // Cell type
    private CellType type;

    /**
     * Creates a new cell at the given coordinates.
     * By default, the cell is empty, its default maximum speed is 5,
     * and its type is {@link CellType#ROAD}.
     *
     * @param x The longitudinal coordinate (position on the lane).
     * @param y The lateral coordinate (lane number).
     */
    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.vehiclePresent = null; // The cell is empty at the start
        this.maxSpeed = 5;
        this.type = CellType.ROAD; // Default road so as not to break existing code
    }

    /**
     * @return The type of the cell (road, grass, etc.).
     */
    public CellType getType() { return type; }

    /**
     * Modifies the type of the cell.
     * @param type The new type of the cell.
     */
    public void setType(CellType type) { this.type = type; }

    /**
     * Indicates whether a vehicle is currently present on this cell.
     * @return true if a vehicle is present, false otherwise.
     */
    public boolean isVehicle() {
        return this.vehiclePresent != null;
    }

    /**
     * Allows rules to treat walls/grass or an existing vehicle as an obstacle.
     * @return true if the cell is occupied by a vehicle or if it is a wall/grass, false otherwise.
     */
    public boolean isObstacle() {
        return this.isVehicle() || this.type == CellType.WALL || this.type == CellType.GRASS;
    }
    
    public boolean isExit() {
        return this.type == CellType.EXIT;
    }

    /**
     * Places a vehicle on this cell.
     * @param v The vehicle to place.
     */
    public void setVehicle(Vehicle v) {
        this.vehiclePresent = v;
    }

    /**
     * @return The vehicle currently present on the cell, or null if it is empty.
     */
    public Vehicle getVehicle() {
        return this.vehiclePresent;
    }

    /**
     * Returns the speed of the vehicle present on the cell.
     * @return The speed of the vehicle, or 0 if no vehicle is present.
     */
    public int getMaxSpeed() {
        if (this.vehiclePresent != null) {
            return this.vehiclePresent.getSpeed();
        }
        return 0;
    }

    public void setMaxSpeed(int speed) {
        if (this.vehiclePresent != null) {
            this.vehiclePresent.setSpeed(speed);
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
}