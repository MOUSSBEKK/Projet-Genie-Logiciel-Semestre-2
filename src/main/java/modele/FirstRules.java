package modele;

public class FirstRules implements Rules {

    private double probaFreinage = 0.2; // Correspond au 'R' dans tes formules

    public void setProbaFreinage(double proba) {
        this.probaFreinage = proba;
    }

    @Override
    public void apply(int lane, int pos, Grid grid) {
        Cell cell = grid.getCells()[lane][pos];
        if (!cell.isVehicule()) return;

        Vehicle v = cell.getVehicule();

        int currentSpeed = v.getSpeed();
        int acceleration = v.getAcceleration();
        int maxSpeed = v.getMaxSpeed();

        // --- CALCUL DES DISTANCES DE SÉCURITÉ ---
        // Lsa: Critical safe distance for acceleration
        int L_sa = currentSpeed + acceleration + 1;
        // Lsk: Critical safe distance for maintaining speed
        int L_sk = currentSpeed + 1;
        // Lsd: Critical safe distance for decelerating
        int L_sd = currentSpeed;

        // --- RADAR (Calcul de Ln) ---
        // On regarde devant jusqu'à la distance maximale dont on a besoin (L_sa)
        int length = grid.getLength();
        int distanceToAhead = 1;
        while (distanceToAhead <= L_sa && !grid.getCells()[lane][(pos + distanceToAhead) % length].isVehicule()) {
            distanceToAhead++;
        }
        // Si la voie est complètement libre au-delà de L_sa, on cap la distance pour simplifier
        if (distanceToAhead > L_sa) {
            distanceToAhead = L_sa;
        }

        int nextSpeed = currentSpeed;
        boolean itBrakes = false;

        // --- 1. ACCÉLÉRATION & 2. DÉCÉLÉRATION (Règles combinées selon la distance) ---
        if (distanceToAhead >= L_sa) {
            // Accélération (Distance >= Lsa)
            nextSpeed = Math.min(currentSpeed + acceleration, maxSpeed);
        }
        else if (distanceToAhead >= L_sk && distanceToAhead < L_sa) {
            // Maintien de la vitesse (Lsk <= distance < Lsa)
            nextSpeed = currentSpeed;
        }
        else if (distanceToAhead >= L_sd && distanceToAhead < L_sk) {
            // Décélération standard (Lsd <= distance < Lsk)
            nextSpeed = Math.max(currentSpeed - acceleration, 0);
            itBrakes = true;
        }
        else if (distanceToAhead < L_sd) {
            // Freinage d'urgence (distance < Lsd)
            // L'équation demande max(vn - anm, 0) avec anm = décélération max.
            // Pour l'urgence, on force l'arrêt ou une chute drastique.
            nextSpeed = 0;
            itBrakes = true;
        }

        // --- 3. RALENTISSEMENT ALÉATOIRE (Random Slowdown) ---
        // S'applique UNIQUEMENT si le véhicule n'a pas freiné à l'étape précédente (!itBrakes)
        // Et selon ta formule, uniquement si Ln(t) >= Lsa(t)
        if (!itBrakes && distanceToAhead >= L_sa) {
            if (Math.random() < probaFreinage) {
                nextSpeed = Math.max(nextSpeed - acceleration, 0);
            }
        }

        // --- 5. SAUVEGARDE ---
        v.setSpeed(nextSpeed);
    }
}