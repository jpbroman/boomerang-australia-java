package boomerang.scoring;

import boomerang.model.PlayerState;
import java.util.List;
import java.util.Map;

/**
 * A game-wide "first to ..." bonus that must look at all players at once, so that
 * players reaching it in the same round can share it (Strategy pattern).
 */
public interface BonusRule {

    /**
     * The category name used on the score sheet.
     *
     * @return e.g. "Region bonus"
     */
    String category();

    /**
     * Decides this round's bonus points. Must be called while the players' drafts
     * for the round are still in place (before visited sites are recorded).
     *
     * @param players every player in the game
     * @param tracker remembers which bonuses are already claimed
     * @return points per player who earned a bonus this round; players without a bonus are absent
     */
    Map<PlayerState, Integer> award(List<PlayerState> players, BonusTracker tracker);
}
