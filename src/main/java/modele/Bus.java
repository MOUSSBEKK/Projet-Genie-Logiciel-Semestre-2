
package modele;

public class Bus extends Vehicle {
    private static final long serialVersionUID = 1L;

    public Bus(int x, int y, int speed) {
        // length = 3, maxSpeed = 4 (108 km/h), acceleration = 1
        super(x, y, speed, 3, 4, 1);
    }
}