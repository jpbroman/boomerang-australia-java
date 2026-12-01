package boomerang.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * A deck of cards that can be shuffled and dealt from the top.
 * The {@link Random} is injected so that tests can decide the card order
 * (requirement 3: shuffle the cards).
 */
public final class Deck {

    private final List<Card> cards;
    private final Random random;

    public Deck(List<Card> cards, Random random) {
        this.cards = new ArrayList<>(Objects.requireNonNull(cards, "cards"));
        this.random = Objects.requireNonNull(random, "random");
    }

    /** Shuffles the remaining cards. */
    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    /**
     * Removes and returns the top {@code count} cards.
     *
     * @throws IllegalStateException if fewer than {@code count} cards remain
     */
    public List<Card> deal(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Cannot deal a negative number of cards: " + count);
        }
        if (count > cards.size()) {
            throw new IllegalStateException("Cannot deal " + count + " cards, only " + cards.size() + " left.");
        }
        List<Card> top = new ArrayList<>(cards.subList(0, count));
        cards.subList(0, count).clear();
        return top;
    }

    /** Cards still in the deck, in deal order. Used to carry unused cards to the next round. */
    public List<Card> remaining() {
        return List.copyOf(cards);
    }

    public int size() {
        return cards.size();
    }
}
