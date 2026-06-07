package vue;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.VBox;
import modele.statistics.StatisticsManager;
import modele.statistics.TrafficMetric;

import java.util.HashMap;
import java.util.Map;

public class TrafficStatsView extends VBox {

    // On garde une référence sur la série de données de chaque graphique
    private final Map<String, XYChart.Series<Number, Number>> chartSeriesMap = new HashMap<>();

    public TrafficStatsView(StatisticsManager statsManager) {
        this.setSpacing(20);
        this.setStyle("-fx-padding: 10;");

        // SOLID (OCP) : On crée automatiquement un graphique pour chaque métrique enregistrée
        for (TrafficMetric metric : statsManager.getMetrics()) {
            createChart(metric);
        }
    }

    private void createChart(TrafficMetric metric) {
        // 1. Configurer les axes (X = le temps/ticks, Y = la valeur de la statistique)
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Temps (ticks)");
        yAxis.setLabel(metric.getName());

        // 2. Créer le LineChart
        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle(metric.getName());

        // ASTUCES DE PERFORMANCE POUR LE TEMPS RÉEL :
        lineChart.setCreateSymbols(false); // Désactive les gros ronds sur chaque point
        lineChart.setAnimated(false);      // Désactive l'animation de transition qui fait ramer

        // 3. Créer la série de données unique pour ce graphique
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(metric.getName());
        lineChart.getData().add(series);

        // 4. Stocker la série pour pouvoir la mettre à jour plus tard et ajouter le graphique à la VBox
        chartSeriesMap.put(metric.getName(), series);
        this.getChildren().add(lineChart);
    }

    /**
     * Méthode appelée en temps réel pour ajouter uniquement le dernier point calculé.
     */
    public void updateRealTime(int tick, StatisticsManager statsManager) {
        for (TrafficMetric metric : statsManager.getMetrics()) {
            XYChart.Series<Number, Number> series = chartSeriesMap.get(metric.getName());

            if (series != null) {
                // On récupère la valeur tout juste calculée pour ce tick
                Double latestValue = metric.getHistory().get(tick);
                if (latestValue != null) {
                    // On injecte le point dans le graphique (JavaFX s'occupe du rafraîchissement visuel)
                    series.getData().add(new XYChart.Data<>(tick, latestValue));
                }
            }
        }
    }
}