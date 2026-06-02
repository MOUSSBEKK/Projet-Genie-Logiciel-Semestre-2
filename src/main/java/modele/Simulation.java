package modele;

public class Simulation {
    private Rules rule; // La règle actuelle appliquée au trafic [cite: 9]

    // Constructeur par défaut
    public Simulation() {
        // Par défaut, on crée une règle basique (anonyme) pour éviter les erreurs de compilation
        // Plus tard, tu remplaceras ça par new FirstRules() etc.
        this.rule = new Rules() {
            @Override
            public void apply(Cell caseCell) {
                // Logique temporaire : si une voiture roule, elle accélère doucement (max 5)
                if (caseCell.isVehicule() && caseCell.getMaxSpeed() < 5) {
                    caseCell.setMaxSpeed(caseCell.getMaxSpeed() + 1);
                }
            }
        };
    }

    // Constructeur avec injection de règle
    public Simulation(Rules rule) {
        this.rule = rule;
    }

    public void setRule(Rules rule) {
        this.rule = rule;
    }

    // --- Méthode du diagramme ---

    public void update(Grid last) {
        if (this.rule == null) return;

        Cell[][] cells = last.getCells();

        // On parcourt chaque voie et chaque position
        for (int lane = 0; lane < cells.length; lane++) {
            for (int pos = 0; pos < cells[lane].length; pos++) {
                // On applique la règle à la cellule
                rule.apply(cells[lane][pos]);
            }
        }

        // Note pour plus tard (Nagel-Schreckenberg) :
        // L'idéal sera d'appliquer les règles sur une copie de la grille (buffer)
        // puis de remplacer l'ancienne, pour éviter que les voitures n'avancent
        // toutes en même temps dans la même boucle !
    }
}