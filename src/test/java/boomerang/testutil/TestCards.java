package boomerang.testutil;

import boomerang.edition.australia.AustraliaEdition;
import boomerang.model.Card;
import boomerang.model.PlayerState;
import java.util.ArrayList;
import java.util.List;

/** Helpers for building players with known Boomerang Australia cards in tests. */
public final class TestCards {

    private static final List<Card> CARDS = new AustraliaEdition().cards();

    private TestCards() {
    }

    /** The Australia card with the given site letter, e.g. "K" for Daintree Rainforest. */
    public static Card card(String site) {
        return CARDS.stream()
                .filter(c -> c.site().equals(site))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No card with site " + site));
    }

    public static List<Card> cards(String... sites) {
        List<Card> result = new ArrayList<>();
        for (String site : sites) {
            result.add(card(site));
        }
        return result;
    }

    /**
     * A player (id 0, four rounds) whose draft is the given cards in order: the
     * first is the Throw card and the last is the Catch card.
     */
    public static PlayerState playerWithDraft(String... sites) {
        return playerWithDraft(0, sites);
    }

    public static PlayerState playerWithDraft(int id, String... sites) {
        PlayerState player = new PlayerState(id, 4);
        List<Card> draft = cards(sites);
        player.receiveHand(draft);
        for (Card card : draft) {
            player.draftFromHand(card);
        }
        return player;
    }
}
