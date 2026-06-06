package modele.rules;

import modele.Grid;

public interface Rule {
    void apply(Grid currentGrid, Grid nextGrid, int x, int y);
}