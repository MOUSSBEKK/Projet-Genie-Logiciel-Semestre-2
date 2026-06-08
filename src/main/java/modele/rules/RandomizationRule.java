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
        // y = lane, x = pos
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
        // On ne teste la probabilité de ralentissement aléatoire qu'une seule fois par tick,
        // exclusivement lorsque la boucle se trouve sur la case avant (la tête).
        if (v.getX() != x || v.getY() != y) return;

        // On prend la vitesse telle qu'elle a été calculée par Accel/Decel juste avant
        int currentSpeed = v.getSpeed();

        int acceleration = v.getAcceleration();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // On recalcule la distance en observant strictement currentGrid depuis la tête (x)
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[y][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- RALENTISSEMENT ALÉATOIRE ---
        double probaActuelle = (v.getBehavior() == Vehicle.Behavior.CRAZY) ? 0.50 : probaFreinage;

        // Le ralentissement aléatoire ne s'applique que si la voie est libre devant la tête
        if (distanceToAhead >= L_sa) {
            if (Math.random() < probaActuelle) {
                // On ralentit à partir de la vitesse finale actuelle de l'objet
                v.setSpeed(Math.max(v.getSpeed() - acceleration, 0));
            }
        }
    }
}