package vue;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import modele.Cell;
import modele.Grid;

public class TrafficCanvasView extends Canvas {
    private final SimulationTheme theme;
    private final double cellSize;

    public TrafficCanvasView(int length, int laneCount, double cellSize, SimulationTheme theme) {
        // Définit la taille de la zone de dessin en fonction de la taille de la grille
        super(length * cellSize, laneCount * cellSize);
        this.cellSize = cellSize;
        this.theme = theme;
    }

    public void render(Grid grid) {
        GraphicsContext gc = this.getGraphicsContext2D();
        int length = grid.getLength();
        Cell[][] cells = grid.getCells();
        int laneCount = cells.length;

        // 1. Peindre le fond (Asphalte)
        gc.setFill(theme.asphaltColor());
        gc.fillRect(0, 0, getWidth(), getHeight());

        // 2. Parcourir la grille métier pour dessiner les véhicules
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];
                double x = pos * cellSize;
                double y = lane * cellSize;

                if (cell.isVehicule()) {
                    // Couleur dynamique : tend vers le vert si la vitesse est élevée, rouge si lente
                    Color vehicleColor = cell.getMaxSpeed() > 0
                            ? theme.lowSpeedColor().interpolate(theme.highSpeedColor(), Math.min((double) cell.getMaxSpeed() / 5.0, 1.0))
                            : theme.lowSpeedColor();

                    gc.setFill(vehicleColor);
                    // Rendu épuré : légers arrondis
                    gc.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 6, 6);
                } else {
                    // Contours subtils pour visualiser la grille cellulaire
                    gc.setStroke(theme.emptyCellColor().deriveColor(0, 1, 1, 0.4));
                    gc.setLineWidth(0.5);
                    gc.strokeRect(x, y, cellSize, cellSize);
                }
            }
        }

        // 3. Lignes de démarcation entre les voies (pointillés)
        gc.setStroke(theme.laneLineColor());
        gc.setLineWidth(1.5);
        gc.setLineDashes(10, 15);

        for (int i = 1; i < laneCount; i++) {
            double y = i * cellSize;
            gc.strokeLine(0, y, getWidth(), y);
        }
    }
}