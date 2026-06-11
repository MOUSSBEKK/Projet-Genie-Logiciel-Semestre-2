package modele;

import modele.rules.*;
import modele.statistics.SimulationObserver;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe principale gérant la logique et la progression temporelle de la simulation.
 * Regroupe le déroulement de l'algorithme de Nagel-Schreckenberg (ou variante).
 * Elle applique une liste de {@link Rule} à un tableau {@link Grid} représentant l'automate.
 */
public class Simulation {

    private final List<Rule> ruleList = new ArrayList<>();
    private RandomizationRule probaRandomisation = new RandomizationRule();

    /**
     * Instanciation de la simulation et configuration de la pile de règles.
     * Définit l'ordre séquentiel d'application : 
     * d'abord les règles de grille (sorties, entrées), puis les règles de trafic
     * (changements de voies, rabattements, accélération, freinage, randomisation, puis mouvement physique).
     */
    public Simulation(){
        // --- 1. RÈGLES DE GESTION DE GRILLE ---
        ruleList.add(new ExitRule());
        ruleList.add(new EntryRule());
        ruleList.add(new LooperRule());

        // --- 2. RÈGLES DE TRAFIC ---
        ruleList.add(new ChangingLaneRule());
        ruleList.add(new RabattementRule());
        ruleList.add(new AccelerationRule());
        ruleList.add(new DecelerationRule());
        ruleList.add(probaRandomisation);
        ruleList.add(new MovementRule());
    }

    private int currentTick = 0;
    private final List<SimulationObserver> observers = new ArrayList<>();

    /**
     * Ajoute un observateur (patron de conception Observer) qui sera notifié à chaque tick.
     * Utile par ex. pour mettre à jour la vue UI ou calculer les statistiques.
     * @param observer L'observateur à souscrire.
     */
    public void addObserver(SimulationObserver observer) { this.observers.add(observer); }
    
    /**
     * Ajuste la probabilité globale qu'un véhicule freine aléatoirement.
     * @param proba Nombre entre 0.0 et 1.0 (ex: 0.1 pour 10%).
     */
    public void setProbabiliteFreinage(double proba) { this.probaRandomisation.setProbaFreinage(proba); }
    
    /**
     * Récupère le nombre de ticks/tours écoulés depuis le début de la simulation.
     * @return Le numéro du tick actuel.
     */
    public int getCurrentTick() { return this.currentTick; }

    /**
     * Fait avancer la simulation d'un pas de temps.
     * Déroule le pipeline de calcul en 4 phases :
     * 1) Clonage de l'infrastructure de la grille.
     * 2) Itération de chaque règle sur chaque case de la grille.
     * 3) Validation de la nouvelle grille générée.
     * 4) Notification des observateurs.
     *
     * @param grid La grille courante (d'état "t") devant être calculée pour atteindre l'état "t+1".
     */
    public void update(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getCells().length;
        Cell[][] oldCells = grid.getCells();

        // --- 1. nextGrid Creation ---
        Grid nextGrid = new Grid(length, lanes);
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                // On recopie uniquement la géométrie (Murs, Entrées, Sorties)
                // Les cases n'ont PAS de véhicules pour le moment.
                nextGrid.getCells()[l][p].setType(oldCells[l][p].getType());
                nextGrid.getCells()[l][p].setLooper(oldCells[l][p].getLooper());
            }
        }

        // --- 2. Rules application ---
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                for (Rule rule : ruleList) {
                    rule.apply(grid, nextGrid, p, l);
                }
            }
        }

        // --- 3. Updating cells ---
        grid.setCells(nextGrid.getCells());

        // --- 4. Statistics ---
        this.currentTick++;
        for (SimulationObserver observer : observers) {
            observer.onTickCompleted(this.currentTick, grid);
        }
    }
}