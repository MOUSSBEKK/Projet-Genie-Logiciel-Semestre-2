package modele.rules;

import modele.*;

public class EntryRule implements Rule {

    // ⭐ NOUVEAU : Variable statique modifiable depuis l'interface
    private static double tauxApparition = 0.10;

    // ⭐ NOUVEAU : Setter pour mettre à jour la valeur
    public static void setTauxApparition(double taux) {
        tauxApparition = taux;
    }

    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        CellType type = cell.getType();

        // 1. Vérification : Est-ce un générateur (quel qu'il soit) et est-il vide ?
        boolean isAnyEntry = (type == CellType.ENTRY ||
                type == CellType.ENTRY_AGRESSIVE ||
                type == CellType.ENTRY_CALM ||
                type == CellType.ENTRY_PANICKED ||
                type == CellType.ENTRY_CRAZY);

        if (isAnyEntry && !cell.isVehicle()) {

            // 2. ⭐ MODIFIÉ : Utilisation du taux dynamique au lieu de 0.10
            if (Math.random() < tauxApparition) {


                // 3. Typologie du véhicule (Voiture, Camion, Bus)
                double typeRand = Math.random();
                Vehicle newV;

                // 92% de chances de générer une voiture (VP + Utilitaires)
                if (typeRand < 0.92) {
                    newV = new Car(x, y, 1);
                }
              // 7% de chances de générer un camion (entre 0.92 et 0.99)
                else if (typeRand < 0.99) {
                    newV = new Truck(x, y, 1);
                }
                // 1% de chances de générer un bus (entre 0.99 et 1.0)
                else {
                    newV = new Bus(x, y, 1);
                }

                // 4. Attribution de la psychologie selon le type de la case
                switch (type) {
                    case ENTRY_AGRESSIVE:
                        newV.setBehavior(Vehicle.Behavior.AGRESSIVE);
                        break;
                    case ENTRY_CALM:
                        newV.setBehavior(Vehicle.Behavior.CALM);
                        break;
                    case ENTRY_PANICKED:
                        newV.setBehavior(Vehicle.Behavior.PANICKED);
                        break;
                    case ENTRY_CRAZY:
                        newV.setBehavior(Vehicle.Behavior.CRAZY);
                        break;
                    case ENTRY:
                    default:
                        // Comportement basé sur le Baromètre VINCI Autoroutes
                        double behaviorRand = Math.random();

                        if (behaviorRand < 0.02) {
                            // 2% de conducteurs "Fous" (0.00 à 0.02)
                            newV.setBehavior(Vehicle.Behavior.CRAZY);
                        } else if (behaviorRand < 0.10) {
                            // 8% de conducteurs "Agressifs" (0.02 à 0.10)
                            newV.setBehavior(Vehicle.Behavior.AGRESSIVE);
                        } else if (behaviorRand < 0.25) {
                            // 15% de conducteurs "Paniqués / Stressés" (0.10 à 0.25)
                            newV.setBehavior(Vehicle.Behavior.PANICKED);
                        } else {
                            // 75% de conducteurs "Calmes" (0.25 à 1.00)
                            newV.setBehavior(Vehicle.Behavior.CALM);
                        }
                        break;
                }

                // 5. Instanciation physique sur la grille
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