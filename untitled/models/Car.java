public class Car extends Vehicle {


    public Car(Behavior behavior, int currentSpeed) {
        // On appelle le "gros" constructeur de Vehicle avec des valeurs par défaut logiques
        super(
                currentSpeed,                  // Vitesse actuelle (choisie pour le test)
                9,                             // Vitesse max (la même que ta Road)
                1.0f,                          // Temps de réaction par défaut
                1.0f,                          // Taux d'obéissance par défaut
                behavior,                      // Le comportement (ce qu'on veut tester !)
                null,                          // VehicleType (remplace null par VehicleType.CAR si tu as l'enum)
                VehicleState.GOOD_CONDITION,   // État de base
                0,                             // x (sera géré par la grille de toute façon)
                0,                             // y (pareil)
                2,                             // Accélération par défaut
                2                              // Décélération par défaut
        );
    }

    // On implémente la méthode abstraite de ta classe Vehicle
    @Override
    public int getLengthInCells() {
        return 1; // Une voiture standard prend 1 seule case
    }
}