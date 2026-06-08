package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Règle de freinage (décélération) gérant le respect des distances de sécurité.
 * Un véhicule va adapter sa vitesse ou freiner brutalement en fonction de la distance
 * qui le sépare de l'obstacle ou du véhicule le plus proche sur la même voie.
 */
public class DecelerationRule implements Rule {

    /**
     * Applique la logique de freinage.
     * Mesure la distance devant la tête du véhicule courant sur sa voie cible
     * et réduit la vitesse si nécessaire (maintien de croisière, freinage doux,
     * ou freinage d'urgence).
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    Non utilisée/modifiée dans cette méthode (changement d'état interne du véhicule).
     * @param x           Position longitudinale courante de la cellule analysée.
     * @param y           Index de la voie courante.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        // y = lane, x = pos
        Cell cell = currentGrid.getCells()[y][x];
        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;

        // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
        // C'est ICI qu'on empêche le camion de voir sa propre tête comme un obstacle.
        // On ne déclenche le radar de freinage que si on se trouve sur la case "avant".
        if (v.getX() != x) return;

        int targetLane = v.getY();

        // La règle utilise la vitesse actuelle (qui a pu être modifiée par l'AccelerationRule juste avant)
        int currentSpeed = v.getSpeed();

        int acceleration = v.getAcceleration();
        int L_sa = currentSpeed + acceleration + 1;
        int L_sk = currentSpeed + 1;
        int L_sd = currentSpeed;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // On observe l'espace disponible UNIQUEMENT dans la currentGrid depuis la tête (x)
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[targetLane][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- ZONES DE FREINAGE / ADAPTATION ---
        if (distanceToAhead >= L_sk && distanceToAhead < L_sa) {
            v.setSpeed(currentSpeed); // Vitesse de croisière maintenue
        }
        else if (distanceToAhead >= L_sd && distanceToAhead < L_sk) {
            v.setSpeed(Math.max(currentSpeed - acceleration, 0)); // Freinage doux
        }
        else if (distanceToAhead < L_sd) {
            v.setSpeed(Math.max(distanceToAhead - 1, 0)); // Freinage d'urgence
        }
    }
}