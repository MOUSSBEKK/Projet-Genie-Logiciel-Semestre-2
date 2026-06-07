package modele.rules;

import modele.*;

public class ExitRule implements Rule {
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        // Si la cellule est une sortie et contient un véhicule
        if (cell.getType() == CellType.EXIT && cell.isVehicle()) {
            Vehicle v = cell.getVehicle();

            // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
            if (v.getX() != x || v.getY() != y) return;

            // On ne détruit pas la currentGrid ! On marque juste le véhicule pour la MovementRule
            v.setExited(true);
        }
    }
}