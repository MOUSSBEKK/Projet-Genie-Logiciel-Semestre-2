package modele;

public class Simulation {
    private final FirstRules speedRule = new FirstRules();
    private final RabattementRule rabattementRule = new RabattementRule();
    private final ChangingLaneRule changingLaneRule = new ChangingLaneRule();


    // set la proba de freinage sur fx

    public void setProbabiliteFreinage(double proba) {
        this.speedRule.setProbaFreinage(proba);
    }

    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        Cell[][] oldCells = grid.getCells();

        // ÉTAPE 1 : Calculer les nouvelles vitesses de toutes les voitures
        // Appliquer les règles seulement depuis la cellule "tête" de chaque véhicule
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell cell = oldCells[l][p];
                if (!cell.isVehicule()) continue;
                Vehicle v = cell.getVehicule();
                if (v.getX() != p) continue; // n'appliquer qu'une fois par véhicule

                speedRule.apply(l, p, grid);
                rabattementRule.apply(l, p, grid);
                changingLaneRule.apply(l, p, grid);
            }
        }

        // ÉTAPE 2 : Préparer une nouvelle route vide (Le Buffer)
        Cell[][] newCells = new Cell[lanes][length];
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                newCells[l][p] = new Cell(p, l);
            }
        }

        // ÉTAPE 3 : Déplacer physiquement les voitures sur la nouvelle route
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell currentCell = oldCells[l][p];

                if (currentCell.isVehicule()) {
                    Vehicle v = currentCell.getVehicule();
                    // Ne déplacer le véhicule que depuis sa cellule "tête" (position stockée)
                    if (v.getX() != p) continue;

                    int currentSpeed = v.getSpeed();

                    // Calcul de la nouvelle position (le modulo boucle la route à l'infini)
                    int newPos = (p + currentSpeed) % length;

                    // Mise à jour des coordonnées à l'intérieur du véhicule
                    v.setX(newPos);
                    v.setY(l);

                    // On pose le véhicule sur la nouvelle grille en tenant compte de sa longueur
                    int L = v.getLength();
                    for (int i = 0; i < L; i++) {
                        int idx = newPos - i;
                        if (idx < 0) idx = (idx % length + length) % length;
                        newCells[l][idx].setVehicule(v);
                    }
                }
            }
        }

        // ÉTAPE 4 : Remplacer l'ancienne route par la nouvelle
        grid.setCells(newCells);
    }
}