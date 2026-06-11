package modele.rules;
import modele.*;

public class LooperRule implements Rule{
    private int xOtherLoop;
    private int yOtherLoop;
    private int identity;

    /**
     * Identifie si un véhicule est sur une case de Looper.
     * Si c'est le cas le vehicule et remis à l'emplacement du second Looper.
     *
     * @param currentGrid Non utilisée ici.
     * @param nextGrid    La future grille.
     * @param x           Position longitudinale.
     * @param y           Voie courante.
     */
    public void apply(Grid currentGrid, Grid nextGrid, int x, int y){
        Cell cell = currentGrid.getCells()[y][x];

        // Si la cellule est un loop et contient un véhicule
        if (cell.getType() == CellType.LOOPER && cell.isVehicle()) {
            if(cell.getLooper() == null) return;
            this.xOtherLoop=cell.getLooper().getXotherLooper();
            this.yOtherLoop=cell.getLooper().getYotherLooper();
            System.out.println("x: "+xOtherLoop);
            
            identity=cell.getLooper().getIdentity();
            Cell loopCell = currentGrid.getCells()[this.yOtherLoop][this.xOtherLoop];
            Vehicle v = cell.getVehicle();

            // ⭐ SÉCURITÉ VÉHICULES LONGS : Filtre de la Tête ⭐
            if (v.getX() != x || v.getY() != y) return;
            //on regarde si il y a un véhicule sur la case d'arrivé.
            if(loopCell.isVehicle()) return;
            if(v.isLooped()) return;
            currentGrid.removeCar(y, x);
            loopCell.setVehicle(v);
            v.setX(xOtherLoop);
            v.setY(yOtherLoop);
            v.setLooped(true);
        }
    }



    /**
     * Definie l'identiter du looper.
     * @param id L'identité du looper.
     */
    public void setIdentity(int id){ this.identity = id;}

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
     * @return L'identité du looper.
     */
    public int getIdentity() { return this.identity; }

    /**
     * @return Le x du looper jumeaux.
     */
    public int getXotherLooper() { return this.xOtherLoop; }

    /**
     * @return Le y du looper jumeaux.
     */
    public int getYotherLooper() { return this.yOtherLoop; }
    
}
