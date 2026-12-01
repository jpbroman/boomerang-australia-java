package boomerang.player;

import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.scoring.ScoreOption;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * A simple computer player: picks a random card and scores the activity worth the
 * most points. The {@link Random} is injected so tests can use a fixed seed.
 */
public final class BotController implements PlayerController {

    private final Random random;

    public BotController(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Card chooseCard(List<Card> hand, ChoicePurpose purpose) {
        if (hand.isEmpty()) {
            throw new IllegalArgumentException("Cannot choose from an empty hand.");
        }
        // Any card may be chosen; the original's nextInt(size - 1) could never pick the last one.
        return hand.get(random.nextInt(hand.size()));
    }

    @Override
    public Optional<ScoreOption> chooseScoreOption(List<ScoreOption> options) {
        return options.stream()
                .filter(option -> option.points() > 0)
                .max(Comparator.comparingInt(ScoreOption::points));
    }

    @Override
    public void onEvent(GameEvent event) {
        // A bot does not need to react to events.
    }
}
