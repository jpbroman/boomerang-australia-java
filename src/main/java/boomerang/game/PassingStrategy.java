package boomerang.game;

/**
 * Decides which player receives a passed hand (Strategy pattern). Lets the optional
 * rule of alternating directions (requirement 13) be added without changing Round.
 */
public interface PassingStrategy {

    /**
     * Decides who receives the hand passed by one player.
     *
     * @param from        the seat index of the player passing the hand
     * @param playerCount number of players
     * @param round       the current round, 0-based
     * @param finalPass   true when passing the last card, which becomes the Catch card
     * @return the seat index of the player who receives the hand
     */
    int receiver(int from, int playerCount, int round, boolean finalPass);
}
