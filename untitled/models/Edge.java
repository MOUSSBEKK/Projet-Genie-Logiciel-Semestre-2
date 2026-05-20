import  java.util.ArrayList;
import java.util.List;

public class Edge {
    private int speed_limit;
    private int dynamic_speed;
    private Node from;
    private Node to;
    private int lentgh;
    private List<Way> ways = new ArrayList<Way>();

    public Edge(int speed_limit, Node from, Node to, int lentgh, int numberWay){
        this.speed_limit = speed_limit;
        this.dynamic_speed = speed_limit;
        this.from = from;
        this.to = to;
        this.lentgh = lentgh;
    }

    public int getSpeed_limit() {
        return speed_limit;
    }
    public void setDynamic_speed(int dynamic_speed) {
        if (dynamic_speed < this.speed_limit)
            this.dynamic_speed = dynamic_speed;
    }
    public int getDynamic_speed() {
        return  dynamic_speed;
    }
    public Node getFrom() {
        return from;
    }
    public Node getTo() {
        return to;
    }

}
