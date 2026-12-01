package boomerang.edition.europe;

import boomerang.model.ValueSymbol;

/** Europe's green Cuisine icons and their values (rulebook step 4). */
public enum Cuisine implements ValueSymbol {
    BEER("Beer", 1),
    CHEESE("Cheese", 2),
    WINE("Wine", 3),
    SPIRITS("Spirits", 5);

    private final String displayName;
    private final int value;

    Cuisine(String displayName, int value) {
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
