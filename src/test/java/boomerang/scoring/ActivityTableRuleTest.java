package boomerang.scoring;

import static boomerang.testutil.TestCards.playerWithDraft;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.Activity;
import boomerang.model.PlayerState;
import java.util.List;
import org.junit.Test;

/** Requirement 10e: optional activity scoring. */
public class ActivityTableRuleTest {

    private final ActivityTableRule rule = new ActivityTableRule("Activities", ActivityTableRule.AUSTRALIA_TABLE);
    private static final RoundContext ROUND_1 = new RoundContext(0, List.of());

    @Test
    public void thePointsFollowTheTable() {
        assertEquals(List.of(0, 2, 4, 7, 10, 15),
                List.of(rule.pointsFor(1), rule.pointsFor(2), rule.pointsFor(3),
                        rule.pointsFor(4), rule.pointsFor(5), rule.pointsFor(6)));
    }

    @Test
    public void onlyActivitiesOnTheCardsAreOffered() {
        // Bushwalking on D, K, M; Swimming on H; C and G have no activity.
        PlayerState player = playerWithDraft("D", "K", "M", "H", "C", "G", "X");
        List<ScoreOption> options = rule.options(player, ROUND_1);
        assertEquals(List.of(new ScoreOption(Activity.BUSHWALKING, 4), new ScoreOption(Activity.SWIMMING, 0)), options);
    }

    @Test
    public void anActivityScoredInAnEarlierRoundIsNotOfferedAgain() {
        PlayerState player = playerWithDraft("D", "K", "M", "H", "C", "G", "X");
        player.markChoiceUsed(Activity.BUSHWALKING);
        assertEquals(List.of(new ScoreOption(Activity.SWIMMING, 0)), rule.options(player, ROUND_1));
    }

    @Test
    public void noActivitiesGivesNoOptions() {
        // C, G, X and Y are the only cards without an activity.
        PlayerState player = new PlayerState(0, 4);
        assertTrue(rule.options(player, ROUND_1).isEmpty());
    }
}
