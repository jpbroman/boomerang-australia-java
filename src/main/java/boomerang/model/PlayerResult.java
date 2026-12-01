package boomerang.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A player's final result (requirement 12).
 *
 * @param playerId       the player
 * @param rank           1 for the winner; tied players share a rank (requirement 12a)
 * @param total          the grand total over all categories and rounds
 * @param categoryTotals the total per category, in score sheet order
 */
public record PlayerResult(int playerId, int rank, int total, Map<String, Integer> categoryTotals)
        implements Serializable {

    public PlayerResult {
        categoryTotals = Collections.unmodifiableMap(new LinkedHashMap<>(categoryTotals)); // keeps the order
    }
}
