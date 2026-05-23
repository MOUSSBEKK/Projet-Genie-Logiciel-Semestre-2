import java.util.UUID;

public class VariableMessageSign {


    private String signId;
    private Cell locationCell;
    private int displayedSpeedLimit;
    private String warningMessage;
    private boolean isCompromised;
    private int maliciousSpeedLimit;


    public VariableMessageSign(Cell locationCell, int defaultSpeedLimit) {
        this.signId = UUID.randomUUID().toString();
        this.locationCell = locationCell;
        this.displayedSpeedLimit = defaultSpeedLimit;
        this.warningMessage = "";
        this.isCompromised = false;
        this.maliciousSpeedLimit = 0;
    }


    public String getSignId() {
        return signId;
    }

    public Cell getLocationCell() {
        return locationCell;
    }

    public int getDisplayedSpeedLimit() {
        return displayedSpeedLimit;
    }

    public String getWarningMessage() {
        return warningMessage;
    }

    public boolean isCompromised() {
        return isCompromised;
    }

    public int getMaliciousSpeedLimit() {
        return maliciousSpeedLimit;
    }


    public void setLocationCell(Cell locationCell) {
        this.locationCell = locationCell;
    }

    public void setDisplayedSpeedLimit(int displayedSpeedLimit) {
        this.displayedSpeedLimit = displayedSpeedLimit;
    }

    public void setWarningMessage(String warningMessage) {
        this.warningMessage = warningMessage;
    }

    public void setCompromised(boolean compromised) {
        isCompromised = compromised;
    }

    public void setMaliciousSpeedLimit(int maliciousSpeedLimit) {
        this.maliciousSpeedLimit = maliciousSpeedLimit;
    }



    @Override
    public String toString() {
        String position = (locationCell != null) ? "x=" + locationCell.getX() + ", y=" + locationCell.getY() : "Not placed";
        String status = isCompromised ? "[Hacked - Fake limit: " + maliciousSpeedLimit + "]" : "[Secured]";

        return "VMS [" + signId.substring(0, 8) + "...] " +
                "in (" + position + ") | " +
                "Displayed Limit: " + displayedSpeedLimit + " | " +
                "Message: '" + warningMessage + "' | " +
                "Status: " + status;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof VariableMessageSign) || obj == null) {
            return false;
        }
        VariableMessageSign other = (VariableMessageSign) obj;
        return this.signId.equals(other.signId);
    }

    @Override
    public int hashCode() {
        return signId.hashCode();
    }

}