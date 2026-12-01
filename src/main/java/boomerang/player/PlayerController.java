package boomerang.player;

import boomerang.event.GameEventListener;
import boomerang.model.Card;
import boomerang.scoring.ScoreOption;
import java.util.List;
import java.util.Optional;

/**
 * How a player makes decisions. The game core only talks to players through this
 * interface, so a bot, a network player or a test double can be used
 * interchangeably (replaces the original's isBot/online flags).
 * Implementations also receive game events as a {@link GameEventListener}.
 */
public interface PlayerController extends GameEventListener {

    /**
     * Chooses one card from the hand.
     *
     * @param hand    the cards to choose from
     * @param purpose whether this is the Throw card or a drafted card
     * @return a card that is in {@code hand}; the game rejects any other card
     */
    Card chooseCard(List<Card> hand, ChoicePurpose purpose);

    /**
     * Chooses at most one of the options to score (requirement 10e).
     *
     * @param options the options the player may score this round
     * @return one of {@code options}, or empty to score none of them
     */
    Optional<ScoreOption> chooseScoreOption(List<ScoreOption> options);
}
