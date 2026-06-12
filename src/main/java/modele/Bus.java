package modele;

/**
 * Represents a Bus in the simulation.
 * A Bus is a long vehicle (3 cells) with a moderate maximum speed.
 */
public class Bus extends Vehicle {
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new Bus at the specified coordinates with an initial speed.
     * Default characteristics are: length = 3, max speed = 4, acceleration = 1.
     *
     * @param x     Initial horizontal position (cell on the lane).
     * @param y     Initial vertical position (lane number).
     * @param speed Initial speed of the bus.
     */
    public Bus(int x, int y, int speed) {
        // length = 3, maxSpeed = 4 (108 km/h), acceleration = 1
        super(x, y, speed, 3, 4, 1);
    }
}