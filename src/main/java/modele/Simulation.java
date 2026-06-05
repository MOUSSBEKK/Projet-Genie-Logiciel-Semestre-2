package modele;

import java.util.ArrayList;
import java.util.List;

public class Simulation {
    // ⭐ Remplacement des attributs individuels par une liste commune ⭐
    private final List<Rules> rules;

    public Simulation() {
        this.rules = new ArrayList<>();

        // On remplit la liste dans l'ordre exact d'exécution souhaité
        this.rules.add(new FirstRules());
        this.rules.add(new RabattementRule());
        this.rules.add(new ChangingLaneRule());
    }

    // set la proba de freinage sur fx
    public void setProbabiliteFreinage(double proba) {
        // Comme les règles sont dans une liste, on la parcourt pour trouver l'instance de FirstRules
        for (Rules rule : rules) {
            if (rule instanceof FirstRules) {
                ((FirstRules) rule).setProbaFreinage(proba);
                break; // On arrête la recherche dès qu'on l'a trouvée
            }
        }
    }

    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        Cell[][] oldCells = grid.getCells();

        // --- NOUVEAU : GESTION DES ENTRÉES ET SORTIES ---
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell c = oldCells[l][p];

                // Garbage Collection : On détruit le véhicule sur la sortie
                if (c.getType() == CellType.EXIT && c.isVehicule()) {
                    c.setVehicule(null);
                }

                // Apparition : On génère une voiture aléatoirement sur les entrées vides
                if (c.getType() == CellType.ENTRY && !c.isVehicule()) {
                    // J'ai mis 5% (0.05) de chance d'apparition à chaque tick.
                    // Tu pourras ajuster cette valeur si c'est trop bouché ou trop vide !
                    if (Math.random() < 0.05) {
                        c.setVehicule(new Vehicle(p, l, 1));
                    }
                }
            }
        }

        // ÉTAPE 1 : Calculer les nouvelles vitesses en parcourant la liste des règles
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                for (Rules rule : rules) {
                    rule.apply(l, p, grid);
                }
            }
        }

        // ÉTAPE 2 : Préparer une nouvelle route vide (Le Buffer)
        Cell[][] newCells = new Cell[lanes][length];
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                newCells[l][p] = new Cell(p, l);
                // NOUVEAU : On n'oublie pas de copier le type de la case ! (Herbe, mur, etc.)
                newCells[l][p].setType(oldCells[l][p].getType());
            }
        }

        // ÉTAPE 3 : Déplacer physiquement les voitures sur la nouvelle route
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell currentCell = oldCells[l][p];

                if (currentCell.isVehicule()) {
                    Vehicle v = currentCell.getVehicule();
                    int currentSpeed = v.getSpeed();

                    // Calcul de la nouvelle position (le modulo boucle la route à l'infini)
                    int newPos = (p + currentSpeed) % length;

                    // Mise à jour des coordonnées à l'intérieur du véhicule
                    v.setX(newPos);
                    v.setY(l);

                    // On pose le véhicule sur la nouvelle grille
                    newCells[l][newPos].setVehicule(v);
                }
            }
        }

        // ÉTAPE 4 : Remplacer l'ancienne route par la nouvelle
        grid.setCells(newCells);
    }
}