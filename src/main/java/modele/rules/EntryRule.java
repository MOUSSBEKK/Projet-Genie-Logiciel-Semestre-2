package modele.rules;

import modele.*;

public class EntryRule implements Rule {
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        // Si c'est une entrée vide, on tente une apparition aléatoire
        if (cell.getType() == CellType.ENTRY && !cell.isVehicle()) {
            if (Math.random() < 0.05) { // 5% de chance
                Vehicle newV = new Vehicle(x, y, 1);

                // On remplit les cases du véhicule dans la grille actuelle
                for (int i = 0; i < newV.getLength(); i++) {
                    int idx = x - i;
                    if (idx >= 0) {
                        currentGrid.getCells()[y][idx].setVehicle(newV);
                    }
                }
            }
        }
    }
}