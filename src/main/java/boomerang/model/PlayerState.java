package boomerang.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Everything the game knows about one player: hand, drafted cards, visited sites,
 * used choices and the score sheet. Pure data with simple invariants; how the
 * player makes decisions is handled by a PlayerController, not here.
 *
 * <p>The draft is kept in drafting order: the first card is the Throw card and,
 * once the round is complete, the last card is the Catch card.
 */
public final class PlayerState {

    private final int id;
    private final List<Card> hand = new ArrayList<>();
    private final List<Card> draft = new ArrayList<>();
    private final Set<String> visitedSites = new LinkedHashSet<>();
    private final Set<Region> completedRegions = new LinkedHashSet<>();
    private final Set<ChoiceSymbol> usedChoices = new LinkedHashSet<>();
    private final ScoreSheet scoreSheet;

    public PlayerState(int id, int rounds) {
        this.id = id;
        this.scoreSheet = new ScoreSheet(rounds);
    }

    public int id() {
        return id;
    }

    // ----- hand -----

    public List<Card> hand() {
        return Collections.unmodifiableList(hand);
    }

    /** Replaces the hand, e.g. when dealt or when receiving a passed hand. */
    public void receiveHand(List<Card> cards) {
        hand.clear();
        hand.addAll(Objects.requireNonNull(cards, "cards"));
    }

    /** Removes and returns the whole hand, so it can be passed to another player. */
    public List<Card> takeHand() {
        List<Card> taken = new ArrayList<>(hand);
        hand.clear();
        return taken;
    }

    // ----- draft -----

    /**
     * Moves a card from the hand to the draft.
     *
     * @throws IllegalArgumentException if the card is not in the hand
     */
    public void draftFromHand(Card card) {
        if (!hand.remove(card)) {
            throw new IllegalArgumentException("Player " + id + " cannot draft " + card + ": it is not in the hand.");
        }
        draft.add(card);
    }

    /** Adds the Catch card, which is received from another player rather than drafted (requirement 9). */
    public void addCatchCard(Card card) {
        draft.add(Objects.requireNonNull(card, "card"));
    }

    public List<Card> draft() {
        return Collections.unmodifiableList(draft);
    }

    /** The first drafted card, kept hidden from the others until the round ends (requirement 5). */
    public Card throwCard() {
        if (draft.isEmpty()) {
            throw new IllegalStateException("Player " + id + " has not chosen a Throw card yet.");
        }
        return draft.get(0);
    }

    /** The last card of a complete draft (requirement 9). */
    public Card catchCard() {
        if (draft.size() < 2) {
            throw new IllegalStateException("Player " + id + " has no Catch card yet.");
        }
        return draft.get(draft.size() - 1);
    }

    /** The drafted cards that the other players may see: all but the hidden Throw card. */
    public List<Card> visibleDraft() {
        return draft.isEmpty() ? List.of() : Collections.unmodifiableList(draft.subList(1, draft.size()));
    }

    /** Clears hand and draft before a new round. Visited sites, choices and scores are kept. */
    public void clearRoundCards() {
        hand.clear();
        draft.clear();
    }

    // ----- sites, regions and choices that last for the whole game -----

    public Set<String> visitedSites() {
        return Collections.unmodifiableSet(visitedSites);
    }

    /** Sites in the current draft that were not visited in earlier rounds (requirement 10b). */
    public Set<String> newSitesInDraft() {
        Set<String> sites = new LinkedHashSet<>();
        for (Card card : draft) {
            if (!visitedSites.contains(card.site())) {
                sites.add(card.site());
            }
        }
        return sites;
    }

    /** Marks the current draft's sites as visited. Called once per round, after scoring. */
    public void recordVisitedSites() {
        for (Card card : draft) {
            visitedSites.add(card.site());
        }
    }

    public Set<Region> completedRegions() {
        return Collections.unmodifiableSet(completedRegions);
    }

    public void markRegionCompleted(Region region) {
        completedRegions.add(Objects.requireNonNull(region, "region"));
    }

    public Set<ChoiceSymbol> usedChoices() {
        return Collections.unmodifiableSet(usedChoices);
    }

    /** Records that a choice (e.g. an activity) has been scored; it cannot be scored again (10e ii). */
    public void markChoiceUsed(ChoiceSymbol choice) {
        if (!usedChoices.add(Objects.requireNonNull(choice, "choice"))) {
            throw new IllegalStateException(choice.displayName() + " has already been scored by player " + id);
        }
    }

    public ScoreSheet scoreSheet() {
        return scoreSheet;
    }

    @Override
    public String toString() {
        return "Player " + id;
    }
}
