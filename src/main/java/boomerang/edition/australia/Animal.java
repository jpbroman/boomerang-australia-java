package boomerang.edition.australia;

import boomerang.model.PairSymbol;

/** Boomerang Australia's yellow icons and the points per pair (requirement 10d). */
public enum Animal implements PairSymbol {
    KANGAROOS("Kangaroos", 3),
    EMUS("Emus", 4),
    WOMBATS("Wombats", 5),
    KOALAS("Koalas", 7),
    PLATYPUSES("Platypuses", 9);

    private final String displayName;
    private final int pairValue;

    Animal(String displayName, int pairValue) {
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
