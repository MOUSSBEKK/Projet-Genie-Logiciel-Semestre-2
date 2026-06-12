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
 * <p>
 * This class acts as a dedicated monitoring view panel inside the MVC architecture,
 * pulling updated calculation histories from the statistical business layer.
 * </p>
 * * @author YourName
 * @version 1.2
 */
public class TrafficStatsView extends VBox {

    /** Lookup map tracking chart series data pointers using metric names as identifier keys. */
    private final Map<String, XYChart.Series<Number, Number>> chartSeriesMap = new HashMap<>();

    /** Lookup map tracking textual labels using metric names as identifier keys. */
    private final Map<String, Label> labelMap = new HashMap<>();

    /**
     * Constructs a new TrafficStatsView and dynamically initializes the charts
     * and labels depending on the display capacities of registered metrics.
     *
     * @param statsManager the manager holding all underlying simulation telemetry metrics
     */
    public TrafficStatsView(StatisticsManager statsManager) {
        // Configure layout padding and spacing configurations
        this.setSpacing(10);
        this.setStyle("-fx-padding: 10; -fx-background-color: #f4f4f4;");

        // Inspect capabilities and programmatically populate the layout with appropriate components
        for (TrafficMetric metric : statsManager.getMetrics()) {
            if (metric.isDisplayableAsGraph()) {
                createChart(metric);
            } else {
                createLabel(metric);
            }
        }
    }

    /**
     * Creates and registers a standard textual label component for flat tracking.
     *
     * @param metric the telemetry target metric providing the display name
     */
    private void createLabel(TrafficMetric metric) {
        Label label = new Label(metric.getName() + " : 0");
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        // Cache the reference for direct mutations later and append to layout children
        labelMap.put(metric.getName(), label);
        this.getChildren().add(label);
    }

    /**
     * Creates, styles, and maps a real-time line chart for continuous monitoring data.
     *
     * @param metric the telemetry target metric containing charting meta-specifications
     */
    private void createChart(TrafficMetric metric) {
        // 1. Configure the horizontal (Time coordinates) and vertical (Metric scalar value) numerical axes
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Time (ticks)");
        yAxis.setLabel(metric.getName());

        // 2. Build the underlying layout LineChart element
        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle(metric.getName());

        // REAL-TIME RENDERING OPTIMIZATION HACKS:
        // By default, JavaFX attaches expensive node objects on every data point plot.
        // Disabling symbols and internal transition layouts mitigates memory overhead and prevents frame drops.
        lineChart.setCreateSymbols(false); // Disables big visual point circles/nodes on each plot coordinate
        lineChart.setAnimated(false);      // Disables default transition animations that yield rendering lag

        // 3. Bind a dedicated data tracking series row instance to the current view structure
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(metric.getName());
        lineChart.getData().add(series);

        // 4. Record the tracking series inside the registry mapping table and add the node to layout tree
        chartSeriesMap.put(metric.getName(), series);
        this.getChildren().add(lineChart);
    }

    /**
     * Appends only the latest pre-calculated value point into the UI elements in real-time.
     * Iterates across registered items, injecting the incremental dataset coordinates.
     *
     * @param tick         the current macro clock execution tick index just completed
     * @param statsManager the manager holding historical evaluation states
     */
    public void updateRealTime(int tick, StatisticsManager statsManager) {
        for (TrafficMetric metric : statsManager.getMetrics()) {
            // Pull the targeted step iteration value mapping data point out of the history logs
            Double latestValue = metric.getHistory().get(tick);
            if (latestValue == null) continue; // Skip computing updates if state records are missing for this specific step

            if (metric.isDisplayableAsGraph()) {
                // Fetch cached pointer record and append new coordinate parameters to the plot track
                XYChart.Series<Number, Number> series = chartSeriesMap.get(metric.getName());
                series.getData().add(new XYChart.Data<>(tick, latestValue));
            } else {
                // Fetch text container and print appropriate string decimal precision notations (e.g., 12.00 -> 12)
                Label label = labelMap.get(metric.getName());
                String valueStr = (latestValue % 1 == 0)
                        ? String.format("%.0f", latestValue)
                        : String.format("%.2f", latestValue);

                label.setText(metric.getName() + " : " + valueStr);
            }
        }
    }
}