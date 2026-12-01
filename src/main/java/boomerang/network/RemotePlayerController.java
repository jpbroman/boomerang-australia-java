package boomerang.network;

import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.network.Message.CardChosen;
import boomerang.network.Message.ChooseCardRequest;
import boomerang.network.Message.ChooseScoreOptionRequest;
import boomerang.network.Message.Info;
import boomerang.network.Message.ScoreOptionChosen;
import boomerang.player.ChoicePurpose;
import boomerang.player.PlayerController;
import boomerang.scoring.ScoreOption;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Server-side stand-in for a player on another computer (Remote Proxy). Forwards
 * requests and events to the client and validates the answers, since a server must
 * not trust its clients. If the connection breaks, a fallback controller (a bot)
 * plays for the player for the rest of the game, so the game can always finish.
 */
public final class RemotePlayerController implements PlayerController {

    /** How many invalid answers in a row are tolerated before the fallback decides. */
    static final int MAX_INVALID_ANSWERS = 3;

    private final int playerId;
    private final Connection connection;
    private final PlayerController fallback;
    private final DisconnectListener disconnectListener;
    private boolean disconnected;

    /** Told when the connection to a player is lost, e.g. to inform the other players. */
    @FunctionalInterface
    public interface DisconnectListener {
        void playerDisconnected(int playerId);
    }

    public RemotePlayerController(int playerId, Connection connection, PlayerController fallback,
                                  DisconnectListener disconnectListener) {
        this.playerId = playerId;
        this.connection = Objects.requireNonNull(connection, "connection");
        this.fallback = Objects.requireNonNull(fallback, "fallback");
        this.disconnectListener = Objects.requireNonNull(disconnectListener, "disconnectListener");
    }

    public boolean isDisconnected() {
        return disconnected;
    }

    @Override
    public Card chooseCard(List<Card> hand, ChoicePurpose purpose) {
        for (int attempt = 0; attempt < MAX_INVALID_ANSWERS && !disconnected; attempt++) {
            try {
                connection.send(new ChooseCardRequest(hand, purpose));
                Message answer = connection.receive();
                if (answer instanceof CardChosen chosen && hand.contains(chosen.card())) {
                    return chosen.card();
                }
                connection.send(new Info("That card is not in your hand. Please choose again."));
            } catch (IOException e) {
                disconnect();
            }
        }
        return fallback.chooseCard(hand, purpose);
    }

    @Override
    public Optional<ScoreOption> chooseScoreOption(List<ScoreOption> options) {
        for (int attempt = 0; attempt < MAX_INVALID_ANSWERS && !disconnected; attempt++) {
            try {
                connection.send(new ChooseScoreOptionRequest(options));
                Message answer = connection.receive();
                if (answer instanceof ScoreOptionChosen chosen
                        && (chosen.option() == null || options.contains(chosen.option()))) {
                    return Optional.ofNullable(chosen.option());
                }
                connection.send(new Info("That option was not offered. Please choose again."));
            } catch (IOException e) {
                disconnect();
            }
        }
        return fallback.chooseScoreOption(options);
    }

    @Override
    public void onEvent(GameEvent event) {
        if (disconnected) {
            return;
        }
        try {
            connection.send(new Message.EventMessage(event));
        } catch (IOException e) {
            disconnect();
        }
    }

    private void disconnect() {
        if (disconnected) {
            return;
        }
        disconnected = true;
        connection.close();
        disconnectListener.playerDisconnected(playerId);
    }
}
