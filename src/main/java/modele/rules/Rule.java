package modele.rules;

import modele.Grid;

/**
 * Interface representing an evolution rule of the cellular automaton.
 * Each rule implements a logical step (acceleration, movement, lane change...)
 * of the traffic simulation model, calculating state t+1 from state t.
 */
public interface Rule {
    
    /**
     * Applies the rule to a specific cell of the grid.
     *
     * @param currentGrid The grid in its current state (time t).
     * @param nextGrid    The grid in its future state (time t+1), modified by this rule.
     * @param x           The horizontal coordinate (position on the lane) of the cell to process.
     * @param y           The vertical coordinate (lane number) of the cell to process.
     */
    void apply(Grid currentGrid, Grid nextGrid, int x, int y);
}