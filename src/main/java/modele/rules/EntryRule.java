package modele.rules;

import modele.*;

/**
 * Règle de génération de véhicules ("Spawners").
 * Surveille les cellules de type {@link CellType#ENTRY} et y fait
 * apparaître aléatoirement de nouveaux véhicules (voitures, camions, bus)
 * selon des probabilités définies, à condition que la case soit vide.
 */
public class EntryRule implements Rule {
    
    /**
     * Tente de faire apparaître un véhicule sur une cellule d'entrée vide.
     * La génération se fait directement sur la grille courante pour que les
     * véhicules fraîchement créés soient pris en compte lors de l'application
     * des règles subséquentes.
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    Non utilisée ici.
     * @param x           Position longitudinale sur la voie.
     * @param y           Voie courante.
     */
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