package boomerang.event;

import boomerang.model.Card;
import boomerang.model.PlayerResult;
import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Something that happened in the game. A sealed interface: every kind of event is
 * listed here, so listeners can handle them exhaustively with a switch.
 */
public sealed interface GameEvent extends Serializable {

    /** The game has started. */
    record GameStarted(String editionName, int playerCount, int rounds) implements GameEvent {
    }

    /** A new round has started (requirement 11). Rounds are 0-based. */
    record RoundStarted(int round) implements GameEvent {
    }

    /**
     * Every player has drafted a card; shows each player's drafted cards except the
     * hidden Throw card (requirements 5 and 7).
     */
    record CardsDrafted(int round, int step, Map<Integer, List<Card>> visibleDrafts) implements GameEvent {
        public CardsDrafted {
            visibleDrafts = Map.copyOf(visibleDrafts);
        }
    }

    /** The round's drafting is over: the Throw cards are revealed (requirement 5). */
    record ThrowCardsRevealed(int round, Map<Integer, Card> throwCards) implements GameEvent {
        public ThrowCardsRevealed {
            throwCards = Map.copyOf(throwCards);
        }
    }

    /** One player's result for a round (requirement 10). */
    record PlayerRoundScore(int playerId, List<Card> draft, Map<String, Integer> points,
                            List<String> completedRegions) implements Serializable {
        public PlayerRoundScore {
            draft = List.copyOf(draft);
            points = Collections.unmodifiableMap(new LinkedHashMap<>(points)); // keeps the order
            completedRegions = List.copyOf(completedRegions);
        }

        public int roundTotal() {
            return points.values().stream().mapToInt(Integer::intValue).sum();
        }
    }

    /** The round has been scored for all players (requirement 10). */
    record RoundScored(int round, List<PlayerRoundScore> scores) implements GameEvent {
        public RoundScored {
            scores = List.copyOf(scores);
        }
    }

    /** A network player lost the connection; a bot plays for them from now on. */
    record PlayerReplacedByBot(int playerId) implements GameEvent {
    }

    /** The game is over; the results are ordered by rank (requirement 12). */
    record GameOver(List<PlayerResult> ranking) implements GameEvent {
        public GameOver {
            ranking = List.copyOf(ranking);
        }
    }
}
