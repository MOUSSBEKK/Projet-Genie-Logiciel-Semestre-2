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
        reset(); // On remplit la grille de cellules vides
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

    /**
     * Redimensionne dynamiquement la grille à de nouvelles dimensions.
     * Copie l'ancien contenu dans la limite des nouvelles dimensions.
     * Les nouvelles cases créées sont initialisées par défaut en herbe (GRASS).
     *
     * @param newLength La nouvelle longueur.
     * @param newLaneCount Le nouveau nombre de voies.
     */
    public void resize(int newLength, int newLaneCount) {
        // 1. Création de la nouvelle matrice
        Cell[][] newCells = new Cell[newLaneCount][newLength];

        // 2. Initialisation de la nouvelle matrice (Herbe par défaut)
        for (int l = 0; l < newLaneCount; l++) {
            for (int p = 0; p < newLength; p++) {
                newCells[l][p] = new Cell(p, l);
                newCells[l][p].setType(CellType.GRASS); // Tout est de l'herbe par défaut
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