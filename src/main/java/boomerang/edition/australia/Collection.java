package boomerang.edition.australia;

import boomerang.model.ValueSymbol;

/** Boomerang Australia's green icons and their values (requirement 10c). */
public enum Collection implements ValueSymbol {
    LEAVES("Leaves", 1),
    WILDFLOWERS("Wildflowers", 2),
    SHELLS("Shells", 3),
    SOUVENIRS("Souvenirs", 5);

    private final String displayName;
    private final int value;

    Collection(String displayName, int value) {
        this.displayName = displayName;
        this.value = value;
    }

    @Override
    public String displayName() {
        return displayName;
    }

    @Override
    public int value() {
        return value;
    }
}
