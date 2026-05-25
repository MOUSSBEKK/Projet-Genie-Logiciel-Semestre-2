
public class Road {
    private int length;
    private int laneCount;
    private int maxSpeed;
    private Cell[][] cells;

    public Road(int laneCount, int length, int maxSpeed, double brakeProb){
        this.laneCount = laneCount;
        this.length = length;
        this.maxSpeed = maxSpeed;
        this.cells = new Cell[laneCount][length];

        for (int i = 0; i<laneCount; i++){
            for (int j = 0 ; j<length ; j++){
                cells[i][j] = new Cell(brakeProb);
            }
        }
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(int maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public Cell[][] getCells() {
        return cells;
    }

    public void setCells(Cell[][] cells) {
        this.cells = cells;
    }

    public void placeCar(int lane, int pos, int speed){
        if(cells[lane][pos].isEmpty()){
            cells[lane][pos].setEmpty(false);
            cells[lane][pos].setSpeed(speed);
        }
    }

    public void reset(){
        for (int i = 0; i<laneCount; i++){
            for (int j = 0; j<length; j++){
                cells[i][j].setEmpty(true);
                cells[i][j].setSpeed(0);
            }
        }

    }

    /**
     * fills the road with equally spaced cars
     * @param carCount number of cars to add
     * @param lane lane to fill
     */
    public void fill(int lane, int carCount){
        reset();
        double space = (double) length / carCount;

        for (int i = 0; i < carCount; i++) {
            placeCar(lane,(int) Math.round(i * space) % length, 0);
        }
    }

    /**
     * Method to calculate the distance to the next car for the slowDown() method of cells
     * @param array the array to calculate the distance on
     * @param lane lane of the current car
     * @param pos position of current car
     * @return the distance to the next car, the length of the cells array if there is none
     */
    private int distanceToNextCar(Cell[][] array, int lane, int pos){
        for (int i=1; i<length; i++){
            if(!array[lane][(pos + i) % length].isEmpty()){
                return i;
            }
        }
        return length; // returns length if no other car is found
    }
    private int distanceToNextCar(int lane, int pos){
        return this.distanceToNextCar(cells,lane,pos);
    }

    /**
     * Method to calculate the distance to the prev car
     * @param array the array to calculate the distance on
     * @param lane lane of the current car
     * @param pos position of current car
     * @return the distance to the prev car, the length of the cells array if there is none
     */
    private int distanceToPrevCar(Cell[][] array, int lane, int pos){
        for (int i = 1; i < length; i++){
            if (!array[lane][(pos - i + length) % length].isEmpty()) return i;
        }
        return length;
    }
    private int distanceToPrevCar(int lane, int pos){
        return this.distanceToPrevCar(cells,lane,pos);
    }

    /**
     * A complete step of the sim using the 4 rules
     */
    public void step(){
        Cell[][] afterOvertake = new Cell[laneCount][length];
        for (int i = 0; i < laneCount; i++)
            for (int j = 0; j < length; j++){
                Cell c = cells[i][j];
                afterOvertake[i][j] = new Cell(c.isEmpty(), c.getSpeed(), c.getBrakeProb());
                afterOvertake[i][j].setVehicle(c.getVehicle());
            }

        // Overtaking phase
        for (int i = 0; i < laneCount; i++) {
            for (int j = 0; j < length; j++) {

                if (!cells[i][j].isEmpty()) {
                    // On récupère le véhicule contenu dans la cellule
                    Vehicle vehicle = cells[i][j].getVehicle();

                    if (vehicle != null) {
                        int distanceToAhead = distanceToNextCar(i, j);

                        // Le véhicule vérifie s'il est bloqué et souhaite changer de file
                        if (vehicle.wantsToChangeLane(distanceToAhead)) {
                            boolean hasChangedLane = false;

                            // Vérification du comportement pour autoriser le dépassement brusque
                            boolean isAggressiveOrCrazy = (vehicle.getBehavior() == Behavior.AGGRESSIVE ||
                                    vehicle.getBehavior() == Behavior.CRAZY);

                            // 1. Tenter de dépasser par la GAUCHE (voie i - 1)
                            if (i > 0 && afterOvertake[i - 1][j].isEmpty()) {
                                int spaceAheadLeft = distanceToNextCar(afterOvertake, i - 1, j);
                                int spaceBehindLeft = distanceToPrevCar(afterOvertake, i - 1, j);

                                // Changement rationnel, OU forcé (seulement si le comportement le permet)
                                boolean rationalChangeLeft = vehicle.rationalLaneChanging(spaceAheadLeft, spaceBehindLeft);
                                boolean forcedChangeLeft = isAggressiveOrCrazy && vehicle.forceLaneChanging(spaceAheadLeft, spaceBehindLeft);

                                if (rationalChangeLeft || forcedChangeLeft) {

                                    // Déplacement du véhicule vers la gauche
                                    afterOvertake[i - 1][j].setEmpty(false);
                                    afterOvertake[i - 1][j].setVehicle(vehicle);

                                    // On libère la cellule d'origine
                                    afterOvertake[i][j].setEmpty(true);
                                    afterOvertake[i][j].setVehicle(null);

                                    hasChangedLane = true;
                                }
                            }

                            // 2. Tenter d'esquiver/dépasser par la DROITE (voie i + 1) si échec à gauche
                            if (!hasChangedLane && i < laneCount - 1 && afterOvertake[i + 1][j].isEmpty()) {
                                int spaceAheadRight = distanceToNextCar(afterOvertake, i + 1, j);
                                int spaceBehindRight = distanceToPrevCar(afterOvertake, i + 1, j);

                                // Changement rationnel, OU forcé (seulement si le comportement le permet)
                                boolean rationalChangeRight = vehicle.rationalLaneChanging(spaceAheadRight, spaceBehindRight);
                                boolean forcedChangeRight = isAggressiveOrCrazy && vehicle.forceLaneChanging(spaceAheadRight, spaceBehindRight);

                                if (rationalChangeRight || forcedChangeRight) {

                                    // Déplacement du véhicule vers la droite
                                    afterOvertake[i + 1][j].setEmpty(false);
                                    afterOvertake[i + 1][j].setVehicle(vehicle);

                                    // On libère la cellule d'origine
                                    afterOvertake[i][j].setEmpty(true);
                                    afterOvertake[i][j].setVehicle(null);
                                }
                            }
                        }
                    }
                }
            }
        }

        // Classic NS phase
        Cell[][] next = new Cell[laneCount][length];
        for (int i = 0; i < laneCount; i++)
            for (int j = 0; j < length; j++)
                next[i][j] = new Cell(afterOvertake[i][j].getBrakeProb());

        for (int i = 0; i < laneCount; i++){
            for (int j = 0; j < length; j++){
                if (!afterOvertake[i][j].isEmpty()){
                    afterOvertake[i][j].accelerate(maxSpeed);
                    afterOvertake[i][j].slowDown(distanceToNextCar(afterOvertake, i, j));
                    afterOvertake[i][j].randomize();

                    int newPos = (j + afterOvertake[i][j].getSpeed()) % length;
                    next[i][newPos].setEmpty(false);
                    next[i][newPos].setSpeed(afterOvertake[i][j].getSpeed());
                    next[i][newPos].setVehicle(afterOvertake[i][j].getVehicle());
                }
            }
        }
        this.cells = next;
    }

    /**
     * toString method for roads
     * Empty cells are represented as '.', and cars are represented by their speed digit
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < laneCount; i++) {
            sb.append("Voie ").append(i).append(" |");

            for (int j = 0; j < length; j++) {
                if (cells[i][j].isEmpty()) {
                    sb.append(" . ");
                } else {
                    Vehicle v = cells[i][j].getVehicle();

                    // SÉCURITÉ : On vérifie que le véhicule n'est pas null
                    if (v != null) {
                        Behavior behavior = v.getBehavior();

                        if (behavior == Behavior.AGGRESSIVE) {
                            sb.append(" A ");
                        } else if (behavior == Behavior.CALM) {
                            sb.append(" C ");
                        } else if (behavior == Behavior.CRAZY) {
                            sb.append(" Z ");
                        } else {
                            sb.append(" V ");
                        }
                    } else {
                        // Si c'est une vieille voiture générée par placeCar() (sans objet)
                        sb.append(" X ");
                    }
                }
            }
            sb.append("|\n");
        }
        return sb.toString();
    }
}