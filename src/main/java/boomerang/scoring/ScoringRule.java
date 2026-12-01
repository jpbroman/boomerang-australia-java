package boomerang.scoring;

import boomerang.model.PlayerState;

/**
 * A scoring category computed for one player at a time (Strategy pattern).
 * Implementations must not change the player's state; they only compute points.
 */
public interface ScoringRule {

    /**
     * The category name used on the score sheet.
     *
     * @return e.g. "Animals"
     */
    String category();

    /**
     * Points for this player's draft in the current round.
     *
     * @param player  the player to score
     * @param context the round being scored
     * @return the points, never negative
     */
    int score(PlayerState player, RoundContext context);
}
