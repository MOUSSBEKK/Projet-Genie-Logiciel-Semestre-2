package modele;

import java.io.Serializable;

public class Cell implements Serializable {
    private static final long serialVersionUID = 1L;
    private int x;
    private int y;
    // On remplace le booléen par l'objet Vehicule lui-même
    private Vehicle vehiclePresent;
    private int maxSpeed;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.vehiclePresent = null; // La case est vide au départ
        this.maxSpeed = 5;
    }


    public boolean isVehicule() {
        return this.vehiclePresent != null;
    }

    
    public void setVehicule(Vehicle v) {
        this.vehiclePresent = v;
    }

    public Vehicle getVehicule() {
        return this.vehiclePresent;
    }


    public int getMaxSpeed() { return this.maxSpeed; }

    public void setMaxSpeed(int newSpeed) {
        this.maxSpeed = newSpeed;
    }


    public int getX() { return x; }
    public int getY() { return y; }
}