package boomerang.game;

import boomerang.model.PlayerResult;
import boomerang.model.PlayerState;
import boomerang.model.ScoreSheet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ranks the players by grand total (requirement 12). A tie is broken by the
 * edition's tie-break categories in order (requirement 12a); players that are
 * still equal share the same rank.
 */
public final class WinnerDecider {

    private final List<String> tieBreakCategories;

    public WinnerDecider(List<String> tieBreakCategories) {
        this.tieBreakCategories = List.copyOf(tieBreakCategories);
    }

    public List<PlayerResult> rank(List<PlayerState> players) {
        Comparator<PlayerState> best = Comparator.comparingInt((PlayerState p) -> p.scoreSheet().total());
        for (String category : tieBreakCategories) {
            best = best.thenComparingInt(p -> p.scoreSheet().total(category));
        }
        best = best.reversed();

        List<PlayerState> sorted = new ArrayList<>(players);
        sorted.sort(best);

        List<PlayerResult> results = new ArrayList<>();
        int rank = 0;
        for (int i = 0; i < sorted.size(); i++) {
            if (i == 0 || best.compare(sorted.get(i - 1), sorted.get(i)) != 0) {
                rank = i + 1;
            }
            PlayerState player = sorted.get(i);
            results.add(new PlayerResult(player.id(), rank, player.scoreSheet().total(), categoryTotals(player)));
        }
        return results;
    }

    private static Map<String, Integer> categoryTotals(PlayerState player) {
        ScoreSheet sheet = player.scoreSheet();
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (String category : sheet.categories()) {
            totals.put(category, sheet.total(category));
        }
        return totals;
    }
}
