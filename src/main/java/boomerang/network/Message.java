package boomerang.network;

import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.ScoreOption;
import java.io.Serializable;
import java.util.List;

/**
 * The typed protocol between server and client. Replaces the original's free-text
 * messages, where the client searched for words like "Type" and "keep" to know
 * when to answer.
 */
public sealed interface Message extends Serializable {

    /** Server to client, once after connecting: which player you are. */
    record Welcome(int playerId) implements Message {
    }

    /** Server to client: a short informational text, e.g. "waiting for players". */
    record Info(String text) implements Message {
    }

    /** Server to client: choose one card of the hand. */
    record ChooseCardRequest(List<Card> hand, ChoicePurpose purpose) implements Message {
        public ChooseCardRequest {
            hand = List.copyOf(hand);
        }
    }

    /** Client to server: the chosen card. */
    record CardChosen(Card card) implements Message {
    }

    /** Server to client: choose at most one option to score. */
    record ChooseScoreOptionRequest(List<ScoreOption> options) implements Message {
        public ChooseScoreOptionRequest {
            options = List.copyOf(options);
        }
    }

    /** Client to server: the chosen option, or {@code null} to score none. */
    record ScoreOptionChosen(ScoreOption option) implements Message {
    }

    /** Server to client: something happened in the game. */
    record EventMessage(GameEvent event) implements Message {
    }
}
