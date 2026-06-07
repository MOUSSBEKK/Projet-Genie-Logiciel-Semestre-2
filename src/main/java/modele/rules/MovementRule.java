package modele.rules;

import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class MovementRule implements Rule {
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell currentCell = currentGrid.getCells()[y][x];
        if (!currentCell.isVehicle()) return;

        Vehicle v = currentCell.getVehicle();

        // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
        // On ne traite le véhicule que lorsque la boucle passe sur sa case avant.
        if (v.getX() != x) return;

        // 🛑 SÉCURITÉ SORTIE : Si le véhicule doit sortir, on ne le copie pas dans le futur
        if (v.isExited()) return;

        int length = currentGrid.getLength();
        int newX = (x + v.getSpeed()) % length;
        int targetLane = v.getY(); // La voie potentiellement modifiée par les règles de dépassement/rabattement

        // 1. VÉRIFICATION DE SÉCURITÉ SUR TOUTE LA LONGUEUR (Dans la grille du futur)
        boolean collisionDetected = false;
        for (int i = 0; i < v.getLength(); i++) {
            // On calcule la position de chaque segment du corps (de l'avant vers l'arrière)
            int bodyX = (newX - i + length) % length;

            if (nextGrid.getCells()[targetLane][bodyX].isObstacle()) {
                collisionDetected = true;
                break;
            }
        }

        // 2. GESTION DU CONFLIT DE VOIE
        if (collisionDetected) {
            // Si le changement de voie pose problème, on force le véhicule à rester sur sa voie d'origine
            v.setY(y);
            targetLane = y;
            newX = (x + v.getSpeed()) % length; // Recalcul de la position de la tête sur la voie d'origine
        }

        // 3. PLACEMENT DE TOUT LE CORPS DANS LA GRILLE DU FUTUR (nextGrid)
        for (int i = 0; i < v.getLength(); i++) {
            int bodyX = (newX - i + length) % length;
            nextGrid.getCells()[targetLane][bodyX].setVehicle(v);
        }

        // 4. MISE À JOUR DES COORDONNÉES LOGIQUES DU VÉHICULE
        v.setX(newX);
    }
}