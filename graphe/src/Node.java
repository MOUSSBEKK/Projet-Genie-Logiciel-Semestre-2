import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class Node {
    private List<Edge> road = new ArrayList<Edge>();
    private int capacity;
    private List<Vehicle> agents = new ArrayList<Vehicle>();

    public Node(int capacity){
        this.capacity = capacity;
    }

    public int getCapacity(){
        return this.capacity;
    }

    public List<Edge> getRoad(){
        return road;
    }

    public List<Vehicle> getAgents(){
        return agents;
    }

}
