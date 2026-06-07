package modele.rules;

import modele.*;

public class EntryRule implements Rule {
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        // Si c'est une entrée vide, on tente une apparition aléatoire
        if (cell.getType() == CellType.ENTRY && !cell.isVehicle()) {
            if (Math.random() < 0.05) { // 5% de chance
                double typeRand = Math.random();
                Vehicle newV;
                if (typeRand < 0.70) {
                    newV = new Car(x, y, 1);
                } else if (typeRand < 0.85) {
                    newV = new Truck(x, y, 1);
                } else {
                    newV = new Bus(x, y, 1);
                }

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