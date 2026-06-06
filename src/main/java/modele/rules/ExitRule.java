package modele.rules;

import modele.*;

public class ExitRule implements Rule {
    @Override
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y) {
        Cell cell = currentGrid.getCells()[y][x];

        // Si la cellule est une sortie et contient un véhicule, on le supprime
        if (cell.getType() == CellType.EXIT && cell.isVehicle()) {
            Vehicle v = cell.getVehicle();
            // On libère toutes les cases occupées par le véhicule
            for (int i = 0; i < v.getLength(); i++) {
                int idx = v.getX() - i;
                if (idx >= 0 && idx < currentGrid.getLength()) {
                    currentGrid.getCells()[y][idx].setVehicle(null);
                }
            }
        }
    }
}