package modele;

/**
 * Represents a Car in the simulation.
 * A car is a short vehicle (1 cell) that can reach the highest maximum speed.
 */
public class Car extends Vehicle {
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new Car at the specified coordinates with an initial speed.
     * Default characteristics are: length = 1, max speed = 5, acceleration = 1.
     *
     * @param x     Initial horizontal position (cell on the lane).
     * @param y     Initial vertical position (lane number).
     * @param speed Initial speed of the car.
     */
    public Car(int x, int y, int speed) {

        // length = 1, maxSpeed = 5 (135 km/h), acceleration = 1
        super(x, y, speed, 1, 5, 1);
    }
}