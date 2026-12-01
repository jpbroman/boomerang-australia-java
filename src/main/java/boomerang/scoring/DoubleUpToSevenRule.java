package boomerang.scoring;

import boomerang.model.PlayerState;

/**
 * Requirement 10c (Australia's Collections): a total of 1-7 is doubled, a total
 * above 7 scores as it is.
 */
public final class DoubleUpToSevenRule extends ValueSumRule {

    static final int DOUBLING_LIMIT = 7;

    public DoubleUpToSevenRule(String category) {
        super(category);
    }

    @Override
    protected int transform(int sum, PlayerState player, RoundContext context) {
        return sum <= DOUBLING_LIMIT ? sum * 2 : sum;
    }
}
