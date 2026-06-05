package vue;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class TrafficCanvasView extends Canvas {
    private final SimulationTheme theme;
    private final double cellSize;

    public TrafficCanvasView(int length, int laneCount, double cellSize, SimulationTheme theme) {
        super(length * cellSize, laneCount * cellSize);
        this.cellSize = cellSize;
        this.theme = theme;
    }

    // ⭐ Ajout du paramètre 'progress' (de 0.0 à 1.0)
    public void render(Grid grid, double progress) {
        GraphicsContext gc = this.getGraphicsContext2D();
        int length = grid.getLength();
        Cell[][] cells = grid.getCells();
        int laneCount = cells.length;

        // 1. Peindre l'asphalte (Fond)
        gc.setFill(theme.asphaltColor());
        gc.fillRect(0, 0, getWidth(), getHeight());

        // 2. Dessiner les contours des cellules (Grille)
        gc.setStroke(theme.emptyCellColor().deriveColor(0, 1, 1, 0.4));
        gc.setLineWidth(0.5);
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                gc.strokeRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
            }
        }

        // 3. Dessiner les lignes pointillées entre les voies
        gc.setStroke(theme.laneLineColor());
        gc.setLineWidth(1.5);
        gc.setLineDashes(10, 15);
        for (int i = 1; i < laneCount; i++) {
            double y = i * cellSize;
            gc.strokeLine(0, y, getWidth(), y);
        }

        // 4. ⭐ DESSINER LES VOITURES (Avec interpolation fluide) ⭐
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];

                if (cell.isVehicule()) {
                    Vehicle v = cell.getVehicule();
                    // Dessiner uniquement depuis la cellule tête pour éviter les doublons
                    if (v.getX() != pos) continue;

                    int speed = v.getSpeed();
                    int L = v.getLength();

                    // --- LA MAGIE DE LA FLUIDITÉ ---
                    double headTrueX = v.getX() - (speed * (1.0 - progress));
                    if (headTrueX < 0) headTrueX += length;

                    // Calculer la position du début (queue) du véhicule
                    double tailTrueX = headTrueX - (L - 1);
                    if (tailTrueX < 0) tailTrueX += length;

                    double x = tailTrueX * cellSize;
                    double y = lane * cellSize;
                    double width = cellSize * L;

                    // --- LE DESIGN DE LA VOITURE ---
                    Color vehicleColor = speed > 0
                            ? theme.lowSpeedColor().interpolate(theme.highSpeedColor(), Math.min((double) speed / 5.0, 1.0))
                            : theme.lowSpeedColor();
                    gc.setFill(vehicleColor);
                    gc.fillRoundRect(x + 2, y + 2, width - 4, cellSize - 4, 6, 6);

                    // Pare-brise et phares : ajuster pour la longueur minimale
                    gc.setFill(Color.web("#1A252F"));
                    gc.fillRoundRect(x + width - 8, y + 4, 4, cellSize - 8, 2, 2);
                    gc.fillRect(x + 4, y + 4, 3, cellSize - 8);
                    gc.setFill(Color.LIGHTYELLOW);
                    gc.fillOval(x + width - 3, y + 3, 3, 3);
                    gc.fillOval(x + width - 3, y + cellSize - 6, 3, 3);
                }
            }
        }
    }
}