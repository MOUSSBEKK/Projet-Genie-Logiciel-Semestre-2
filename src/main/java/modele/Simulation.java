package modele;

import modele.statistics.SimulationObserver;

import java.util.ArrayList;
import java.util.List;

public class Simulation {
    private final FirstRules speedRule = new FirstRules();
    private final RabattementRule rabattementRule = new RabattementRule();
    private final ChangingLaneRule changingLaneRule = new ChangingLaneRule();

    // currentTick and observers list for statistics
    private int currentTick = 0;
    private final List<SimulationObserver> observers = new ArrayList<>();

    public void addObserver(SimulationObserver observer) {
        this.observers.add(observer);
    }

    // set la proba de freinage sur fx
    public void setProbabiliteFreinage(double proba) {
        this.speedRule.setProbaFreinage(proba);
    }

    public int getCurrentTick() {
        return this.currentTick;
    }

    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        Cell[][] oldCells = grid.getCells();

        // ÉTAPE 1 : Calculer les nouvelles vitesses de toutes les voitures
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                speedRule.apply(l, p, grid);
                rabattementRule.apply(l,p,grid);
                changingLaneRule.apply(l,p,grid);

            }
        }

        // ÉTAPE 2 : Préparer une nouvelle route vide (Le Buffer)
        Cell[][] newCells = new Cell[lanes][length];
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                newCells[l][p] = new Cell(p, l);
            }
        }

        // ÉTAPE 3 : Déplacer physiquement les voitures sur la nouvelle route
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell currentCell = oldCells[l][p];

                if (currentCell.isVehicule()) {
                    Vehicle v = currentCell.getVehicule();
                    int currentSpeed = v.getSpeed();

                    // Calcul de la nouvelle position (le modulo boucle la route à l'infini)
                    int newPos = (p + currentSpeed) % length;

                    // Mise à jour des coordonnées à l'intérieur du véhicule
                    v.setX(newPos);
                    v.setY(l);

                    // On pose le véhicule sur la nouvelle grille
                    newCells[l][newPos].setVehicule(v);
                }
            }
        }

        // ÉTAPE 4 : Remplacer l'ancienne route par la nouvelle
        grid.setCells(newCells);

        this.currentTick++;
        for (SimulationObserver observer : observers) {
            observer.onTickCompleted(this.currentTick, grid);
        }
    }
}