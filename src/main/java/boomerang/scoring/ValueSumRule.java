package boomerang.scoring;

import boomerang.model.Card;
import boomerang.model.PlayerState;
import boomerang.model.ValueSymbol;
import java.util.Objects;

/**
 * Sums the values of the green icons in the draft and lets each edition decide how
 * the sum is turned into points (Template Method: {@link #score} is the fixed
 * algorithm, {@link #transform} is the step that varies).
 */
public abstract class ValueSumRule implements ScoringRule {

    private final String category;

    protected ValueSumRule(String category) {
        this.category = Objects.requireNonNull(category, "category");
    }

    @Override
    public final String category() {
        return category;
    }

    @Override
    public final int score(PlayerState player, RoundContext context) {
        int sum = 0;
        for (Card card : player.draft()) {
            sum += card.optionalValueSymbol().map(ValueSymbol::value).orElse(0);
        }
        return transform(sum, player, context);
    }

    /**
     * Turns the summed value into points. The player and context are available for
     * rules that depend on history, e.g. USA's Americana compares with the last round.
     */
    protected abstract int transform(int sum, PlayerState player, RoundContext context);
}
