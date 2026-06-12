package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Randomization rule (random deceleration) inherent to the Nagel-Schreckenberg model.
 * Models the imperfection of human behavior, causing spontaneous slowdowns
 * without any physical reason (creating shockwaves or "phantom traffic jams").
 */
public class RandomizationRule implements Rule {
    private double probaFreinage = 0.2;

    /**
     * Adjusts the base probability of a random deceleration.
     * @param proba The new probability (between 0.0 and 1.0).
     */
    public void setProbaFreinage(double proba) {
        this.probaFreinage = proba;
    }

    /**
     * Applies the randomization rule.
     * If the vehicle draws a value below `probaFreinage`, its speed is
     * arbitrarily decreased. The probability can vary according to the `Behavior`.
     *
     * @param currentGrid The current grid.
     * @param nextGrid    Unmodified.
     * @param x           Observed x position on the grid.
     * @param y           Observed y lane.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // Head Filter : on applique la règle uniquement sur la case de tête du véhicule
        if (v.getX() != x || v.getY() != y) return;

        // --- DETERMINATION OF PROBABILITY AND BRAKING FORCE ---
        double probaActuelle = probaFreinage;

        // Le freinage aléatoire est mtn proportionnel à la vitesse actuelle.

        int forceFreinage = (int) Math.ceil(v.getSpeed() / 2.0);

        switch (v.getBehavior()) {
            case PANICKED:
                probaActuelle = Math.min(0.80, probaFreinage * 2.5);
                break;

            case CRAZY:
                probaActuelle = 0.50;
                // Le fou pile sur les freins : il perd quasiment toute sa vitesse,
                // qu'il soit en voiture, en bus ou en camion.
                forceFreinage = Math.max(v.getSpeed() - 1, 1);
                break;

            case DISTRACTED:
            case CALM:
            default:
                break;
        }

        // --- RANDOM DECELERATION ---
        // S'applique sans condition d'espace libre pour créer de véritables bouchons fantômes
        if (Math.random() < probaActuelle) {
            // Apply speed reduction according to the defined force, without going below 0
            v.setSpeed(Math.max(v.getSpeed() - forceFreinage, 0));
        }
    }
}