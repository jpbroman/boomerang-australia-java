package boomerang.testutil;

import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.player.ChoicePurpose;
import boomerang.player.PlayerController;
import boomerang.scoring.ScoreOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A test double: always picks the first card of the hand, scores the most valuable
 * option, and records every hand it was shown and every event it received.
 */
public final class RecordingController implements PlayerController {

    /** One request to choose a card: what the player was shown and what it chose. */
    public record Choice(ChoicePurpose purpose, List<Card> hand, Card chosen) {
    }

    public final List<Choice> choices = new ArrayList<>();
    public final List<GameEvent> events = new ArrayList<>();
    public final List<List<ScoreOption>> offeredOptions = new ArrayList<>();

    @Override
    public Card chooseCard(List<Card> hand, ChoicePurpose purpose) {
        Card chosen = hand.get(0);
        choices.add(new Choice(purpose, List.copyOf(hand), chosen));
        return chosen;
    }

    @Override
    public Optional<ScoreOption> chooseScoreOption(List<ScoreOption> options) {
        offeredOptions.add(List.copyOf(options));
        return options.stream().max(Comparator.comparingInt(ScoreOption::points));
    }

    @Override
    public void onEvent(GameEvent event) {
        events.add(event);
    }

    /** The events of one type, in the order they were received. */
    public <T extends GameEvent> List<T> eventsOf(Class<T> type) {
        return events.stream().filter(type::isInstance).map(type::cast).toList();
    }
}
