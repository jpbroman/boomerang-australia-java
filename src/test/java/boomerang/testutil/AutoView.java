package boomerang.testutil;

import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.ScoreOption;
import boomerang.ui.ClientView;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/** A ClientView that answers by itself (first card, best option) and records what it was shown. */
public final class AutoView implements ClientView {

    public volatile int playerId = -1;
    public final List<GameEvent> events = new CopyOnWriteArrayList<>();
    public final List<String> infos = new CopyOnWriteArrayList<>();

    @Override
    public void welcome(int playerId) {
        this.playerId = playerId;
    }

    @Override
    public void info(String text) {
        infos.add(text);
    }

    @Override
    public void show(GameEvent event) {
        events.add(event);
    }

    @Override
    public Card askCard(List<Card> hand, ChoicePurpose purpose) {
        return hand.get(0);
    }

    @Override
    public Optional<ScoreOption> askScoreOption(List<ScoreOption> options) {
        return options.stream().max((a, b) -> Integer.compare(a.points(), b.points()));
    }

    public <T extends GameEvent> List<T> eventsOf(Class<T> type) {
        return events.stream().filter(type::isInstance).map(type::cast).toList();
    }
}
