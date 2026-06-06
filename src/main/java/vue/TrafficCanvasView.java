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

    // ⭐ Remplacer la méthode render existante dans TrafficCanvasView.java
    public void render(Grid grid, double progress) {
        GraphicsContext gc = this.getGraphicsContext2D();
        int length = grid.getLength();
        Cell[][] cells = grid.getCells();
        int laneCount = cells.length;

        // 1. Peindre l'asphalte (Fond par défaut pour les routes)
        gc.setFill(theme.asphaltColor());
        gc.fillRect(0, 0, getWidth(), getHeight());

        // 2. ⭐ NOUVEAU : Dessiner le décor (Herbe, Murs, Entrées, Sorties) ⭐
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];

                // On applique une couleur en fonction du type de cellule
                switch (cell.getType()) {
                    case GRASS:
                        gc.setFill(Color.web("#27AE60")); // Vert herbe moderne
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case WALL:
                        gc.setFill(Color.web("#7F8C8D")); // Gris bloc / mur
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY:
                        gc.setFill(Color.web("#2980B9")); // Bleu pour les zones d'apparition
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case EXIT:
                        gc.setFill(Color.web("#D35400")); // Orange/Rouge brique pour les sorties
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    default:
                        // ROAD : On ne fait rien, on garde le fond asphalte
                        break;
                }

                // Dessiner les contours des cellules de manière très discrète
                gc.setStroke(theme.emptyCellColor().deriveColor(0, 1, 1, 0.2));
                gc.setLineWidth(0.5);
                gc.strokeRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
            }
        }

        // 3. Dessiner les lignes pointillées entre les voies (uniquement si ce sont des routes)
        gc.setStroke(theme.laneLineColor());
        gc.setLineWidth(1.5);
        gc.setLineDashes(10, 15);
        for (int i = 1; i < laneCount; i++) {
            double y = i * cellSize;
            // On dessine la ligne de séparation classique
            gc.strokeLine(0, y, getWidth(), y);
        }

        // 4. DESSINER LES VOITURES (Avec interpolation fluide)
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];

                if (cell.isVehicule()) {
                    Vehicle v = cell.getVehicule();
                    int speed = v.getSpeed();

                    // Calcul de la fluidité (glissement)
                    double trueCellX = v.getX() - (speed * (1.0 - progress));

                    if (trueCellX < 0) {
                        trueCellX += length;
                    }

                    double x = trueCellX * cellSize;
                    double y = lane * cellSize;

                    // Couleur dynamique selon la vitesse
                    Color vehicleColor = speed > 0
                            ? theme.lowSpeedColor().interpolate(theme.highSpeedColor(), Math.min((double) speed / 5.0, 1.0))
                            : theme.lowSpeedColor();
                    gc.setFill(vehicleColor);
                    gc.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 6, 6);

                    // Pare-brise avant (vers la droite)
                    gc.setFill(Color.web("#1A252F"));
                    gc.fillRoundRect(x + cellSize - 8, y + 4, 4, cellSize - 8, 2, 2);

                    // Lunette arrière (vers la gauche)
                    gc.fillRect(x + 4, y + 4, 3, cellSize - 8);

                    // Phares avant (Jaunes)
                    gc.setFill(Color.LIGHTYELLOW);
                    gc.fillOval(x + cellSize - 3, y + 3, 3, 3);
                    gc.fillOval(x + cellSize - 3, y + cellSize - 6, 3, 3);
                }
            }
        }
    }
}