package boomerang.scoring;

import boomerang.model.Card;
import boomerang.model.PairSymbol;
import boomerang.model.PlayerState;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Requirement 10d: each matching pair of yellow icons scores the icon's pair value.
 * Three of a kind is one pair, four of a kind is two pairs. The same rule is used
 * by Australia (Animals), Europe (Transport) and USA (Animals).
 */
public final class PairRule implements ScoringRule {

    private final String category;

    public PairRule(String category) {
        this.category = Objects.requireNonNull(category, "category");
    }

    @Override
    public String category() {
        return category;
    }

    @Override
    public int score(PlayerState player, RoundContext context) {
        Map<PairSymbol, Integer> counts = new LinkedHashMap<>();
        for (Card card : player.draft()) {
            card.optionalPairSymbol().ifPresent(symbol -> counts.merge(symbol, 1, Integer::sum));
        }
        int points = 0;
        for (Map.Entry<PairSymbol, Integer> entry : counts.entrySet()) {
            int pairs = entry.getValue() / 2;
            points += pairs * entry.getKey().pairValue();
        }
        return points;
    }
}
