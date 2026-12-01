package boomerang.game;

import static org.junit.Assert.assertEquals;

import boomerang.model.PlayerResult;
import boomerang.model.PlayerState;
import boomerang.scoring.ThrowCatchDifferenceRule;
import java.util.List;
import org.junit.Test;

/** Requirements 12 and 12a: the highest total wins; a tie is won on Throw and catch. */
public class WinnerDeciderTest {

    private final WinnerDecider decider = new WinnerDecider(List.of(ThrowCatchDifferenceRule.CATEGORY));

    private static PlayerState player(int id, int throwCatch, int other) {
        PlayerState player = new PlayerState(id, 4);
        player.scoreSheet().record(0, ThrowCatchDifferenceRule.CATEGORY, throwCatch);
        player.scoreSheet().record(0, "Tourist sites", other);
        return player;
    }

    @Test
    public void theHighestTotalWins() {
        List<PlayerResult> ranking = decider.rank(List.of(player(0, 1, 10), player(1, 2, 20), player(2, 0, 5)));
        assertEquals(List.of(1, 0, 2), ranking.stream().map(PlayerResult::playerId).toList());
        assertEquals(List.of(1, 2, 3), ranking.stream().map(PlayerResult::rank).toList());
        assertEquals(22, ranking.get(0).total());
    }

    @Test
    public void requirement12a_aTieIsWonByTheMostThrowAndCatchPoints() {
        // Both have 20 points; player 0 has more Throw and catch points. The original
        // simply picked the first player with the highest total.
        List<PlayerResult> ranking = decider.rank(List.of(player(1, 2, 18), player(0, 5, 15)));
        assertEquals(0, ranking.get(0).playerId());
        assertEquals(1, ranking.get(0).rank());
        assertEquals(2, ranking.get(1).rank());
    }

    @Test
    public void playersEqualOnEverythingShareTheRank() {
        List<PlayerResult> ranking = decider.rank(List.of(player(0, 5, 15), player(1, 5, 15), player(2, 0, 1)));
        assertEquals(List.of(1, 1, 3), ranking.stream().map(PlayerResult::rank).toList());
    }

    @Test
    public void theResultIncludesTheTotalOfEachCategory() {
        PlayerResult result = decider.rank(List.of(player(0, 3, 7), player(1, 0, 0))).get(0);
        assertEquals(Integer.valueOf(3), result.categoryTotals().get(ThrowCatchDifferenceRule.CATEGORY));
        assertEquals(Integer.valueOf(7), result.categoryTotals().get("Tourist sites"));
    }
}
