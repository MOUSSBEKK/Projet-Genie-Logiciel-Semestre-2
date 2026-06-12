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

/**
 * Custom VBox panel layout managing the real-time statistical sidebar display.
 * Generates dynamic JavaFX LineCharts for graphical metrics and simple text labels 
 * for non-graphical vehicle distribution metrics, updating them smoothly on every tick.
 */
public class TrafficStatsView extends VBox {
    // Keep a reference to the data series of each chart
    private final Map<String, XYChart.Series<Number, Number>> chartSeriesMap = new HashMap<>();
    private final Map<String, Label> labelMap = new HashMap<>(); // For text displays

    /**
     * Constructs a new TrafficStatsView and dynamically initializes the charts
     * and labels depending on the display capacities of registered metrics.
     *
     * @param statsManager The manager holding all simulation metrics.
     */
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
        // 1. Configure axes (X = time/ticks, Y = statistical metric value)
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Time (ticks)");
        yAxis.setLabel(metric.getName());

        // 2. Create the LineChart
        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle(metric.getName());

        // PERFORMANCE TRICKS FOR REAL-TIME RENDERING:
        lineChart.setCreateSymbols(false); // Disables big nodes/circles on each plot point
        lineChart.setAnimated(false);      // Disables transition animations that cause lag

        // 3. Create the single data series for this specific chart
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(metric.getName());
        lineChart.getData().add(series);

        // 4. Store the series for later real-time updates and add the chart component to the VBox
        chartSeriesMap.put(metric.getName(), series);
        this.getChildren().add(lineChart);
    }

    /**
     * Appends only the latest pre-calculated value point into the UI elements in real-time.
     *
     * @param tick         The current simulation tick just completed.
     * @param statsManager The manager holding updated metric calculations history.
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
                // Format text values appropriately (e.g., 12.50 -> 12.5)
                String valueStr = (latestValue % 1 == 0) ? String.format("%.0f", latestValue) : String.format("%.2f", latestValue);
                label.setText(metric.getName() + " : " + valueStr);
            }
        }
    }
}