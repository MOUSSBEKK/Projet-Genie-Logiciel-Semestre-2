import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AlgorithmicRegulator {


    private String regulatorId;
    private List<TrafficSensor> managedSensors;
    private List<VariableMessageSign> managedSigns;
    private BlackBox blackBox;
    private double criticalDensityThreshold;
    private int speedReductionStep;
    private int minimumSafeSpeed;
    private int defaultSpeedLimit;
    private boolean manualOverrideActive;
    private boolean anomalyDetectionEnabled;


    public AlgorithmicRegulator(double criticalDensityThreshold, int speedReductionStep, int minimumSafeSpeed, int defaultSpeedLimit, BlackBox blackBox) {

        this.regulatorId = UUID.randomUUID().toString();
        this.managedSensors = new ArrayList<>();
        this.managedSigns = new ArrayList<>();
        this.blackBox = blackBox;
        this.criticalDensityThreshold = criticalDensityThreshold;
        this.speedReductionStep = speedReductionStep;
        this.minimumSafeSpeed = minimumSafeSpeed;
        this.defaultSpeedLimit = defaultSpeedLimit;
        this.manualOverrideActive = false;
        this.anomalyDetectionEnabled = true;
    }


    public void addSensor(TrafficSensor sensor) {
        if (sensor != null && !this.managedSensors.contains(sensor)) {
            this.managedSensors.add(sensor);
        }
    }

    public void removeSensor(TrafficSensor sensor) {
        this.managedSensors.remove(sensor);
    }

    public void addSign(VariableMessageSign sign) {
        if (sign != null && !this.managedSigns.contains(sign)) {
            this.managedSigns.add(sign);
        }
    }

    public void removeSign(VariableMessageSign sign) {
        this.managedSigns.remove(sign);
    }


    public String getRegulatorId() {
        return regulatorId;
    }

    public List<TrafficSensor> getManagedSensors() {
        return managedSensors;
    }

    public List<VariableMessageSign> getManagedSigns() {
        return managedSigns;
    }

    public BlackBox getBlackBox() {
        return blackBox;
    }

    public double getCriticalDensityThreshold() {
        return criticalDensityThreshold;
    }

    public int getSpeedReductionStep() {
        return speedReductionStep;
    }

    public int getMinimumSafeSpeed() {
        return minimumSafeSpeed;
    }

    public int getDefaultSpeedLimit() {
        return defaultSpeedLimit;
    }

    public boolean isManualOverrideActive() {
        return manualOverrideActive;
    }

    public boolean isAnomalyDetectionEnabled() {
        return anomalyDetectionEnabled;
    }


    public void setCriticalDensityThreshold(double criticalDensityThreshold) {
        this.criticalDensityThreshold = criticalDensityThreshold;
    }

    public void setSpeedReductionStep(int speedReductionStep) {
        this.speedReductionStep = speedReductionStep;
    }

    public void setMinimumSafeSpeed(int minimumSafeSpeed) {
        this.minimumSafeSpeed = minimumSafeSpeed;
    }

    public void setDefaultSpeedLimit(int defaultSpeedLimit) {
        this.defaultSpeedLimit = defaultSpeedLimit;
    }

    public void setManualOverrideActive(boolean manualOverrideActive) {
        this.manualOverrideActive = manualOverrideActive;
    }

    public void setAnomalyDetectionEnabled(boolean anomalyDetectionEnabled) {
        this.anomalyDetectionEnabled = anomalyDetectionEnabled;
    }

    @Override
    public String toString() {
        return "AlgorithmicRegulator [" + regulatorId.substring(0, 8) + "...] | " + "Managed Sensors: " + managedSensors.size() + " | " + "Managed signs: " + managedSigns.size() + " | " + "Critical Treshold: " + criticalDensityThreshold + " | " + "Step reduction of speed: " + speedReductionStep;
    }
    
}