package modele;

import java.io.Serializable;

/**
 * Abstract class representing a generic vehicle in the traffic simulation.
 * A vehicle has physical properties (position, speed, size, acceleration),
 * a psychological behavior (calm, distracted, etc.), and a state (in good condition, stopped).
 */
public abstract class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;

    // --- ENUMERATIONS ---
    /**
     * Defines the psychological behavior of the vehicle's driver.
     * Potentially influences movement and randomization rules.
     */
    public enum Behavior { CALM, DISTRACTED, PANICKED, CRAZY, AGRESSIVE }
    
    /**
     * Defines the current mechanical or movement state of the vehicle.
     */
    public enum VehicleState { GOOD_CONDITION, STOPPED }

    // --- PHYSICAL CONSTANTS ---
    /** 1 cell/second = 7.5 m/s = approximately 27 km/h (depending on your simulation scale) */
    private static final int KMH_PER_SPEED_UNIT = 27;

    // --- BASE ATTRIBUTES ---
    private int x;
    private int y;
    private int speed;
    private int length; // 1 for car, 2 for truck, 3 for bus

    // --- ADVANCED ATTRIBUTES (Physics & Psychology) ---
    private int maxSpeed;
    private int acceleration;
    private Behavior behavior;
    private VehicleState state;
    // Indicates if the vehicle has exited the simulation
    private boolean exited = false;

    // --- PROTECTED CONSTRUCTOR ---
    /**
     * Protected constructor called by child classes to initialize the vehicle.
     *
     * @param x            The initial longitudinal coordinate (position on the lane).
     * @param y            The initial lateral coordinate (lane number).
     * @param speed        The initial speed of the vehicle.
     * @param length       The size (in cells) occupied by this vehicle.
     * @param maxSpeed     The maximum achievable speed.
     * @param acceleration The acceleration capacity (cells per tick).
     */
    protected Vehicle(int x, int y, int speed, int length, int maxSpeed, int acceleration) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.length = length;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.behavior = Behavior.CALM;
        this.state = (speed == 0) ? VehicleState.STOPPED : VehicleState.GOOD_CONDITION;
    }


    // --- GETTERS & SETTERS (Position and Speed) ---
    /** @return The X position of the vehicle (cell on the lane). */
    public int getX() { return x; }
    /** @param x Sets the X position. */
    public void setX(int x) { this.x = x; }

    /** @return The Y position of the vehicle (lane number). */
    public int getY() { return y; }
    /** @param y Sets the Y position. */
    public void setY(int y) { this.y = y; }

    /** @return The current speed of the vehicle. */
    public int getSpeed() { return speed; }
    /**
     * Sets the current speed. Also updates the vehicle state
     * to STOPPED if immobilized, or GOOD_CONDITION if it moves again.
     * @param speed The new speed.
     */
    public void setSpeed(int speed) {
        this.speed = speed;
        if (this.speed == 0) {
            this.state = VehicleState.STOPPED;
        } else {
            this.state = VehicleState.GOOD_CONDITION;
        }
    }
    
    /** @return true if the vehicle has exited the simulation. */
    public boolean isExited() { return exited; }
    /** @param exited Sets whether the vehicle has left the simulation. */
    public void setExited(boolean exited) { this.exited = exited; }

    // ⭐ NEW: Conversion methods for display (km/h) ⭐
    /** @return Current speed converted approximately into kilometers per hour. */
    public int getSpeedKmh() {
        return speed * KMH_PER_SPEED_UNIT;
    }

    /** @return Maximum speed converted approximately into kilometers per hour. */
    public int getMaxSpeedKmh() {
        return maxSpeed * KMH_PER_SPEED_UNIT;
    }

    // --- GETTERS & SETTERS (Physical attributes) ---
    /** @return The maximum speed this vehicle can reach. */
    public int getMaxSpeed() { return maxSpeed; }
    /** @param maxSpeed Sets the maximum speed. */
    public void setMaxSpeed(int maxSpeed) { this.maxSpeed = maxSpeed; }

    /** @return The acceleration capacity per turn of the vehicle. */
    public int getAcceleration() { return acceleration; }
    /** @param acceleration Sets the acceleration capacity. */
    public void setAcceleration(int acceleration) { this.acceleration = acceleration; }

    // --- GETTERS & SETTERS (Behavior & State) ---
    /** @return The defined behavior (CALM, DISTRACTED, etc.). */
    public Behavior getBehavior() { return behavior; }
    /** @param behavior Changes the psychological behavior. */
    public void setBehavior(Behavior behavior) { this.behavior = behavior; }

    /** @return The state of the vehicle (GOOD_CONDITION, STOPPED, etc.). */
    public VehicleState getState() { return state; }
    /** @param state Updates the mechanical/movement state. */
    public void setState(VehicleState state) { this.state = state; }

    /** @return The size of the vehicle on the grid in number of cells. */
    public int getLength() {
        return length;
    }
}