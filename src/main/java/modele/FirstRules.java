package modele;

public class FirstRules implements Rules {
    private final int VITESSE_MAX = 5;
    private final double PROBA_FREINAGE = 0.2;

    @Override
    public void apply(int lane, int pos, Grid grid) {
        Cell cell = grid.getCells()[lane][pos];
        if (!cell.isVehicule()) return;

        Vehicle v = cell.getVehicule();
        int length = grid.getLength();
        int speed = v.getSpeed();

        // 1. Radar : Calcul de la distance avec la voiture de devant
        int distanceToAhead = 1;
        while (distanceToAhead <= VITESSE_MAX && !grid.getCells()[lane][(pos + distanceToAhead) % length].isVehicule()) {
            distanceToAhead++;
        }

        // 2. Règle d'accélération
        if (speed < VITESSE_MAX) {
            speed++;
        }

        // 3. Règle de freinage (Distance de sécurité)
        if (speed >= distanceToAhead) {
            speed = distanceToAhead - 1;
        }

        // 4. Règle du facteur humain (Décélération aléatoire)
        if (speed > 0 && Math.random() < PROBA_FREINAGE) {
            speed--;
        }

        // 5. On sauvegarde la nouvelle vitesse dans ta classe Vehicle
        v.setSpeed(speed);
    }
}