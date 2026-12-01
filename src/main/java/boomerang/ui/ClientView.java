package boomerang.ui;

import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.ScoreOption;
import java.util.List;
import java.util.Optional;

/**
 * What the client shows and asks its user. The client depends on this interface,
 * so the console view can be replaced (e.g. by a graphical one, or by an automatic
 * view in tests) without changing the client.
 */
public interface ClientView {

    /**
     * The server has told us which player we are.
     *
     * @param playerId our player id
     */
    void welcome(int playerId);

    /**
     * A short informational text from the server.
     *
     * @param text the text to show
     */
    void info(String text);

    /**
     * Something happened in the game.
     *
     * @param event the event to show
     */
    void show(GameEvent event);

    /**
     * Asks the user to choose a card.
     *
     * @param hand    the cards to choose from
     * @param purpose whether this is the Throw card or a drafted card
     * @return a card from {@code hand}
     */
    Card askCard(List<Card> hand, ChoicePurpose purpose);

    /**
     * Asks the user to choose at most one option.
     *
     * @param options the options offered
     * @return one of the options, or empty to choose none
     */
    Optional<ScoreOption> askScoreOption(List<ScoreOption> options);
}
