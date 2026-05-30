import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class BlackBox {

    private List<TickRecord> history;
    private DateTimeFormatter timeFormatter;
    private long currentTick;

    public BlackBox() {
        this.history = new ArrayList<>();
        this.timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        this.currentTick = 0;
        System.out.println("BlackBox recording system initialized.");
    }

    public void recordTickData(Road road) {
        this.currentTick++;
        String preciseTimestamp = LocalDateTime.now().format(timeFormatter);

        int currentTotalSpeed = 0;
        int currentStopped = 0;
        int vehicleCount = 0;
        Map<Behavior, Integer> currentBehaviors = new EnumMap<>(Behavior.class);

        for (Behavior b : Behavior.values()) {
            currentBehaviors.put(b, 0);
        }

        Cell[][] cells = road.getCells();
        int totalCells = cells.length * cells[0].length;

        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {

                if (!cells[i][j].isEmpty() && cells[i][j].getVehicle() != null) {
                    Vehicle v = cells[i][j].getVehicle();
                    int speed = cells[i][j].getSpeed();

                    currentTotalSpeed += speed;
                    vehicleCount++;

                    if (speed == 0) {
                        currentStopped++;
                    }

                    if (v.getBehavior() != null) {
                        currentBehaviors.put(v.getBehavior(), currentBehaviors.getOrDefault(v.getBehavior(), 0) + 1);
                    }
                }
            }
        }

        double avgSpeed = vehicleCount > 0 ? (double) currentTotalSpeed / vehicleCount : 0.0;
        double density = (double) vehicleCount / totalCells;

        // Ici, on instancie la classe TickRecord
        TickRecord snapshot = new TickRecord(
                currentTick,
                preciseTimestamp,
                avgSpeed,
                vehicleCount,
                currentStopped,
                density,
                currentBehaviors
        );

        history.add(snapshot);
    }

    public TickRecord getLastRecord() {
        if (history.isEmpty()) return null;
        return history.get(history.size() - 1);
    }

    public List<TickRecord> getFullHistory() {
        return history;
    }

    public void exportToCSV(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("Tick,Timestamp,AvgSpeed,TotalVehicles,StoppedVehicles,Density,Calm,Distracted,Panicked,Crazy,Aggressive\n");

            for (TickRecord record : history) {
                writer.write(String.format("%d,%s,%.2f,%d,%d,%.4f,%d,%d,%d,%d,%d\n",
                        record.getTick(),
                        record.getTimestamp(),
                        record.getAverageSpeed(),
                        record.getTotalVehicles(),
                        record.getStoppedVehicles(),
                        record.getDensity(),
                        record.getBehaviorDistribution().getOrDefault(Behavior.CALM, 0),
                        record.getBehaviorDistribution().getOrDefault(Behavior.DISTRACTED, 0),
                        record.getBehaviorDistribution().getOrDefault(Behavior.PANICKED, 0),
                        record.getBehaviorDistribution().getOrDefault(Behavior.CRAZY, 0),
                        record.getBehaviorDistribution().getOrDefault(Behavior.AGGRESSIVE, 0)
                ));
            }
            System.out.println("Analytics successfully exported to " + filename);
        } catch (IOException e) {
            System.err.println("Error while exporting BlackBox data: " + e.getMessage());
        }
    }
}