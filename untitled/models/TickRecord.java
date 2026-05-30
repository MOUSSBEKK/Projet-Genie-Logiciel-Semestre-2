import java.util.EnumMap;
import java.util.Map;

public class TickRecord {
    private long tick;
    private String timestamp;
    private double averageSpeed;
    private int totalVehicles;
    private int stoppedVehicles;
    private double density;
    private Map<Behavior, Integer> behaviorDistribution;

    public TickRecord(long tick, String timestamp, double averageSpeed, int totalVehicles,
                      int stoppedVehicles, double density, Map<Behavior, Integer> behaviorDistribution) {
        this.tick = tick;
        this.timestamp = timestamp;
        this.averageSpeed = averageSpeed;
        this.totalVehicles = totalVehicles;
        this.stoppedVehicles = stoppedVehicles;
        this.density = density;
        this.behaviorDistribution = new EnumMap<>(behaviorDistribution);
    }

    public long getTick() { return tick; }
    public String getTimestamp() { return timestamp; }
    public double getAverageSpeed() { return averageSpeed; }
    public int getTotalVehicles() { return totalVehicles; }
    public int getStoppedVehicles() { return stoppedVehicles; }
    public double getDensity() { return density; }
    public Map<Behavior, Integer> getBehaviorDistribution() { return behaviorDistribution; }
}