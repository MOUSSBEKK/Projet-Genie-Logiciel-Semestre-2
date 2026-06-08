package modele;

/**
 * Représente un Camion dans la simulation.
 * Un camion est un véhicule intermédiaire (2 cases) avec une vitesse maximale limitée.
 */
public class Truck extends Vehicle {
    private static final long serialVersionUID = 1L;

    /**
     * Construit un nouveau Camion aux coordonnées spécifiées avec une vitesse initiale.
     * Les caractéristiques par défaut sont : longueur = 2, vitesse max = 3, accélération = 1.
     *
     * @param x     Position horizontale initiale (case sur la voie).
     * @param y     Position verticale initiale (numéro de la voie).
     * @param speed Vitesse initiale du camion.
     */
    public Truck(int x, int y, int speed) {
        // length = 2, maxSpeed = 3 (81 km/h), acceleration = 1
        super(x, y, speed, 2, 3, 1);
    }
}