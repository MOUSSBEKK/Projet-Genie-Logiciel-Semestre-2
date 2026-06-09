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

        // 1. Vérification : Entrée valide et case vide
        if (cell.getType() == CellType.ENTRY && !cell.isVehicle()) {

            // 2. Débit global : 10% de chance d'apparition à ce tick
            if (Math.random() < 0.10) {

                // 3. Typologie du véhicule (Voiture, Camion, Bus)
                double typeRand = Math.random();
                Vehicle newV;
                if (typeRand < 0.70) {
                    newV = new Car(x, y, 1);
                } else if (typeRand < 0.85) {
                    newV = new Truck(x, y, 1);
                } else {
                    newV = new Bus(x, y, 1);
                }

                // 4. Attribution de la psychologie du conducteur
                double behaviorRand = Math.random();
                if (behaviorRand < 0.15) {
                    // 15% de conducteurs très dangereux / imprévisibles
                    newV.setBehavior(Vehicle.Behavior.CRAZY);
                } else if (behaviorRand < 0.35) {
                    // 20% de conducteurs agressifs (collent au pare-choc, forcent le passage)
                    newV.setBehavior(Vehicle.Behavior.AGRESSIVE);
                } else if (behaviorRand < 0.55) {
                    // 20% de conducteurs anxieux (hésitants, lents)
                    newV.setBehavior(Vehicle.Behavior.PANICKED);
                } else {
                    // 45% de conducteurs normaux / respectueux
                    newV.setBehavior(Vehicle.Behavior.CALM);
                }

                // 5. Instanciation physique sur la grille
                // Gère la longueur totale du véhicule pour ne pas écraser les données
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