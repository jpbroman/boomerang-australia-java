package boomerang.player;

/** Why a player is asked to choose a card. */
public enum ChoicePurpose {
    /** The first, hidden card of the round (requirement 5). */
    THROW,
    /** A card drafted from a passed hand (requirement 7). */
    DRAFT
}
