package boomerang.model;

/**
 * Green icon whose values are summed (Australia: Collections, Europe: Cuisine,
 * USA: Americana).
 */
public interface ValueSymbol extends Symbol {

    /** The value this icon adds to the sum, e.g. Shells = 3. */
    int value();
}
