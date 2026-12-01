package boomerang.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * A player's score sheet: points per scoring category and round. Categories are
 * added as they are first recorded, so a new edition's categories need no change
 * here. Totals always include every recorded category (requirement 12).
 */
public final class ScoreSheet {

    private final int rounds;
    private final Map<String, int[]> pointsByCategory = new LinkedHashMap<>();

    public ScoreSheet(int rounds) {
        if (rounds < 1) {
            throw new IllegalArgumentException("A game needs at least one round, but was " + rounds);
        }
        this.rounds = rounds;
    }

    /**
     * Records the points for a category in a round (0-based), replacing any earlier value.
     */
    public void record(int round, String category, int points) {
        checkRound(round);
        Objects.requireNonNull(category, "category");
        pointsByCategory.computeIfAbsent(category, c -> new int[rounds])[round] = points;
    }

    /** Points for a category in a round, or 0 if nothing was recorded. */
    public int get(int round, String category) {
        checkRound(round);
        int[] points = pointsByCategory.get(category);
        return points == null ? 0 : points[round];
    }

    /** Sum of a category over all rounds. */
    public int total(String category) {
        int[] points = pointsByCategory.get(category);
        if (points == null) {
            return 0;
        }
        int sum = 0;
        for (int p : points) {
            sum += p;
        }
        return sum;
    }

    /** Sum of one round over all categories. */
    public int roundTotal(int round) {
        checkRound(round);
        int sum = 0;
        for (int[] points : pointsByCategory.values()) {
            sum += points[round];
        }
        return sum;
    }

    /** Grand total over all categories and rounds. */
    public int total() {
        int sum = 0;
        for (String category : pointsByCategory.keySet()) {
            sum += total(category);
        }
        return sum;
    }

    /** The recorded categories, in the order they were first recorded. */
    public Set<String> categories() {
        return Collections.unmodifiableSet(pointsByCategory.keySet());
    }

    public int rounds() {
        return rounds;
    }

    private void checkRound(int round) {
        if (round < 0 || round >= rounds) {
            throw new IllegalArgumentException("Round must be 0-" + (rounds - 1) + ", but was " + round);
        }
    }
}
