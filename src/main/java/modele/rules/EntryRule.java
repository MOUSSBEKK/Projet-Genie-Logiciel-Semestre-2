package modele.rules;

import modele.*;

public class EntryRule implements Rule {

    // ⭐ NEW: Static variable modifiable from the interface
    private static double tauxApparition = 0.10;

    // ⭐ NEW: Setter to update the value
    public static void setTauxApparition(double taux) {
        tauxApparition = taux;
    }

    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        CellType type = cell.getType();

        // 1. Verification: Is it an entry generator (any type) and is it empty?
        boolean isAnyEntry = (type == CellType.ENTRY ||
                type == CellType.ENTRY_AGRESSIVE ||
                type == CellType.ENTRY_CALM ||
                type == CellType.ENTRY_PANICKED ||
                type == CellType.ENTRY_CRAZY);

        if (isAnyEntry && !cell.isVehicle()) {

            // 2. ⭐ MODIFIED: Use the dynamic rate instead of 0.10
            if (Math.random() < tauxApparition) {

                // 3. Vehicle typology (Car, Truck, Bus) - unchanged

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

                // 4. Assign behavior psychology according to the cell type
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
                        // Behavior based on the VINCI Autoroutes Barometer
                        double behaviorRand = Math.random();

                        if (behaviorRand < 0.02) {
                            // 2% "Crazy" drivers (0.00 to 0.02)
                            newV.setBehavior(Vehicle.Behavior.CRAZY);
                        } else if (behaviorRand < 0.10) {
                            // 8% "Aggressive" drivers (0.02 to 0.10)
                            newV.setBehavior(Vehicle.Behavior.AGRESSIVE);
                        } else if (behaviorRand < 0.25) {
                            // 15% "Panicked / Stressed" drivers (0.10 to 0.25)
                            newV.setBehavior(Vehicle.Behavior.PANICKED);
                        } else {
                            // 75% "Calm" drivers (0.25 to 1.00)
                            newV.setBehavior(Vehicle.Behavior.CALM);
                        }
                        break;
                }

                // 5. Physical instantiation on the grid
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