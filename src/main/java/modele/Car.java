
package modele;

public class Car extends Vehicle {
    private static final long serialVersionUID = 1L;

    public Car(int x, int y, int speed) {

        // length = 1, maxSpeed = 5 (135 km/h), acceleration = 1
        super(x, y, speed, 1, 5, 1);
    }
}