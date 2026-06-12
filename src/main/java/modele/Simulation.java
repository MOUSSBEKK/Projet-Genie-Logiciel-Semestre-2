package modele;

import modele.rules.*;
import modele.statistics.SimulationObserver;
import java.util.ArrayList;
import java.util.List;

/**
 * Main class managing the logic and time progression of the simulation.
 * Groups the execution of the Nagel-Schreckenberg algorithm (or a variant).
 * It applies a list of {@link Rule} to a {@link Grid} array representing the automaton.
 */
public class Simulation {

    private final List<Rule> ruleList = new ArrayList<>();
    private RandomizationRule probaRandomisation = new RandomizationRule();

    /**
     * Instantiates the simulation and configures the rule stack.
     * Defines the sequential order of application: 
     * first grid management rules (exits, entries), then traffic rules
     * (lane changes, returning to the right lane, acceleration, deceleration, randomization, and finally physical movement).
     */
    public Simulation(){
        // --- 1. GRID MANAGEMENT RULES ---
        ruleList.add(new ExitRule());
        ruleList.add(new EntryRule());

        // --- 2. TRAFFIC RULES ---
        ruleList.add(new ChangingLaneRule());
        ruleList.add(new RabattementRule());
        ruleList.add(new AccelerationRule());
        ruleList.add(new DecelerationRule());
        ruleList.add(probaRandomisation);
        ruleList.add(new MovementRule());
    }

    private int currentTick = 0;
    private final List<SimulationObserver> observers = new ArrayList<>();

    /**
     * Adds an observer (Observer design pattern) that will be notified at each tick.
     * Useful, for example, to update the UI view or calculate statistics.
     * @param observer The observer to subscribe.
     */
    public void addObserver(SimulationObserver observer) { this.observers.add(observer); }
    
    /**
     * Adjusts the global probability of a vehicle braking randomly.
     * @param proba Number between 0.0 and 1.0 (e.g., 0.1 for 10%).
     */
    public void setProbabiliteFreinage(double proba) { this.probaRandomisation.setProbaFreinage(proba); }
    
    /**
     * Retrieves the number of ticks/turns elapsed since the start of the simulation.
     * @return The current tick number.
     */
    public int getCurrentTick() { return this.currentTick; }

    /**
     * Advances the simulation by one time step.
     * Runs the calculation pipeline in 4 phases:
     * 1) Cloning the grid infrastructure.
     * 2) Iterating each rule over each cell of the grid.
     * 3) Validating the newly generated grid.
     * 4) Notifying the observers.
     *
     * @param grid The current grid (at state "t") to be computed to reach state "t+1".
     */
    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        Cell[][] oldCells = grid.getCells();

        // --- 1. nextGrid Creation ---
        Grid nextGrid = new Grid(length, lanes);
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                // Only copy the geometry (Walls, Entries, Exits)
                // The cells do NOT have vehicles at the moment.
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