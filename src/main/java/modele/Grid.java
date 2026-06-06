package modele;

import java.io.Serializable;

public class Grid implements Serializable {
    private static final long serialVersionUID = 1L;

    private int length;       // Longueur de la route
    private int laneCount;    // Nombre de voies
    private Cell[][] cells;   // La matrice (Automate cellulaire)

    public Grid(int length, int laneCount) {
        this.length = length;
        this.laneCount = laneCount;
        // Initialisation du tableau 2D [Voies][Longueur]
        this.cells = new Cell[laneCount][length];
        reset(); // On remplit la grille de cellules vides
    }


    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public Cell[][] getCells() {
        return cells;
    }

    public void setCells(Cell[][] cells) {
        this.cells = cells;
    }


    public void placeCar(int lane, int pos, int speed) {
        // Vérification pour éviter de sortir de la route
        if (lane >= 0 && lane < laneCount && pos >= 0 && pos < length) {

            // 1. On crée le nouveau véhicule avec ses coordonnées et sa vitesse
            Vehicle newVehicle = new Vehicle(pos, lane, speed);
            // place vehicle occupying its length (default 1)
            int L = newVehicle.getLength();
            for (int i = 0; i < L; i++) {
                int idx = pos - i;
                if (idx < 0) break; // ne pas écrire en dehors
                this.cells[lane][idx].setVehicule(newVehicle);
            }
        }
    }

    public void removeCar(int lane, int pos) {
        if (lane >= 0 && lane < laneCount && pos >= 0 && pos < length) {
            Vehicle v = this.cells[lane][pos].getVehicule();
            if (v == null) return;
            int L = v.getLength();
            for (int i = 0; i < L; i++) {
                int idx = pos - i;
                if (idx < 0) break;
                // only clear if it's the same vehicle reference
                if (this.cells[lane][idx].getVehicule() == v) {
                    this.cells[lane][idx].setVehicule(null);
                }
            }
        }
    }


    public void reset() {
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                // Le constructeur de Cell initialise déjà vehiculePresent à null
                this.cells[lane][pos] = new Cell(pos, lane);
            }
        }
    }

    // Permet de placer un véhicule d'un type particulier (CAR, TRUCK, BUS)
    public void placeVehicle(int lane, int pos, int speed, Vehicle.VehicleType type) {
        if (lane >= 0 && lane < laneCount && pos >= 0 && pos < length) {
            Vehicle newVehicle = new Vehicle(pos, lane, speed, type);
            int L = newVehicle.getLength();
            for (int i = 0; i < L; i++) {
                int idx = pos - i;
                if (idx < 0) break;
                this.cells[lane][idx].setVehicule(newVehicle);
            }
        }
    }
}