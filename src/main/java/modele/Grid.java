package modele;

import java.io.Serializable;

/**
 * Represents the complete simulation grid (cellular automaton).
 * Manages a two-dimensional matrix of cells (length x number of lanes)
 * and handles the addition/removal of different types of vehicles.
 */
public class Grid implements Serializable {
    private static final long serialVersionUID = 1L;
    private int length;       // Road length
    private int laneCount;    // Number of lanes
    private Cell[][] cells;   // The matrix (Cellular automaton)

  // Security out of memory
    public static final int MAX_LENGTH = 300;
    public static final int MAX_LANES = 20;

    /**
     * Initializes a new grid with a given length and number of lanes.
     * The grid is filled with empty cells by default.
     *
     * @param length The length of the road in number of cells.
     * @param laneCount The number of lanes (vertical index).
     */
    public Grid(int length, int laneCount) {
        this.length = Math.min(Math.max(length, 1), MAX_LENGTH);
        this.laneCount = Math.min(Math.max(laneCount, 1), MAX_LANES);
        // Initialization of the 2D array [Lanes][Length]
        this.cells = new Cell[laneCount][length];
        reset(); // The grid is filled with empty cells
    }

    public void fillWithCellType(CellType type) {
        for (int l = 0; l < this.laneCount; l++) {
            for (int p = 0; p < this.length; p++) {
                this.cells[l][p].setType(type);
            }
        }
    }

    public int getLanes(){
        return laneCount;
    }


    public int getLength() {
        return length;
    }

    public Cell[][] getCells() {
        return cells;
    }

    public void setCells(Cell[][] cells) {
        this.cells = cells;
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



    // Internal utility method to centralize the cell occupation logic
    private void addVehicleToCells(Vehicle newVehicle) {
        int pos = newVehicle.getX();
        int lane = newVehicle.getY();
        int L = newVehicle.getLength();

        for (int i = 0; i < L; i++) {
            int idx = pos - i;
            if (idx < 0) break; // Do not write outside the grid (start of the road)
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
                // Ensure that only THE reference of THIS vehicle is removed
                // (useful in case cells overlap due to a bug)
                if (this.cells[lane][idx].getVehicle() == v) {
                    this.cells[lane][idx].setVehicle(null);
                }
            }
        }
    }


    /**
     * Redimensionne dynamiquement la grille à de nouvelles dimensions.
     * Copie l'ancien contenu dans la limite des nouvelles dimensions.
     * Les nouvelles cases créées sont initialisées par défaut en herbe (GRASS).
     *
     * @param newLength La nouvelle longueur.
     * @param newLaneCount Le nouveau nombre de voies.
     */
    public void resize(int newLength, int newLaneCount) {

        newLength = Math.min(Math.max(newLength, 1), MAX_LENGTH);
        newLaneCount = Math.min(Math.max(newLaneCount, 1), MAX_LANES);
        // 1. Création de la nouvelle matrice
        Cell[][] newCells = new Cell[newLaneCount][newLength];

        // 2. Initialisation de la nouvelle matrice (Herbe par défaut)
        for (int l = 0; l < newLaneCount; l++) {
            for (int p = 0; p < newLength; p++) {
                newCells[l][p] = new Cell(p, l);
                newCells[l][p].setType(CellType.ROAD);
            }
        }

        // 3. Copie des anciennes cellules existantes (uniquement ce qui rentre)
        int minLanes = Math.min(this.laneCount, newLaneCount);
        int minLength = Math.min(this.length, newLength);

        for (int l = 0; l < minLanes; l++) {
            for (int p = 0; p < minLength; p++) {
                Cell oldCell = this.cells[l][p];

                // On conserve le type de décor
                newCells[l][p].setType(oldCell.getType());

                // On conserve le véhicule s'il y en a un et s'il rentre entièrement
                if (oldCell.isVehicle()) {
                    Vehicle v = oldCell.getVehicle();
                    // Sécurité : Si le véhicule dépasse à cause du rétrécissement, on ne le remet pas
                    if (v.getX() < newLength && v.getY() < newLaneCount) {
                        newCells[l][p].setVehicle(v);
                    }
                }
            }
        }

        // 4. Mise à jour des attributs de la grille
        this.length = newLength;
        this.laneCount = newLaneCount;
        this.cells = newCells;
    }

    public void reset() {
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                // The Cell constructor already initializes vehiclePresent to null
                this.cells[lane][pos] = new Cell(pos, lane);
            }
        }
    }

    // Minor method to streamline coordinate checks (if lane >= 0...)
    private boolean isValidPosition(int lane, int pos) {
        return lane >= 0 && lane < laneCount && pos >= 0 && pos < length;
    }
}