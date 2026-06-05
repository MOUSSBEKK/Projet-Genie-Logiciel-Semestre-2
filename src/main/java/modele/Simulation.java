package modele;

import java.util.ArrayList;
import java.util.List;

public class Simulation {

    private final List<Rule> allRule = new ArrayList<>();
    private Randomisation probaRandomisation = new Randomisation();

    public Simulation(){
        allRule.add(new Acceleration());
        allRule.add(new Deceleration());
        allRule.add(probaRandomisation);
        allRule.add(new RabattementRule());
        allRule.add(new ChangingLaneRule());
        allRule.add(new Movement());
    }

    public void setProbabiliteFreinage(double proba) {
        this.probaRandomisation.setProbaFreinage(proba);
    }

    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        
        Grid newGrid = new Grid(length,lanes);
        
        // ÉTAPE 1 : appliquer sur chaque cell les 4 régles.
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                for (int i = 0 ; i < allRule.size() ; i++ ){
                    allRule.get(i).apply(grid, p, l);
                }
            }
        }

        // ÉTAPE 2 : déplacer les véhicules.
        Cell[][] cells = grid.getCells();
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {

                Vehicle v = cells[l][p].getVehicule();

                if(v!=null){
                    newGrid.placeCar(v.getY(),v.getX(),v.getSpeed());
                }
            }
        }

        // ÉTAPE 3 : remplacer la grille.
        grid.setCells(newGrid.getCells());

    }
}