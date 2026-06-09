package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Règle de randomisation (ralentissement aléatoire) inhérente au modèle de Nagel-Schreckenberg.
 * Modélise l'imperfection du comportement humain, causant des ralentissements spontanés
 * sans raison physique (création d'ondes de choc ou "bouchons fantômes").
 */
public class RandomizationRule implements Rule {
    private double probaFreinage = 0.2;

    /**
     * Ajuste la probabilité de base d'un freinage aléatoire.
     * @param proba La nouvelle probabilité (entre 0.0 et 1.0).
     */
    public void setProbaFreinage(double proba) {
        this.probaFreinage = proba;
    }

    /**
     * Applique la rège de randomisation.
     * Si le véhicule est en situation dégagée mais qu'il tire une valeur sous `probaFreinage`,
     * sa vitesse est arbitrairement diminuée. La probabilité peut varier selon le `Behavior`.
     *
     * @param currentGrid La grille actuelle.
     * @param nextGrid    Non modifiée.
     * @param x           Position x observée de la grille.
     * @param y           Voie y observée.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // Filtre de la Tête
        if (v.getX() != x || v.getY() != y) return;

        int currentSpeed = v.getSpeed();
        int acceleration = v.getAcceleration();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        while (distanceToAhead <= L_sa && !currentGrid.getCells()[y][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- DÉTERMINATION DE LA PROBABILITÉ ET DE LA FORCE DE FREINAGE ---
        double probaActuelle = probaFreinage;
        int forceFreinage = acceleration; // Freinage standard (on perd 1 niveau d'accélération)

        switch (v.getBehavior()) {
            case PANICKED:
                // Le conducteur paniqué freine beaucoup plus souvent (ex: probabilité doublée, capée à 80%)
                probaActuelle = Math.min(0.80, probaFreinage * 2.5);
                break;

            case CRAZY:
                // Le conducteur fou a une probabilité élevée de freiner (ex: 50%)
                // Mais surtout, il "pile" : sa force de freinage est décuplée
                probaActuelle = 0.50;
                forceFreinage = acceleration * 3; // Coup de frein brutal
                break;

            case DISTRACTED:
            case CALM:
            default:
                // Comportement standard
                break;
        }

        // --- RALENTISSEMENT ALÉATOIRE ---
        if (distanceToAhead >= L_sa) {
            if (Math.random() < probaActuelle) {
                // On applique la perte de vitesse selon la force définie
                v.setSpeed(Math.max(v.getSpeed() - forceFreinage, 0));
            }
        }
    }
}