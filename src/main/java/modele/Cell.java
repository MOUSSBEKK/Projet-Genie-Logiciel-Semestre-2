package modele;

import java.io.Serializable;

public class Cell implements Serializable {
    private static final long serialVersionUID = 1L;
    private int x;
    private int y;
    private Vehicle vehiclePresent;
    private int maxSpeed;
    //  Type de la cellule
    private CellType type;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.vehiclePresent = null; // La case est vide au départ
        this.maxSpeed = 5;
        this.type = CellType.ROAD; // Route par défaut pour ne pas casser l'existant
    }

    public CellType getType() { return type; }
    public void setType(CellType type) { this.type = type; }

    public boolean isVehicle() {
        return this.vehiclePresent != null;
    }

    // NOUVEAU : Permet aux règles de traiter les murs/herbes comme des obstacles
    public boolean isObstacle() {
        return this.isVehicle() || this.type == CellType.WALL || this.type == CellType.GRASS;
    }
    
    public void setVehicle(Vehicle v) {
        this.vehiclePresent = v;
    }

    public Vehicle getVehicle() {
        return this.vehiclePresent;
    }


    public int getMaxSpeed() {
        if (this.vehiclePresent != null) {
            return this.vehiclePresent.getSpeed();
        }
        return 0;
    }

    public void setMaxSpeed(int speed) {
        if (this.vehiclePresent != null) {
            this.vehiclePresent.setSpeed(speed);
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
}