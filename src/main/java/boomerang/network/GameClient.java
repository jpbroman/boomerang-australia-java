package boomerang.network;

import boomerang.event.GameEvent;
import boomerang.network.Message.CardChosen;
import boomerang.network.Message.ChooseCardRequest;
import boomerang.network.Message.ChooseScoreOptionRequest;
import boomerang.network.Message.EventMessage;
import boomerang.network.Message.Info;
import boomerang.network.Message.ScoreOptionChosen;
import boomerang.network.Message.Welcome;
import boomerang.ui.ClientView;
import java.io.IOException;
import java.net.Socket;
import java.util.Objects;

/**
 * A thin client: shows what the server sends and answers its requests. Contains no
 * game rules; everything is decided on the server.
 */
public final class GameClient {

    private final Connection connection;
    private final ClientView view;

    public GameClient(Connection connection, ClientView view) {
        this.connection = Objects.requireNonNull(connection, "connection");
        this.view = Objects.requireNonNull(view, "view");
    }

    /** Connects to a server. */
    public static GameClient connect(String host, int port, ClientView view) throws IOException {
        return new GameClient(new SocketConnection(new Socket(host, port)), view);
    }

    /**
     * Handles messages until the game is over.
     *
     * @throws IOException if the connection to the server is lost
     */
    public void run() throws IOException {
        try {
            while (true) {
                Message message = connection.receive();
                switch (message) {
                    case Welcome welcome -> view.welcome(welcome.playerId());
                    case Info info -> view.info(info.text());
                    case ChooseCardRequest request ->
                            connection.send(new CardChosen(view.askCard(request.hand(), request.purpose())));
                    case ChooseScoreOptionRequest request ->
                            connection.send(new ScoreOptionChosen(view.askScoreOption(request.options()).orElse(null)));
                    case EventMessage eventMessage -> {
                        view.show(eventMessage.event());
                        if (eventMessage.event() instanceof GameEvent.GameOver) {
                            return;
                        }
                    }
                    case CardChosen ignored -> throw new IOException("The server sent a client message.");
                    case ScoreOptionChosen ignored -> throw new IOException("The server sent a client message.");
                }
            }
        } finally {
            connection.close();
        }
    }
}
