import java.awt.font.TransformAttribute;
import java.time.LocalDateTime;
import java.util.UUID;

public class TrafficSensor {


    private String sensorId;

    // SAVOIR SUR QUEL TRONCONS IL EST ET SAVOIR A QUEL PANNEAU IL EST RATTACHER DONC IMPLEMNTER CES CLASSS VITES



    private int vehicleCount;
    private double measuredAverageSpeed;
    private double currentDensity;

    private boolean isCompromised;
    private double tamperMultiplier;
    private boolean isConnected;


    private LocalDateTime lastMeasurementTimestamp;


    public TrafficSensor() {
        this.sensorId = UUID.randomUUID().toString();
        this.isCompromised = false;
        this.isConnected = true;
        this.tamperMultiplier = 1.0;
    }





    @Override

    public String toString(){

        return " The sensor " + sensorId + " count " + vehicleCount + " vehicules " + " mesure " + measuredAverageSpeed + " averagespeed " + " with a density of " + currentDensity + " status  : " + isConnected;
    }



    @Override

    public boolean equals( Object obj){

        if ( this == obj){
            return true;
        }

        if (!(obj instanceof TrafficSensor) || obj == null){
            return false;
        }

        TrafficSensor other = (TrafficSensor) obj;

        return other.sensorId == this.sensorId;

    }







}