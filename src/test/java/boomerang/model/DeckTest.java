package boomerang.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;

import boomerang.edition.australia.AustraliaEdition;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import org.junit.Test;

/** Requirements 3 and 4: shuffle the deck and deal seven cards to each player. */
public class DeckTest {

    private final List<Card> cards = new AustraliaEdition().cards();

    @Test
    public void dealingRemovesCardsFromTheTop() {
        Deck deck = new Deck(cards, new Random(1));
        List<Card> hand = deck.deal(7);
        assertEquals(cards.subList(0, 7), hand);
        assertEquals(21, deck.size());
    }

    @Test
    public void fourPlayersGetSevenDifferentCardsEach() {
        Deck deck = new Deck(cards, new Random(1));
        deck.shuffle();
        HashSet<Card> dealt = new HashSet<>();
        for (int player = 0; player < 4; player++) {
            List<Card> hand = deck.deal(7);
            assertEquals(7, hand.size());
            dealt.addAll(hand);
        }
        assertEquals(28, dealt.size());
        assertEquals(0, deck.size());
    }

    @Test
    public void shufflingChangesTheOrderButKeepsTheCards() {
        Deck deck = new Deck(cards, new Random(42));
        deck.shuffle();
        List<Card> shuffled = deck.deal(28);
        assertNotEquals(cards, shuffled);
        assertEquals(new HashSet<>(cards), new HashSet<>(shuffled));
    }

    @Test
    public void theSameSeedGivesTheSameOrder() {
        Deck a = new Deck(cards, new Random(7));
        Deck b = new Deck(cards, new Random(7));
        a.shuffle();
        b.shuffle();
        assertEquals(a.deal(28), b.deal(28));
    }

    @Test
    public void dealingMoreThanIsLeftFails() {
        Deck deck = new Deck(cards, new Random(1));
        deck.deal(25);
        assertThrows(IllegalStateException.class, () -> deck.deal(4));
    }

    @Test
    public void theDeckDoesNotChangeTheListItWasGiven() {
        List<Card> original = new ArrayList<>(cards);
        Deck deck = new Deck(original, new Random(1));
        deck.shuffle();
        deck.deal(7);
        assertEquals(cards, original);
    }
}
