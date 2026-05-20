import java.time.LocalDateTime;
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


    public AlgorithmicRegulator(double criticalDensityThreshold, int speedReductionStep, int minimumSafeSpeed, int defaultSpeedLimit, List<TrafficSensor> managedSensors, List<VariableMessageSign> managedSigns, BlackBox blackBox) {

        this.regulatorId = UUID.randomUUID().toString();
        this.criticalDensityThreshold = criticalDensityThreshold;
        this.speedReductionStep = speedReductionStep;
        this.minimumSafeSpeed = minimumSafeSpeed;
        this.defaultSpeedLimit = defaultSpeedLimit;
        this.managedSensors = managedSensors;
        this.managedSigns = managedSigns;
        this.blackBox = blackBox;
        this.manualOverrideActive = false;
        this.anomalyDetectionEnabled = true;
    }




    public String getRegulatorId() {
        return regulatorId;
    }

    @Override

    public String toString(){

        return " The Regulator " + regulatorId + " has a criticalDensityThreshold of " + criticalDensityThreshold + " and a speedReductionStep of " + speedReductionStep;
    }



    @Override

    public boolean equals( Object obj){

        if ( this == obj){
            return true;
        }

        if (!(obj instanceof AlgorithmicRegulator) || obj == null){
            return false;
        }

        AlgorithmicRegulator other = (AlgorithmicRegulator) obj;

        return this.regulatorId.equals(other.regulatorId);

    }


}