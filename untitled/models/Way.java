import java.util.ArrayList;
import java.util.List;

public class Way {
    private List<Vehicle> vehiclesOnWay;

    public Way() {
        this.vehiclesOnWay = new ArrayList<>();
    }

    public List<Vehicle> getVehiclesOnWay() {
        return vehiclesOnWay;
    }

    public void addVehicle(Vehicle v) {
        vehiclesOnWay.add(v);
    }

    public void removeVehicle(Vehicle v) {
        vehiclesOnWay.remove(v);
    }
}