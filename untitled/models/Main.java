public class Main {
    public static void main(String[] args) {
        // Initialisation de la route (2 voies, 50 cases, vitesse max 9, proba de freinage 0.1)
        Road road = new Road(2, 50, 9, 0.1);

        int carCount = 20;
        int length = road.getLength();
        double space = (double) length / carCount;

        // On remplace road.fill() par notre propre boucle pour insérer de VRAIS objets Car
        for (int i = 0; i < carCount; i++) {
            int pos = (int) Math.round(i * space) % length;

            // On alterne les comportements pour voir les différentes lettres dans la console
            Behavior behavior;
            if (i % 3 == 0) {
                behavior = Behavior.AGGRESSIVE;
            } else if (i % 3 == 1) {
                behavior = Behavior.CALM;
            } else {
                behavior = Behavior.CRAZY;
            }

            // Création de la voiture avec une vitesse initiale de 0
            Car car = new Car(behavior, 0);

            // Placement manuel de la voiture dans la voie de droite (voie 1)
            road.getCells()[1][pos].setEmpty(false);
            road.getCells()[1][pos].setSpeed(0);
            road.getCells()[1][pos].setVehicle(car); // L'étape clé pour que le toString() fonctionne !
        }

        int steps = 100;
        System.out.println("État initial :");
        System.out.println(road);

        for (int i = 0; i < steps; i++) {
            road.step();
            System.out.println(road);

            // Ajout d'une petite pause (200ms) pour voir la simulation s'animer dans la console
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}