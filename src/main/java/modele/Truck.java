package modele;

public class Truck extends Vehicle {
    private static final long serialVersionUID = 1L;

    public Truck(int x, int y, int speed) {
        // length = 2, maxSpeed = 3 (81 km/h), acceleration = 1
        super(x, y, speed, 2, 3, 1);
    }
}