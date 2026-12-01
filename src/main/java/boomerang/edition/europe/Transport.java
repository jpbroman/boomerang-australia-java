package boomerang.edition.europe;

import boomerang.model.PairSymbol;

/** Europe's yellow Transport icons and the points for one matching pair. */
public enum Transport implements PairSymbol {
    CAR("Car", 3),
    TRAIN("Train", 4),
    BICYCLE("Bicycle", 5),
    BOAT("Boat", 7),
    PLANE("Plane", 9);

    private final String displayName;
    private final int pairValue;

    Transport(String displayName, int pairValue) {
        this.displayName = displayName;
        this.pairValue = pairValue;
    }

    @Override
    public String displayName() {
        return displayName;
    }

    @Override
    public int pairValue() {
        return pairValue;
    }
}
