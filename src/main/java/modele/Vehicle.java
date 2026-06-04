package modele;

public class Vehicle {

    // --- ÉNUMÉRATIONS (issues de ton code) ---
    public enum Behavior { CALM, DISTRACTED, PANICKED, CRAZY }
    public enum VehicleState { GOOD_CONDITION, STOPPED }

    // --- ATTRIBUTS ---
    private int x;
    private int y;
    private int speed; // Correspond à currentSpeed

    private int maxSpeed;
    private int acceleration;

    private Behavior behavior;
    private VehicleState state;

    // --- CONSTRUCTEUR ---
    public Vehicle(int x, int y, int speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;

        // Valeurs par défaut pour que la simulation tourne immédiatement
        this.maxSpeed = 5;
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
        // Mise à jour de l'état en fonction de la nouvelle vitesse
        if (this.speed == 0) {
            this.state = VehicleState.STOPPED;
        } else {
            this.state = VehicleState.GOOD_CONDITION;
        }
    }

    // --- GETTERS & SETTERS (Nouveaux attributs physiques) ---
    public int getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(int maxSpeed) { this.maxSpeed = maxSpeed; }

    public int getAcceleration() { return acceleration; }
    public void setAcceleration(int acceleration) { this.acceleration = acceleration; }

    // --- GETTERS & SETTERS (Comportement) ---
    public Behavior getBehavior() { return behavior; }
    public void setBehavior(Behavior behavior) { this.behavior = behavior; }

    public VehicleState getState() { return state; }
    public void setState(VehicleState state) { this.state = state; }
}