package modele;

import modele.statistics.SimulationObserver;
import java.util.ArrayList;
import java.util.List;


public class Simulation {
    private final List<Rules> rules;

    // currentTick and observers list for statistics
    private int currentTick = 0;
    private final List<SimulationObserver> observers = new ArrayList<>();

    public void addObserver(SimulationObserver observer) {
        this.observers.add(observer);
    }

    // set la proba de freinage sur fx
    public Simulation() {
        this.rules = new ArrayList<>();
        // L'ordre d'exécution des règles du modèle de Nagel-Schreckenberg étendu
        this.rules.add(new FirstRules());
        this.rules.add(new RabattementRule());
        this.rules.add(new ChangingLaneRule());
    }

    public void setProbabiliteFreinage(double proba) {
        for (Rules rule : rules) {
            if (rule instanceof FirstRules) {
                ((FirstRules) rule).setProbaFreinage(proba);
                break;
            }
        }
    }

    public int getCurrentTick() {
        return this.currentTick;
    }

    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        Cell[][] oldCells = grid.getCells();

        // --- 1. GESTION DES ENTRÉES ET SORTIES ---
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell c = oldCells[l][p];

                // Sortie : On libère toutes les cases occupées par ce véhicule
                if (c.getType() == CellType.EXIT && c.isVehicule()) {
                    Vehicle v = c.getVehicule();
                    int rearPos = v.getX();
                    for (int i = 0; i < v.getLength(); i++) {
                        int idx = rearPos - i;
                        if (idx >= 0 && oldCells[l][idx].getVehicule() == v) {
                            oldCells[l][idx].setVehicule(null);
                        }
                    }
                }

                // Entrée : Apparition aléatoire pondérée
                if (c.getType() == CellType.ENTRY && !c.isVehicule()) {
                    if (Math.random() < 0.05) { // 5% de chance d'apparition
                        double typeRand = Math.random();
                        Vehicle newV;
                        if (typeRand < 0.70) {
                            newV = new Car(p, l, 1);
                        } else if (typeRand < 0.85) {
                            newV = new Truck(p, l, 1);
                        } else {
                            newV = new Bus(p, l, 1);
                        }

                        for (int i = 0; i < newV.getLength(); i++) {
                            int idx = p - i;
                            if (idx >= 0) {
                                oldCells[l][idx].setVehicule(newV);
                            }
                        }
                    }
                }
            }
        }

        // ÉTAPE 1 : Calculer les nouvelles vitesses/voies
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell cell = oldCells[l][p];
                if (cell.isVehicule() && cell.getVehicule().getX() == p && cell.getVehicule().getY() == l) {
                    for (Rules rule : rules) {
                        rule.apply(l, p, grid);
                    }
                }
            }
        }

        // ÉTAPE 2 : Préparer une nouvelle route vide
        Cell[][] newCells = new Cell[lanes][length];
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                newCells[l][p] = new Cell(p, l);
                newCells[l][p].setType(oldCells[l][p].getType());
            }
        }

        // ÉTAPE 3 : Déplacer physiquement les voitures
        List<Vehicle> movedVehicles = new ArrayList<>();

        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                Cell currentCell = oldCells[l][p];

                if (currentCell.isVehicule()) {
                    Vehicle v = currentCell.getVehicule();

                    if (movedVehicles.contains(v)) {
                        continue;
                    }

                    int currentSpeed = v.getSpeed();
                    int targetLane = v.getY();

                    // ⭐ LA CORRECTION EST ICI ⭐
                    // On n'utilise plus 'p' mais 'v.getX()' pour être sûr de partir de la tête !
                    int newHeadPos = (v.getX() + currentSpeed) % length;

                    // Mise à jour des coordonnées logiques du véhicule
                    v.setX(newHeadPos);

                    // Écriture du véhicule sur TOUTE sa longueur
                    for (int i = 0; i < v.getLength(); i++) {
                        int idx = (newHeadPos - i + length) % length;
                        newCells[targetLane][idx].setVehicule(v);
                    }

                    movedVehicles.add(v);
                }
            }
        }

        // ÉTAPE 4 : Remplacer l'ancienne route par la nouvelle
        grid.setCells(newCells);

        this.currentTick++;
        for (SimulationObserver observer : observers) {
            observer.onTickCompleted(this.currentTick, grid);
        }
    }
}