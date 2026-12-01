package boomerang.scoring;

import boomerang.model.PlayerState;

/**
 * Requirement 10a: the difference between the Throw and Catch card numbers
 * (Australia and Europe; USA would use a different rule class).
 */
public final class ThrowCatchDifferenceRule implements ScoringRule {

    public static final String CATEGORY = "Throw and catch";

    @Override
    public String category() {
        return CATEGORY;
    }

    @Override
    public int score(PlayerState player, RoundContext context) {
        return Math.abs(player.throwCard().number() - player.catchCard().number());
    }
}
