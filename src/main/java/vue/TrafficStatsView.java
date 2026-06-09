package vue;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import modele.statistics.StatisticsManager;
import modele.statistics.TrafficMetric;

import java.util.HashMap;
import java.util.Map;

public class TrafficStatsView extends VBox {
    // On garde une référence sur la série de données de chaque graphique
    private final Map<String, XYChart.Series<Number, Number>> chartSeriesMap = new HashMap<>();
    private final Map<String, Label> labelMap = new HashMap<>(); // Pour les affichages texte

    public TrafficStatsView(StatisticsManager statsManager) {
        this.setSpacing(10);
        this.setStyle("-fx-padding: 10; -fx-background-color: #f4f4f4;");

        for (TrafficMetric metric : statsManager.getMetrics()) {
            if (metric.isDisplayableAsGraph()) {
                createChart(metric);
            } else {
                createLabel(metric);
            }
        }
    }

    private void createLabel(TrafficMetric metric) {
        Label label = new Label(metric.getName() + " : 0");
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        labelMap.put(metric.getName(), label);
        this.getChildren().add(label);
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
            Double latestValue = metric.getHistory().get(tick);
            if (latestValue == null) continue;

            if (metric.isDisplayableAsGraph()) {
                XYChart.Series<Number, Number> series = chartSeriesMap.get(metric.getName());
                series.getData().add(new XYChart.Data<>(tick, latestValue));
            } else {
                Label label = labelMap.get(metric.getName());
                // Formater le texte (ex: 12.50 -> 12.5)
                String valueStr = (latestValue % 1 == 0) ? String.format("%.0f", latestValue) : String.format("%.2f", latestValue);
                label.setText(metric.getName() + " : " + valueStr);
            }
        }
    }
}