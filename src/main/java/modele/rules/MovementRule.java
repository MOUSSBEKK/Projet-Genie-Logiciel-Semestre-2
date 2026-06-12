package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;
import modele.CellType;

/**
 * Règle gérant le déplacement effectif des véhicules sur la grille.
 * Construit l'état futur en plaçant le véhicule (avec toute sa longueur)
 * sur sa nouvelle case. S'occupe de valider l'absence de collisions
 * et gère les annulations de changement de voie au cas où la voie cible s'avère occupée dans le futur.
 */
public class MovementRule implements Rule {
    /**
     * Applique la rège de mouvement final.
     * Enregistre la nouvelle position calculée du véhicule dans la grille physique de futur (nextGrid)
     * tout en vérifiant que le placement est possible pour toute la longueur du véhicule.
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    La grille du prochain état, sur laquelle les véhicules sont concrètement déplacés.
     * @param x           Position longitudinale courante.
     * @param y           Voie courante.
     */
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell currentCell = currentGrid.getCells()[y][x];
        if (!currentCell.isVehicle()) return;

        Vehicle v = currentCell.getVehicle();

        // SÉCURITÉ VÉHICULES LONGS : On ne traite le véhicule que par sa tête
        if (v.getX() != x) return;

        // SÉCURITÉ SORTIE : Si le véhicule est déjà marqué comme sorti, on s'arrête
        if (v.isExited()) return;

        int length = currentGrid.getLength();
        int targetLane = v.getY(); // Voie demandée (potentiellement modifiée par le changement de voie)
        int requestedSpeed = v.getSpeed();

        // 1. VÉRIFICATION DU TRAJET SUR LA VOIE CIBLE
        int safeDistance = 0;
        boolean collisionDetected = false;

        for (int d = 1; d <= requestedSpeed; d++) {
            int checkX = (x + d) % length;

            // Cas A : Obstacle (mur, herbe, voiture) -> On s'arrête AVANT la case
            if (nextGrid.getCells()[targetLane][checkX].isObstacle()) {
                collisionDetected = true;
                break;
            }

            // La case est valide, on l'ajoute à la distance franchissable
            safeDistance++;

            // Cas B : Sortie (Exit) -> On s'arrête SUR la case (on ne va pas plus loin)
            if (nextGrid.getCells()[targetLane][checkX].isExit()) {
                break;
            }
        }

        // 2. GESTION DU CONFLIT ET REPLI SÉCURISÉ SUR LA VOIE D'ORIGINE
        if (collisionDetected) {
            // Si le problème a eu lieu lors d'un changement de voie, on retourne sur la voie de départ
            if (targetLane != y) {
                v.setY(y);
                targetLane = y;

                // On recalcule entièrement le trajet disponible sur la voie d'origine
                safeDistance = 0;
                for (int d = 1; d <= requestedSpeed; d++) {
                    int checkX = (x + d) % length;

                    if (nextGrid.getCells()[targetLane][checkX].isObstacle()) {
                        break;
                    }

                    safeDistance++;

                    if (nextGrid.getCells()[targetLane][checkX].isExit()) {
                        break;
                    }
                }
            }
        }

        // On applique la vitesse finale validée (bridée par un obstacle ou une sortie)
        v.setSpeed(safeDistance);
        int newX = (x + v.getSpeed()) %length;
        // 3. PLACEMENT DE TOUT LE CORPS DANS LA GRILLE DU FUTUR (nextGrid)
        for (int i = 0; i < v.getLength(); i++) {
            
            int bodyX = (newX - i + length)%length;
            if(bodyX>length && nextGrid.getCells()[targetLane][length-1].getType() == CellType.EXIT){
                bodyX = length-1;
            }
            else{
                bodyX = bodyX %length;
            }
            nextGrid.getCells()[targetLane][bodyX].setVehicle(v);
        }

        // 4. MISE À JOUR DES COORDONNÉES LOGIQUES
        v.setX(newX);
    }
}