package modele;

import java.io.Serializable;
import modele.rules.LooperRule;

/**
 * Représente une cellule individuelle au sein de la grille de simulation.
 * Une cellule possède des coordonnées (x,y), peut contenir un véhicule,
 * et est d'un certain type (ex: route, mur, herbe).
 */
public class Cell implements Serializable {
    private static final long serialVersionUID = 1L;
    private int x;
    private int y;
    private Vehicle vehiclePresent;
    private int maxSpeed;
    private LooperRule looper;
    // Type de la cellule
    private CellType type;

    /**
     * Crée une nouvelle cellule aux coordonnées données.
     * Par défaut, la cellule est vide, sa vitesse maximale par défaut est 5,
     * et son type est {@link CellType#ROAD}.
     *
     * @param x La coordonnée longitudinale (position sur la voie).
     * @param y La coordonnée latérale (numéro de voie).
     */
    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.vehiclePresent = null; // La case est vide au départ
        this.maxSpeed = 5;
        this.looper = null;
        this.type = CellType.ROAD; // Route par défaut pour ne pas casser l'existant
    }

    /**
     * @return Le type de la cellule (route, herbe, etc.).
     */
    public CellType getType() { return type; }

    /**
     * Modifie le type de la cellule.
     * @param type Le nouveau type de la cellule.
     */
    public void setType(CellType type) { this.type = type; }

    /**
     * Indique si un véhicule est actuellement présent sur cette cellule.
     * @return true si un véhicule est présent, false sinon.
     */
    public boolean isVehicle() {
        return this.vehiclePresent != null;
    }

    /**
     * Relie la case LOOPER avec ces information.
     * @param loop Les informations du looper.
    */
    public void setLooper(LooperRule loop) { this.looper = loop; }
    
    /**
    * @return Les informations liés à la case LOOPER.
    */
    public LooperRule getLooper() { return this.looper; }

    /**
     * Permet aux règles de traiter les murs/herbes ou un véhicule existant comme un obstacle.
     * @return true si la cellule est occupée par un véhicule ou si c'est un mur/herbe, false sinon.
     */
    public boolean isObstacle() {
        return this.isVehicle() || this.type == CellType.WALL || this.type == CellType.GRASS;
    }
    
    public boolean isExit() {
        return this.type == CellType.EXIT || this.type == CellType.LOOPER ;
    }

    /**
     * Place un véhicule sur cette cellule.
     * @param v Le véhicule à placer.
     */
    public void setVehicle(Vehicle v) {
        this.vehiclePresent = v;
    }

    /**
     * @return Le véhicule actuellement présent sur la cellule, ou null si elle est vide.
     */
    public Vehicle getVehicle() {
        return this.vehiclePresent;
    }

    /**
     * Retourne la vitesse du véhicule présent sur la cellule.
     * @return La vitesse du véhicule, ou 0 si aucun véhicule n'est présent.
     */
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