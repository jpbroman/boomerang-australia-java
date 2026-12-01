package boomerang.game;

/**
 * The standard rules: hands are passed to the next player (requirement 6) and the
 * final card is passed to the previous player (requirement 9). The last player
 * passes to the first and vice versa.
 */
public final class NextPlayerPassing implements PassingStrategy {

    @Override
    public int receiver(int from, int playerCount, int round, boolean finalPass) {
        int step = finalPass ? -1 : 1;
        return Math.floorMod(from + step, playerCount);
    }
}
