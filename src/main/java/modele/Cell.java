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

    public boolean isVehicule() {
        return this.vehiclePresent != null;
    }

    // NOUVEAU : Permet aux règles de traiter les murs/herbes comme des obstacles
    public boolean isObstacle() {
        return this.isVehicule() || this.type == CellType.WALL || this.type == CellType.GRASS;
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