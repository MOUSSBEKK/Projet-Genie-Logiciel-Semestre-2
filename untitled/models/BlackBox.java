import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BlackBox {

    private List<String> eventHistory;
    private DateTimeFormatter timeFormatter;

    public BlackBox() {
        this.eventHistory = new ArrayList<>();
        this.timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        System.out.println("BlackBox recording system initialized.");
    }



}