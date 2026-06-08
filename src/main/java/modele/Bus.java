
package modele;

/**
 * Représente un Bus dans la simulation.
 * Un Bus est un véhicule long (3 cases) avec une vitesse maximale modérée.
 */
public class Bus extends Vehicle {
    private static final long serialVersionUID = 1L;

    /**
     * Construit un nouveau Bus aux coordonnées spécifiées avec une vitesse initiale.
     * Les caractéristiques par défaut sont : longueur = 3, vitesse max = 4, accélération = 1.
     *
     * @param x     Position horizontale initiale (case sur la voie).
     * @param y     Position verticale initiale (numéro de la voie).
     * @param speed Vitesse initiale du bus.
     */
    public Bus(int x, int y, int speed) {
        // length = 3, maxSpeed = 4 (108 km/h), acceleration = 1
        super(x, y, speed, 3, 4, 1);
    }
}