import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class AlgorithmicRegulator {


    private String regulatorId;
    private List<TrafficSensor> managedSensors;

  // AJOUTER UNE LISTE DE TOUT LES PANNEAUX DU GRAPH AUTOROUTE ET LA CLASS BLACKBOX PLUS TARD POUR DES SOUCIS ETHIQUES


    private double criticalDensityThreshold;
    private int speedReductionStep;
    private int minimumSafeSpeed;
    private int defaultSpeedLimit;


    private boolean manualOverrideActive;
    private boolean anomalyDetectionEnabled;  // SASSURE DE REGARDER SES COLLEGES CAPTEURS POUR CHECKER SI IL DIS PAS NIMPORTE QUOI

    public AlgorithmicRegulator(double criticalDensityThreshold, int speedReductionStep , int minimumSafeSpeed , int defaultSpeedLimit,  List<TrafficSensor> managedsensors) {
        this.regulatorId = UUID.randomUUID().toString();
        this.criticalDensityThreshold = criticalDensityThreshold;
        this.speedReductionStep = speedReductionStep;
        this.minimumSafeSpeed = minimumSafeSpeed;
        this.defaultSpeedLimit = defaultSpeedLimit;
        this.managedSensors = managedsensors;
        this.manualOverrideActive = false;
        this.anomalyDetectionEnabled = true;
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

        return other.regulatorId== this.regulatorId;

    }

    
}