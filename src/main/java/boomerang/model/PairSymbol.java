package boomerang.model;

/**
 * Yellow icon scored per matching pair (Australia and USA: Animals,
 * Europe: Transport).
 */
public interface PairSymbol extends Symbol {

    /** Points for each matching pair, e.g. Koalas = 7. */
    int pairValue();
}
