import java.time.LocalDateTime;
import java.util.UUID;

public class TrafficSensor {

    private String sensorId;

    //AJOUTER LA ROUTE SUR LEQUEL IL EST ( l'arête)

    private VariableMessageSign associatedSign;

    private int vehicleCount;
    private double measuredAverageSpeed;
    private double currentDensity;

    private boolean isCompromised;
    private double tamperMultiplier;
    private boolean isConnected;

    private LocalDateTime lastMeasurementTimestamp;

    // Constructor updated to include spatial dependencies
    public TrafficSensor( VariableMessageSign variableMessageSign, int vehicleCount , double measuredAverageSpeed, double currentDensity) {


        this.sensorId = UUID.randomUUID().toString();
        this.associatedSign = variableMessageSign;
        this.vehicleCount = vehicleCount;
        this.measuredAverageSpeed = measuredAverageSpeed;
        this.currentDensity = currentDensity;
        this.isCompromised = false;
        this.isConnected = true;
        this.tamperMultiplier = 1.0;
    }

    @Override
    public String toString() {
        return "The sensor " + sensorId + " counts " + vehicleCount +
                " vehicles, measures " + measuredAverageSpeed +
                " average speed with a density of " + currentDensity +
                ", status: " + (isConnected ? "Online" : "Offline");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TrafficSensor) || obj == null) {
            return false;
        }

        TrafficSensor other = (TrafficSensor) obj;

        // FIXED: Always use .equals() to compare Strings in Java, never ==
        return this.sensorId.equals(other.sensorId);
    }
}