package modele;

/**
 * Represents a Truck in the simulation.
 * A truck is an intermediate vehicle (2 cells) with a limited maximum speed.
 */
public class Truck extends Vehicle {
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new Truck at the specified coordinates with an initial speed.
     * Default characteristics are: length = 2, max speed = 3, acceleration = 1.
     *
     * @param x     Initial horizontal position (cell on the lane).
     * @param y     Initial vertical position (lane number).
     * @param speed Initial speed of the truck.
     */
    public Truck(int x, int y, int speed) {
        // length = 2, maxSpeed = 3 (81 km/h), acceleration = 1
        super(x, y, speed, 2, 3, 1);
    }
}