package boomerang.scoring;

import boomerang.model.Card;
import boomerang.model.ChoiceSymbol;
import boomerang.model.PlayerState;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Requirement 10e (Australia's Activities): the player may score one activity per
 * round, each activity at most once per game. The points depend on how many cards
 * with that activity the player has, according to a table.
 */
public final class ActivityTableRule implements ChoiceScoringRule {

    /** Points for 1, 2, 3, 4, 5 and 6 cards with the same activity (requirement 10e). */
    public static final int[] AUSTRALIA_TABLE = {0, 2, 4, 7, 10, 15};

    private final String category;
    private final int[] pointsByCount;

    /**
     * @param category      the score sheet category
     * @param pointsByCount points for 1, 2, ... matching cards; counts beyond the
     *                      table score the table's last value
     */
    public ActivityTableRule(String category, int[] pointsByCount) {
        this.category = Objects.requireNonNull(category, "category");
        if (pointsByCount.length == 0) {
            throw new IllegalArgumentException("The points table must not be empty.");
        }
        this.pointsByCount = pointsByCount.clone();
    }

    @Override
    public String category() {
        return category;
    }

    @Override
    public List<ScoreOption> options(PlayerState player, RoundContext context) {
        Map<ChoiceSymbol, Integer> counts = new LinkedHashMap<>();
        for (Card card : player.draft()) {
            card.optionalChoiceSymbol().ifPresent(symbol -> counts.merge(symbol, 1, Integer::sum));
        }
        List<ScoreOption> options = new ArrayList<>();
        for (Map.Entry<ChoiceSymbol, Integer> entry : counts.entrySet()) {
            // Requirement 10e(ii): each activity may only be scored once per game.
            if (!player.usedChoices().contains(entry.getKey())) {
                options.add(new ScoreOption(entry.getKey(), pointsFor(entry.getValue())));
            }
        }
        return options;
    }

    /** Points for having {@code count} cards with the same activity. */
    public int pointsFor(int count) {
        if (count <= 0) {
            return 0;
        }
        return pointsByCount[Math.min(count, pointsByCount.length) - 1];
    }
}
