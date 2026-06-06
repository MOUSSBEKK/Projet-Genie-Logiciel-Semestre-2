package modele;

public class inputCell extends Cell{
    
    private double probaApparition;

    public inputCell(int x, int y, double proba){
        super(x,y);
        this.probaApparition = proba;
    }

}
