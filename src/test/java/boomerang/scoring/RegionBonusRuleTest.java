package boomerang.scoring;

import static boomerang.testutil.TestCards.card;
import static boomerang.testutil.TestCards.cards;
import static boomerang.testutil.TestCards.playerWithDraft;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.AustraliaEdition;
import boomerang.model.PlayerState;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Requirement 10b(i-ii): region bonus. Both region bugs from question 1 were not
 * testable in the original; here they are ordinary unit tests.
 */
public class RegionBonusRuleTest {

    private RegionBonusRule rule;
    private BonusTracker tracker;

    @Before
    public void setUp() {
        rule = new RegionBonusRule(new AustraliaEdition().cards());
        tracker = new BonusTracker();
    }

    @Test
    public void question1_westernAustraliaCanBeCompleted() {
        // The original misspelled it "Wester Australia", so this never gave a bonus.
        PlayerState player = playerWithDraft("A", "B", "C", "D", "E", "F", "H");
        assertEquals(Map.of(player, 3), rule.award(List.of(player), tracker));
    }

    @Test
    public void question1_theCatchCardCountsTowardsARegion() {
        // D is the 7th card (Catch). The original checked regions before adding it.
        PlayerState player = playerWithDraft("A", "B", "C", "E", "F", "H", "D");
        assertEquals(Map.of(player, 3), rule.award(List.of(player), tracker));
    }

    @Test
    public void sitesFromEarlierRoundsCount() {
        PlayerState player = playerWithDraft("A", "B", "E", "F", "H", "I", "J");
        rule.award(List.of(player), tracker);
        player.recordVisitedSites();
        player.clearRoundCards();
        // Next round: C and D complete Western Australia together with A and B from round 1.
        player.receiveHand(cards("C", "D"));
        player.draftFromHand(card("C"));
        player.draftFromHand(card("D"));
        assertEquals(Map.of(player, 3), rule.award(List.of(player), tracker));
    }

    @Test
    public void playersCompletingTheSameRegionInTheSameRoundAllGetTheBonus() {
        PlayerState first = playerWithDraft(0, "A", "B", "C", "D", "E", "F", "G");
        PlayerState second = playerWithDraft(1, "A", "B", "C", "D", "I", "J", "K");
        // Both complete Western Australia (A-D) in the same round; neither completes another region.
        assertEquals(Map.of(first, 3, second, 3), rule.award(List.of(first, second), tracker));
    }

    @Test
    public void aPlayerCompletingARegionLaterGetsNoBonus() {
        PlayerState early = playerWithDraft(0, "A", "B", "C", "D", "E", "F", "G");
        rule.award(List.of(early), tracker);
        PlayerState late = playerWithDraft(1, "A", "B", "C", "D", "I", "J", "K");
        Map<PlayerState, Integer> awarded = rule.award(List.of(late), tracker);
        assertTrue(awarded.isEmpty());
        assertTrue("the region still counts as completed", late.completedRegions().contains(AustraliaEdition.WESTERN_AUSTRALIA));
    }

    @Test
    public void aRegionIsOnlyAwardedOncePerPlayer() {
        PlayerState player = playerWithDraft("A", "B", "C", "D", "E", "F", "G");
        rule.award(List.of(player), tracker);
        assertTrue(rule.award(List.of(player), tracker).isEmpty());
    }
}
