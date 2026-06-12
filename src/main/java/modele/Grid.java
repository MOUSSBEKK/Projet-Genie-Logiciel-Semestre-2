package modele;

import java.io.Serializable;

/**
 * Représente la grille complète de la simulation (automate cellulaire).
 * Gère une matrice bidimensionnelle de cellules (longueur x nombre de voies)
 * et s'occupe de l'ajout/suppression des différents types de véhicules.
 */
public class Grid implements Serializable {
    private static final long serialVersionUID = 1L;
    private int length;       // Longueur de la route
    private int laneCount;    // Nombre de voies
    private Cell[][] cells;   // La matrice (Automate cellulaire)
    private LoopCouple[] coupleLoop; //tableau de tout les looper

    /**
     * Initialise une nouvelle grille avec une longueur et un nombre de voies donnés.
     * La grille est remplie de cellules vides par défaut.
     *
     * @param length La longueur de la route en nombre de cellules.
     * @param laneCount Le nombre de voies (index vertical).
     */
    public Grid(int length, int laneCount) {
        this.length = length;
        this.laneCount = laneCount;
        // Initialisation du tableau 2D [Voies][Longueur]
        this.cells = new Cell[laneCount][length];
        this.coupleLoop = new LoopCouple[];
        reset(); // On remplit la grille de cellules vides
    }
    public int getLanes(){
        return laneCount;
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

    public LoopCouple[] getLoopCouples() {
        return coupleLoop;
    }

    public void placeCar(int lane, int pos, int speed) {
        if (isValidPosition(lane, pos)) {
            Car car = new Car(pos, lane, speed);
            addVehicleToCells(car);
        }
    }

    public void placeTruck(int lane, int pos, int speed) {
        if (isValidPosition(lane, pos)) {
            Truck truck = new Truck(pos, lane, speed);
            addVehicleToCells(truck);
        }
    }

    public void placeBus(int lane, int pos, int speed) {
        if (isValidPosition(lane, pos)) {
            Bus bus = new Bus(pos, lane, speed);
            addVehicleToCells(bus);
        }
    }

    // Méthode utilitaire interne pour centraliser la logique d'occupation des cases
    private void addVehicleToCells(Vehicle newVehicle) {
        int pos = newVehicle.getX();
        int lane = newVehicle.getY();
        int L = newVehicle.getLength();

        for (int i = 0; i < L; i++) {
            int idx = pos - i;
            if (idx < 0) break; // Ne pas écrire en dehors de la grille (début de route)
            this.cells[lane][idx].setVehicle(newVehicle);
        }
    }

    public void removeCar(int lane, int pos) {
        if (isValidPosition(lane, pos)) {
            Vehicle v = this.cells[lane][pos].getVehicle();
            if (v == null) return;

            int vehiclePos = v.getX();
            int L = v.getLength();

            for (int i = 0; i < L; i++) {
                int idx = vehiclePos - i;
                if (idx < 0) break;
                // On s'assure qu'on ne supprime que LA référence de CE véhicule
                // (utile au cas où les cases se chevaucheraient suite à un bug)
                if (this.cells[lane][idx].getVehicle() == v) {
                    this.cells[lane][idx].setVehicle(null);
                }
            }
        }
    }

    // --- UTILITAIRES ---
    public void reset() {
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                // Le constructeur de Cell initialise déjà vehiculePresent à null
                this.cells[lane][pos] = new Cell(pos, lane);
            }
        }
    }

    // Petite méthode pour alléger les vérifications de coordonnées (if lane >= 0...)
    private boolean isValidPosition(int lane, int pos) {
        return lane >= 0 && lane < laneCount && pos >= 0 && pos < length;
    }
}