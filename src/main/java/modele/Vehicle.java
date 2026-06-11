package modele;

import java.io.Serializable;

/**
 * Classe abstraite représentant un véhicule générique dans la simulation de trafic.
 * Un véhicule possède des propriétés physiques (position, vitesse, taille, accélération),
 * un comportement psychologique (calme, distrait, etc.) et un état (en bon état, arrêté).
 */
public abstract class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;

    // --- ÉNUMÉRATIONS ---
    /**
     * Définit le comportement psychologique du conducteur du véhicule.
     * Influence potentiellement les règles de mouvement et de randomisation.
     */
    public enum Behavior { CALM, DISTRACTED, PANICKED, CRAZY, AGRESSIVE }
    
    /**
     * Définit l'état matériel ou l'état de mouvement actuel du véhicule.
     */
    public enum VehicleState { GOOD_CONDITION, STOPPED }

    // --- CONSTANTES PHYSIQUES ---
    /** 1 case/seconde = 7.5 m/s = 27 km/h environ (selon l'échelle de votre simulation) */
    private static final int KMH_PER_SPEED_UNIT = 27;

    // --- ATTRIBUTS DE BASE ---
    private int x;
    private int y;
    private int speed;
    private int length; // 1 pour voiture, 2 pour camion, 3 pour bus

    // --- ATTRIBUTS AVANCÉS (Physique & Psychologie) ---
    private int maxSpeed;
    private int acceleration;
    private Behavior behavior;
    private VehicleState state;
    // Indique si le véhicule est sorti de la simulation
    private boolean exited = false;
    // Indique si le véhicule s'est fait TP
    private boolean looped = false;

    // --- CONSTRUCTEUR PROTÉGÉ ---
    /**
     * Constructeur protégé appelé par les classes filles pour initialiser le véhicule.
     *
     * @param x            La coordonnée longitudinale (position sur la voie) initiale.
     * @param y            La coordonnée latérale (numéro de voie) initiale.
     * @param speed        La vitesse initiale du véhicule.
     * @param length       La taille (en cellules) occupée par ce véhicule.
     * @param maxSpeed     La vitesse maximale atteignable.
     * @param acceleration La capacité d'accélération (cellules part tick).
     */
    protected Vehicle(int x, int y, int speed, int length, int maxSpeed, int acceleration) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.length = length;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.behavior = Behavior.CALM;
        this.state = (speed == 0) ? VehicleState.STOPPED : VehicleState.GOOD_CONDITION;
    }


    // --- GETTERS & SETTERS (Position et Vitesse) ---
    /** @return La position X du véhicule (case sur la voie). */
    public int getX() { return x; }
    /** @param x Définit la position X. */
    public void setX(int x) { this.x = x; }

    /** @return La position Y du véhicule (numéro de la voie). */
    public int getY() { return y; }
    /** @param y Définit la position Y. */
    public void setY(int y) { this.y = y; }

    /** @return La vitesse courante du véhicule. */
    public int getSpeed() { return speed; }
    /**
     * Définit la vitesse courante. Met également à jour l'état du véhicule
     * vers STOPPED s'il est immobilisé, ou GOOD_CONDITION s'il repart.
     * @param speed La nouvelle vitesse.
     */
    public void setSpeed(int speed) {
        this.speed = speed;
        if (this.speed == 0) {
            this.state = VehicleState.STOPPED;
        } else {
            this.state = VehicleState.GOOD_CONDITION;
        }
    }
    
    /** @return true si le véhicule est sorti de la simulation. */
    public boolean isExited() { return exited; }
    /** @param exited Définit si le véhicule a quitté la simulation. */
    public void setExited(boolean exited) { this.exited = exited; }

    /** @return true si le véhicule vient d'être loop. */
    public boolean isLooped() { return looped; }
    /** @param looped Définit si le véhicule vient d'être loop. */
    public void setLooped(boolean loop) { this.looped = loop; }

    // ⭐ NOUVEAU : Méthodes de conversion pour l'affichage (km/h) ⭐
    /** @return Vitesse actuelle convertie approximativement en kilomètres par heure. */
    public int getSpeedKmh() {
        return speed * KMH_PER_SPEED_UNIT;
    }

    /** @return Vitesse maximale convertie approximativement en kilomètres par heure. */
    public int getMaxSpeedKmh() {
        return maxSpeed * KMH_PER_SPEED_UNIT;
    }

    // --- GETTERS & SETTERS (Attributs physiques) ---
    /** @return La vitesse maximale que peut atteindre ce véhicule. */
    public int getMaxSpeed() { return maxSpeed; }
    /** @param maxSpeed Définit la vitesse maximale. */
    public void setMaxSpeed(int maxSpeed) { this.maxSpeed = maxSpeed; }

    /** @return La capacité d'accélération par tour du véhicule. */
    public int getAcceleration() { return acceleration; }
    /** @param acceleration Définit la capacité d'accélération. */
    public void setAcceleration(int acceleration) { this.acceleration = acceleration; }

    // --- GETTERS & SETTERS (Comportement & État) ---
    /** @return Le comportement défini (CALM, DISTRACTED, etc.). */
    public Behavior getBehavior() { return behavior; }
    /** @param behavior Change le comportement psychologique. */
    public void setBehavior(Behavior behavior) { this.behavior = behavior; }

    /** @return L'état du véhicule (GOOD_CONDITION, STOPPED, etc.). */
    public VehicleState getState() { return state; }
    /** @param state Met à jour l'état matériel/mouvement. */
    public void setState(VehicleState state) { this.state = state; }

    /** @return La taille du véhicule sur la grille en nombre de cases. */
    public int getLength() {
        return length;
    }
}