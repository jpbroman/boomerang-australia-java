package boomerang.scoring;

import boomerang.model.PlayerState;

/**
 * Europe's Cuisine rule: scores the green-icon sum normally up to 7; above 7 it
 * scores half the sum, rounded up (11 becomes 6, 16 becomes 8).
 */
public final class HalveAboveSevenRule extends ValueSumRule {

    public static final String CATEGORY = "Cuisine";

    public HalveAboveSevenRule() {
        super(CATEGORY);
    }

    @Override
    protected int transform(int sum, PlayerState player, RoundContext context) {
        return sum <= 7 ? sum : (sum + 1) / 2;
    }
}
