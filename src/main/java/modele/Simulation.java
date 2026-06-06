package modele;

import modele.rules.*;
import modele.statistics.SimulationObserver;
import java.util.ArrayList;
import java.util.List;

public class Simulation {

    private final List<Rule> allRule = new ArrayList<>();
    private RandomizationRule probaRandomisation = new RandomizationRule();

    public Simulation(){
        allRule.add(new AccelerationRule());
        allRule.add(new ChangingLaneRule());
        allRule.add(new RabattementRule());
        allRule.add(new DecelerationRule());
        allRule.add(probaRandomisation);
        allRule.add(new MovementRule());
    }

    private int currentTick = 0;
    private final List<SimulationObserver> observers = new ArrayList<>();

    public void addObserver(SimulationObserver observer) { this.observers.add(observer); }
    public void setProbabiliteFreinage(double proba) { this.probaRandomisation.setProbaFreinage(proba); }
    public int getCurrentTick() { return this.currentTick; }

    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        Cell[][] oldCells = grid.getCells();

        // --- 1. GESTION DES ENTRÉES ET SORTIES (Sur l'ancienne grille) ---
        //TODO: nouvelles règles pour entrée sorties
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell c = oldCells[l][p];

                // Sortie : On libère toutes les cases occupées par ce véhicule
                if (c.getType() == CellType.EXIT && c.isVehicle()) {
                    Vehicle v = c.getVehicle();
                    int rearPos = v.getX();
                    for (int i = 0; i < v.getLength(); i++) {
                        int idx = rearPos - i;
                        if (idx >= 0 && oldCells[l][idx].getVehicle() == v) {
                            oldCells[l][idx].setVehicle(null);
                        }
                    }
                }

                // Entrée : Apparition aléatoire pondérée
                if (c.getType() == CellType.ENTRY && !c.isVehicle()) {
                    if (Math.random() < 0.05) { // 5% de chance d'apparition
                        double typeRand = Math.random();
                        Vehicle newV = new Vehicle(p, l, 1);;
                        /*TODO: vehicle types
                        if (typeRand < 0.70) {
                            newV = new Car(p, l, 1);
                        }
                        else if (typeRand < 0.85) {
                            newV = new Truck(p, l, 1);
                        } else {
                            newV = new Bus(p, l, 1);
                        }*/

                        for (int i = 0; i < newV.getLength(); i++) {
                            int idx = p - i;
                            if (idx >= 0) {
                                oldCells[l][idx].setVehicle(newV);
                            }
                        }
                    }
                }
            }
        }

        // --- 2. CRÉATION DE LA GRILLE DU FUTUR ---
        Grid nextGrid = new Grid(length, lanes);
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                // On recopie uniquement la géométrie (Murs, Entrées, Sorties)
                // Les cases n'ont PAS de véhicules pour le moment.
                nextGrid.getCells()[l][p].setType(oldCells[l][p].getType());
            }
        }

        // --- 3. APPLICATION DES RÈGLES ---
        // Plus besoin de "processedVehicles". La boucle parcourt l'ancienne grille.
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell cell = oldCells[l][p];

                if (cell.isVehicle()) {
                    // On applique toutes les règles à la suite pour cette case
                    for (Rule rule : allRule) {
                        rule.apply(grid, nextGrid, p, l);
                    }
                }
            }
        }

        // --- 4. LE FUTUR DEVIENT LE PRÉSENT ---
        grid.setCells(nextGrid.getCells());

        // --- 5. STATISTIQUES ---
        this.currentTick++;
        for (SimulationObserver observer : observers) {
            observer.onTickCompleted(this.currentTick, grid);
        }
    }
}