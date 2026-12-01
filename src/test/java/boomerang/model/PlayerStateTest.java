package boomerang.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.Activity;
import boomerang.edition.australia.AustraliaEdition;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/** The player's cards during a round (requirements 5, 7, 9 and 10b). */
public class PlayerStateTest {

    private List<Card> cards;
    private PlayerState player;

    @Before
    public void setUp() {
        cards = new AustraliaEdition().cards();
        player = new PlayerState(0, 4);
        player.receiveHand(cards.subList(0, 7));
    }

    @Test
    public void draftingMovesTheCardFromHandToDraft() {
        player.draftFromHand(cards.get(3));
        assertEquals(List.of(cards.get(3)), player.draft());
        assertEquals(6, player.hand().size());
        assertTrue(!player.hand().contains(cards.get(3)));
    }

    @Test
    public void aCardThatIsNotInTheHandCannotBeDrafted() {
        // The original silently drafted nothing and crashed later.
        assertThrows(IllegalArgumentException.class, () -> player.draftFromHand(cards.get(20)));
    }

    @Test
    public void theThrowCardIsFirstAndHiddenFromOthers() {
        player.draftFromHand(cards.get(2));
        player.draftFromHand(cards.get(5));
        assertEquals(cards.get(2), player.throwCard());
        assertEquals(List.of(cards.get(5)), player.visibleDraft());
    }

    @Test
    public void theCatchCardIsTheLastCard() {
        player.draftFromHand(cards.get(0));
        player.addCatchCard(cards.get(10));
        assertEquals(cards.get(10), player.catchCard());
    }

    @Test
    public void takeHandEmptiesTheHand() {
        List<Card> passed = player.takeHand();
        assertEquals(7, passed.size());
        assertTrue(player.hand().isEmpty());
    }

    @Test
    public void onlySitesNotVisitedInEarlierRoundsAreNew() {
        player.draftFromHand(cards.get(0)); // A
        player.draftFromHand(cards.get(1)); // B
        player.recordVisitedSites();
        player.clearRoundCards();
        player.receiveHand(List.of(cards.get(0), cards.get(2)));
        player.draftFromHand(cards.get(0)); // A again
        player.draftFromHand(cards.get(2)); // C
        assertEquals(Set.of("C"), player.newSitesInDraft());
    }

    @Test
    public void aChoiceCanOnlyBeScoredOncePerGame() {
        player.markChoiceUsed(Activity.SWIMMING);
        assertThrows(IllegalStateException.class, () -> player.markChoiceUsed(Activity.SWIMMING));
    }
}
