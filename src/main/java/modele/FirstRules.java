package modele;

public class FirstRules implements Rules {

    private double probaFreinage = 0.2;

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

        int L_sa = currentSpeed + acceleration + 1;
        int L_sk = currentSpeed + 1;
        int L_sd = currentSpeed;

        int length = grid.getLength();
        int distanceToAhead = 1;
        while (distanceToAhead <= L_sa && !grid.getCells()[lane][(pos + distanceToAhead) % length].isVehicule()) {
            distanceToAhead++;
        }
        if (distanceToAhead > L_sa) {
            distanceToAhead = L_sa;
        }

        int nextSpeed = currentSpeed;
        boolean itBrakes = false;

        // --- 1. ACCÉLÉRATION & 2. DÉCÉLÉRATION ---
        if (distanceToAhead >= L_sa) {
            // Voie libre : on accélère
            nextSpeed = Math.min(currentSpeed + acceleration, maxSpeed);
        }
        else if (distanceToAhead >= L_sk && distanceToAhead < L_sa) {
            // Vitesse de croisière maintenue
            nextSpeed = currentSpeed;
        }
        else if (distanceToAhead >= L_sd && distanceToAhead < L_sk) {
            // Décélération standard (on lâche l'accélérateur / freinage doux)
            nextSpeed = Math.max(currentSpeed - acceleration, 0);
            itBrakes = true;
        }
        else if (distanceToAhead < L_sd) {
            // Au lieu de tomber à 0, on adapte la vitesse à la distance disponible.
            // Si la distance est de 3, on roule à 2. Si elle est de 1 (pare-chocs contre pare-chocs), on tombe à 0.
            nextSpeed = Math.max(distanceToAhead - 1, 0);
            itBrakes = true;
        }

        // TESSTSTSTSTSTSTSTT
        
        // --- 3. RALENTISSEMENT ALÉATOIRE (C'est ici qu'on gère les fous) ---
        double probaActuelle = probaFreinage;

        // Si le conducteur a le comportement CRAZY, il a un taux de freinage énorme
        // (ex: 50%) qui remplace le taux global, même si ce dernier est à 0.
        if (v.getBehavior() == Vehicle.Behavior.CRAZY) {
            probaActuelle = 0.50;
        }

        if (!itBrakes && distanceToAhead >= L_sa) {
            if (Math.random() < probaActuelle) {
                // Le fou freine parfois beaucoup plus fort qu'une simple décélération !
                nextSpeed = Math.max(nextSpeed - acceleration, 0);
            }
        }

        // --- 5. SAUVEGARDE ---
        v.setSpeed(nextSpeed);
    }
}