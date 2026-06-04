package modele;

import java.io.Serializable;

public class Cell implements Serializable {
    private static final long serialVersionUID = 1L;

    private int x;
    private int y;
    // On remplace le booléen par l'objet Vehicule lui-même
    private Vehicle vehiclePresent;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.vehiclePresent = null; // La case est vide au départ
    }

    // --- L'intégration avec la nouvelle classe Vehicule ---


    public boolean isVehicule() {
        return this.vehiclePresent != null;
    }


    public void setVehicule(Vehicle v) {
        this.vehiclePresent = v;
    }


    public Vehicle getVehicule() {
        return this.vehiclePresent;
    }

    // --- On adapte getMaxSpeed pour lire la vitesse du véhicule s'il existe ---

    public int getMaxSpeed() {
        if (this.vehiclePresent != null) {
            return this.vehiclePresent.getSpeed();
        }
        return 0; // Pas de voiture = pas de vitesse
    }

    public int getX() { return x; }
    public int getY() { return y; }

    // À rajouter dans Cell.java pour que la Simulation puisse modifier la vitesse
    public void setMaxSpeed(int speed) {
        if (this.vehiclePresent != null) {
            this.vehiclePresent.setSpeed(speed);
        }
    }
}