import java.util.UUID;

public class VariableMessageSign {


    private String signId;

    // AJOUTER LA PORTION DE LA ROUTE ( l'arêtes)  SUR LEQUEL IL VA SE POSER

    private double kilometricPosition;


    private int displayedSpeedLimit;
    private String warningMessage;
    private boolean isCompromised;
    private int maliciousSpeedLimit;


    public VariableMessageSign(double position , int displayedSpeedLimit , boolean isCompromised) {

        this.signId = UUID.randomUUID().toString();
        this.kilometricPosition = position;
        this.displayedSpeedLimit = displayedSpeedLimit;
        this.isCompromised = isCompromised;
        this.warningMessage = "";
    }


    public int getDisplayedSpeedLimit() {
        return this.displayedSpeedLimit;
    }

    public double getKilometricPosition() {
        return kilometricPosition;
    }

    public String getSignId() {
        return signId;
    }



    @Override

    public String toString(){

        return " The VMS " + signId + " display this speed : " + displayedSpeedLimit + " its status : " + isCompromised;
    }


    @Override

    public boolean equals( Object obj){

        if ( this == obj){
            return true;
        }

        if (!(obj instanceof VariableMessageSign) || obj == null){
            return false;
        }

        VariableMessageSign other = (VariableMessageSign) obj;

        return other.signId == this.signId;

    }

    

}