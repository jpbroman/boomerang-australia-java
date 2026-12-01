package boomerang.game;

/**
 * Optional rule (requirement 13): alternate the passing direction each round, so
 * every second round hands go to the previous player and the final card to the
 * next player. Not used by default; it shows that a new passing rule is a new
 * class only.
 */
public final class AlternatingPassing implements PassingStrategy {

    private final PassingStrategy standard = new NextPlayerPassing();

    @Override
    public int receiver(int from, int playerCount, int round, boolean finalPass) {
        boolean reversed = round % 2 == 1;
        return standard.receiver(from, playerCount, round, finalPass != reversed);
    }
}
