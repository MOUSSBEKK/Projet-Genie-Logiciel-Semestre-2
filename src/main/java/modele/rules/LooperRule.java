package modele.rules;
import modele.*;

public class LooperRule implements Rule{
    private int xOtherLoop;
    private int yOtherLoop;

    /**
     * Identifie si un véhicule est sur une case de Looper.
     * Si c'est le cas le vehicule et remis à l'emplacement du second Looper.
     *
     * @param currentGrid La grille actuelle de simulation.
     * @param nextGrid    Non utilisée ici.
     * @param x           Position longitudinale.
     * @param y           Voie courante.
     */
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y){
        Cell cell = currentGrid.getCells()[y][x];

        // Si la cellule est un loop et contient un véhicule
        if (cell.getType() == CellType.LOOPER && cell.isVehicle()) {
            Vehicle v = cell.getVehicle();
            if (v.getX() != x || v.getY() != y) return;
            if (cell.getLooper() == null) return;
            if (v.isLooped()) return;
            this.xOtherLoop = cell.getLooper().getXotherLooper();
            this.yOtherLoop = cell.getLooper().getYotherLooper();
            System.out.println(xOtherLoop);
            System.out.println(yOtherLoop);
            Cell nextCell = currentGrid.getCells()[this.yOtherLoop][this.xOtherLoop];
            if(nextCell.isVehicle()) return;
            currentGrid.removeCar(y,x);
            nextCell.setVehicle(v);
            v.setX(this.xOtherLoop);
            v.setY(this.yOtherLoop);
            //v.setLooped(true);
            
        }
    }


    /**
     * Definie le x du looper jumeaux
     * @param x Le x de son looper jumeaux.
     */
    public void setXotherLooper(int x){ this.xOtherLoop = x;}

    /**
     * Definie le y du looper jumeaux
     * @param y Le y de son looper jumeaux.
     */
    public void setYotherLooper(int y){ this.yOtherLoop = y;}

    /**
     * @return Le x du looper jumeaux.
     */
    public int getXotherLooper() { return this.xOtherLoop; }

    /**
     * @return Le y du looper jumeaux.
     */
    public int getYotherLooper() { return this.yOtherLoop; }
    
}
