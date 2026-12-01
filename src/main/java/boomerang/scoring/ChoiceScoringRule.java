package boomerang.scoring;

import boomerang.model.PlayerState;
import java.util.List;

/**
 * An optional scoring category where the player chooses what to score
 * (Australia: Activities). The rule only lists the options; the game asks the
 * player through a PlayerController, so the rule contains no I/O.
 */
public interface ChoiceScoringRule {

    /**
     * The category name used on the score sheet.
     *
     * @return e.g. "Activities"
     */
    String category();

    /**
     * The options this player may choose from this round.
     *
     * @param player  the player to score
     * @param context the round being scored
     * @return the options; empty if there are none
     */
    List<ScoreOption> options(PlayerState player, RoundContext context);
}
