package modele;

import java.io.Serializable;

public class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;

    // --- ÉNUMÉRATIONS ---
    public enum Behavior { CALM, DISTRACTED, PANICKED, CRAZY }
    public enum VehicleState { GOOD_CONDITION, STOPPED }

    // --- CONSTANTES PHYSIQUES ---
    // 1 case/seconde = 7.5 m/s = 27 km/h
    private static final int KMH_PER_SPEED_UNIT = 27;

    // --- ATTRIBUTS DE BASE ---
    private int x;
    private int y;
    private int speed;
    private int length; // 1 for car, 2 for truck, 3 for bus

    // --- ATTRIBUTS AVANCÉS (Physique & Psychologie) ---
    private int maxSpeed;
    private int acceleration;
    private Behavior behavior;
    private VehicleState state;

    public int getLength() {
        return length;
    }

    // --- CONSTRUCTEUR ---
    // TODO: add constructors for truck and bus
    public Vehicle(int x, int y, int speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.length = 1;

        this.maxSpeed = 5; // Équivaut à 135 km/h (5 * 27)
        this.acceleration = 1;
        this.behavior = Behavior.CALM;
        this.state = (speed == 0) ? VehicleState.STOPPED : VehicleState.GOOD_CONDITION;
    }

    // --- GETTERS & SETTERS (Position et Vitesse) ---
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getSpeed() { return speed; }
    public void setSpeed(int speed) {
        this.speed = speed;
        if (this.speed == 0) {
            this.state = VehicleState.STOPPED;
        } else {
            this.state = VehicleState.GOOD_CONDITION;
        }
    }

    // ⭐ NOUVEAU : Méthodes de conversion pour l'affichage (km/h) ⭐
    public int getSpeedKmh() {
        return speed * KMH_PER_SPEED_UNIT;
    }

    public int getMaxSpeedKmh() {
        return maxSpeed * KMH_PER_SPEED_UNIT;
    }

    // --- GETTERS & SETTERS (Attributs physiques) ---
    public int getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(int maxSpeed) { this.maxSpeed = maxSpeed; }

    public int getAcceleration() { return acceleration; }
    public void setAcceleration(int acceleration) { this.acceleration = acceleration; }

    // --- GETTERS & SETTERS (Comportement & État) ---
    public Behavior getBehavior() { return behavior; }
    public void setBehavior(Behavior behavior) { this.behavior = behavior; }

    public VehicleState getState() { return state; }
    public void setState(VehicleState state) { this.state = state; }
}