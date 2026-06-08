
package modele;

/**
 * Représente une Voiture dans la simulation.
 * Une voiture est un véhicule court (1 case) pouvant atteindre la vitesse maximale la plus élevée.
 */
public class Car extends Vehicle {
    private static final long serialVersionUID = 1L;

    /**
     * Construit une nouvelle Voiture aux coordonnées spécifiées avec une vitesse initiale.
     * Les caractéristiques par défaut sont : longueur = 1, vitesse max = 5, accélération = 1.
     *
     * @param x     Position horizontale initiale (case sur la voie).
     * @param y     Position verticale initiale (numéro de la voie).
     * @param speed Vitesse initiale de la voiture.
     */
    public Car(int x, int y, int speed) {

        // length = 1, maxSpeed = 5 (135 km/h), acceleration = 1
        super(x, y, speed, 1, 5, 1);
    }
}