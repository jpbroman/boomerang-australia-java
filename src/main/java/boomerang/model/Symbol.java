package boomerang.model;

/**
 * A symbol (icon) printed on a card. Every edition uses the same three roles,
 * see {@link ValueSymbol}, {@link PairSymbol} and {@link ChoiceSymbol}; each edition
 * provides its own enums that implement them.
 */
public interface Symbol {

    /** Human-readable name, e.g. "Wildflowers". */
    String displayName();
}
