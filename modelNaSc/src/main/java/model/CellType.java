package model;

public enum CellType {
    EMPTY,
    FILLED_WITH_CAR,
    HIGHWAY_ENTRANCE,
    HIGHWAY_EXIT,
    TOLL_BOOTH,
    OBSTACLE,
    WORK_ZONE;

    @Override
    public String toString() {
        return this == TOLL_BOOTH ? "Péage" : name();
    }

    public String getDescription() {
        return toString();
    }
}
