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

            // 2. On le place dans la cellule correspondante
            this.cells[lane][pos].setVehicule(newVehicle);
        }
    }

    public void removeCar(int lane, int pos) {
        if (lane >= 0 && lane < laneCount && pos >= 0 && pos < length) {
            this.cells[lane][pos].setVehicule(null);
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

    // Indique la distance avec le prochain vehicule
    public int distanceNextCar(Cell car){
        int a = (car.getX()+1) %this.length;
        int distance = 0;
        while(this.cells[car.getY()][a].getVehicule() == null && a != car.getX()){
            a++;
            if(a>=this.length){
                a = 0;
            }
        }
        if(a < car.getX()){
            distance = this.length - car.getX() + a - 1;
        }
        else{
            distance = a - car.getX() - 1;
        }
        return distance;
    }
}