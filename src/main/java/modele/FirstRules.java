package modele;

public class FirstRules implements Rules {
    private final int VITESSE_MAX = 5;
    private double probaFreinage = 0.2;

    public void setProbaFreinage(double proba) {
        this.probaFreinage = proba;
    }

    @Override
    public void apply(int lane, int pos, Grid grid) {
        Cell cell = grid.getCells()[lane][pos];
        if (!cell.isVehicule()) return;

        Vehicle v = cell.getVehicule();
        int length = grid.getLength();
        int newSpeed = v.getSpeed();

        // 1. Radar : Calcul de la distance
        int distanceToAhead = 1;
        while (distanceToAhead <= VITESSE_MAX && !grid.getCells()[lane][(pos + distanceToAhead) % length].isVehicule()) {
            distanceToAhead++;
        }

        // 2. Accélération
        if (newSpeed < VITESSE_MAX) {
            newSpeed++;
        }

        // 3. Freinage de sécurité
        if (newSpeed >= distanceToAhead) {
            newSpeed = distanceToAhead - 1;
        }

        // 4. Freinage aléatoire (Bouchons fantômes)
        if (newSpeed > 0 && Math.random() < probaFreinage) {
            newSpeed--;
        }

        // 5. Sauvegarde
        v.setSpeed(newSpeed);
    }
}