package modele;

import modele.rules.*;
import modele.statistics.SimulationObserver;
import java.util.ArrayList;
import java.util.List;

public class Simulation {

    private final List<Rule> ruleList = new ArrayList<>();
    private RandomizationRule probaRandomisation = new RandomizationRule();

    public Simulation(){
        // --- 1. RÈGLES DE GESTION DE GRILLE ---
        ruleList.add(new ExitRule());
        ruleList.add(new EntryRule());

        // --- 2. RÈGLES DE TRAFIC ---
        ruleList.add(new AccelerationRule());
        ruleList.add(new ChangingLaneRule());
        ruleList.add(new RabattementRule());
        ruleList.add(new DecelerationRule());
        ruleList.add(probaRandomisation);
        ruleList.add(new MovementRule());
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

        // --- 1. nextGrid Creation ---
        Grid nextGrid = new Grid(length, lanes);
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                // On recopie uniquement la géométrie (Murs, Entrées, Sorties)
                // Les cases n'ont PAS de véhicules pour le moment.
                nextGrid.getCells()[l][p].setType(oldCells[l][p].getType());
            }
        }

        // --- 2. Rules application ---
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                for (Rule rule : ruleList) {
                    rule.apply(grid, nextGrid, p, l);
                }
            }
        }

        // --- 3. Updating cells ---
        grid.setCells(nextGrid.getCells());

        // --- 4. Statistics ---
        this.currentTick++;
        for (SimulationObserver observer : observers) {
            observer.onTickCompleted(this.currentTick, grid);
        }
    }
}