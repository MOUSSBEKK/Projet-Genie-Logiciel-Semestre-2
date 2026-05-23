import java.time.LocalDateTime;
import java.util.UUID;

public class TrafficSensor {


    private String sensorId;
    private Cell targetCell;
    private int vehicleCount;
    private double measuredAverageSpeed;
    private double currentDensity;
    private boolean isCompromised;
    private double tamperMultiplier;  // SERT A SIMULER UN CAPTEUR QUI SERAIS DEFECTUEUX POUR RESPECTER LETHIQUE ET DESIGN
    private boolean isConnected;
    private LocalDateTime lastMeasurementTimestamp;


    public TrafficSensor(Cell targetCell) {
        this.sensorId = UUID.randomUUID().toString();
        this.targetCell = targetCell;
        this.vehicleCount = 0;
        this.measuredAverageSpeed = 0.0;
        this.currentDensity = 0.0;
        this.isCompromised = false;
        this.tamperMultiplier = 1.0;
        this.isConnected = true;
        this.lastMeasurementTimestamp = LocalDateTime.now();
    }


    public String getSensorId() {
        return sensorId;
    }

    public Cell getTargetCell() {
        return targetCell;
    }

    public int getVehicleCount() {
        return vehicleCount;
    }

    public double getMeasuredAverageSpeed() {
        return measuredAverageSpeed;
    }

    public double getCurrentDensity() {
        return currentDensity;
    }

    public boolean isCompromised() {
        return isCompromised;
    }

    public double getTamperMultiplier() {
        return tamperMultiplier;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public LocalDateTime getLastMeasurementTimestamp() {
        return lastMeasurementTimestamp;
    }


    public void setTargetCell(Cell targetCell) {
        this.targetCell = targetCell;
    }

    public void setVehicleCount(int vehicleCount) {
        this.vehicleCount = vehicleCount;
    }

    public void setMeasuredAverageSpeed(double measuredAverageSpeed) {
        this.measuredAverageSpeed = measuredAverageSpeed;
    }

    public void setCurrentDensity(double currentDensity) {
        this.currentDensity = currentDensity;
    }

    public void setCompromised(boolean compromised) {
        this.isCompromised = compromised;
    }

    public void setTamperMultiplier(double tamperMultiplier) {
        this.tamperMultiplier = tamperMultiplier;
    }

    public void setConnected(boolean connected) {
        this.isConnected = connected;
    }

    public void setLastMeasurementTimestamp(LocalDateTime lastMeasurementTimestamp) {
        this.lastMeasurementTimestamp = lastMeasurementTimestamp;
    }


    @Override
    public String toString() {
        // Sécurité pour éviter un NullPointerException si la cellule n'est pas encore assignée
        String position = (targetCell != null) ? "x=" + targetCell.getX() + ", y=" + targetCell.getY() : "Non placé";

        return "TrafficSensor [" + sensorId.substring(0, 8) + "...] " + "located in  (" + position + ") | " +"Véhicles: " + vehicleCount + " | " +"Average speed: " + measuredAverageSpeed + " | " +"Status: " + (isConnected ? "Online" : "Offline");
    }

}