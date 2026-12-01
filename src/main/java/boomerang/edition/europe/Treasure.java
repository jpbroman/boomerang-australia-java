package boomerang.edition.europe;

import boomerang.model.ChoiceSymbol;

/** Europe's blue National Treasures, scored optionally once each per game. */
public enum Treasure implements ChoiceSymbol {
    ART("Art"),
    ARCHITECTURE("Architecture"),
    MUSIC("Music"),
    NATURAL_WONDERS("Natural Wonders");

    private final String displayName;

    Treasure(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String displayName() {
        return displayName;
    }
}
