package boomerang.edition.australia;

import boomerang.model.ChoiceSymbol;

/** Boomerang Australia's blue icons, scored optionally (requirement 10e). */
public enum Activity implements ChoiceSymbol {
    INDIGENOUS_CULTURE("Indigenous Culture"),
    BUSHWALKING("Bushwalking"),
    SWIMMING("Swimming"),
    SIGHTSEEING("Sightseeing");

    private final String displayName;

    Activity(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String displayName() {
        return displayName;
    }
}
