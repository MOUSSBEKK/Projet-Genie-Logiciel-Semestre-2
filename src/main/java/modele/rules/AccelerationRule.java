package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

/**
 * Règle gérant la phase d'accélération du modèle de Nagel-Schreckenberg.
 * Si un véhicule a suffisamment d'espace libre devant lui, il augmente sa vitesse
 * jusqu'à atteindre sa vitesse maximale.
 */
public class AccelerationRule implements Rule {

    /**
     * Tente d'accélérer le véhicule présent à la position donnée si la voie est dégagée.
     * Cette méthode vérifie d'abord que nous traitons bien l'avant du véhicule
     * (pour les véhicules multi-cases comme les camions ou bus).
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    La grille du prochain état de simulation (non modifiée ici, l'accélération s'applique sur l'objet véhicule lui-même).
     * @param x           Position longitudinale sur la voie.
     * @param y           Index de la voie.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        if (!cell.isVehicle()) return;

        Vehicle v = cell.getVehicle();
        if (v == null) return;
        int targetLane = v.getY();

        // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
        // Si la boucle passe sur le milieu ou l'arrière du véhicule long, on s'arrête.
        // Cela évite que le véhicule n'accélère plusieurs fois par tour ou ne s'auto-détecte.
        if (v.getX() != x) return;
        int currentSpeed = v.getSpeed();
        int acceleration = v.getAcceleration();
        int maxSpeed = v.getMaxSpeed();
        int L_sa = currentSpeed + acceleration + 1;

        int length = currentGrid.getLength();
        int distanceToAhead = 1;

        // On observe les obstacles UNIQUEMENT dans la currentGrid depuis la case de la TÊTE (x)
        while (distanceToAhead <= L_sa && !currentGrid.getCells()[targetLane][(x + distanceToAhead) % length].isObstacle()) {
            distanceToAhead++;
        }

        // --- ZONE D'ACCÉLÉRATION ---
        if (distanceToAhead >= L_sa) {
            // On met à jour directement la vitesse de l'objet véhicule.
            // La DecelerationRule qui passera juste après dans la même boucle lira cette nouvelle valeur !
            v.setSpeed(Math.min(currentSpeed + acceleration, maxSpeed));
        }
    }
}