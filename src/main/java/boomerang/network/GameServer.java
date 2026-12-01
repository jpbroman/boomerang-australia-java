package boomerang.network;

import boomerang.edition.Edition;
import boomerang.event.EventBus;
import boomerang.event.GameEvent;
import boomerang.game.Game;
import boomerang.game.NextPlayerPassing;
import boomerang.game.PassingStrategy;
import boomerang.game.PlayerSeat;
import boomerang.model.PlayerResult;
import boomerang.model.PlayerState;
import boomerang.network.Message.Info;
import boomerang.network.Message.Welcome;
import boomerang.player.BotController;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Hosts a game: waits for the network players to connect, adds the bots and runs
 * the game. The server does not host a player of its own (allowed by the exam);
 * every human player connects as a client.
 */
public final class GameServer {

    /** The port used by the original program. */
    public static final int DEFAULT_PORT = 2048;

    private final Edition edition;
    private final int humans;
    private final int bots;
    private final PassingStrategy passing;
    private final Random random;
    private final PrintStream log;
    private ServerSocket serverSocket;

    public GameServer(Edition edition, int humans, int bots, Random random, PrintStream log) {
        this(edition, humans, bots, new NextPlayerPassing(), random, log);
    }

    public GameServer(Edition edition, int humans, int bots, PassingStrategy passing,
                      Random random, PrintStream log) {
        this.edition = Objects.requireNonNull(edition, "edition");
        this.humans = humans;
        this.bots = bots;
        this.passing = Objects.requireNonNull(passing, "passing");
        this.random = Objects.requireNonNull(random, "random");
        this.log = Objects.requireNonNull(log, "log");
    }

    /**
     * Opens the server socket. Port 0 picks any free port, which tests use.
     *
     * @return the port actually used
     */
    public int bind(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        return serverSocket.getLocalPort();
    }

    /** Waits for every network player, plays the game and returns the ranking. */
    public List<PlayerResult> run() throws IOException {
        if (serverSocket == null) {
            throw new IllegalStateException("Call bind(port) before run().");
        }
        EventBus events = new EventBus();
        List<PlayerSeat> seats = new ArrayList<>();
        List<Connection> connections = new ArrayList<>();
        try {
            for (int id = 0; id < humans; id++) {
                Connection connection = acceptPlayer(id);
                connections.add(connection);
                RemotePlayerController controller = new RemotePlayerController(id, connection,
                        new BotController(new Random(random.nextLong())),
                        playerId -> {
                            log.println("Player " + playerId + " disconnected; a bot takes over.");
                            events.publish(new GameEvent.PlayerReplacedByBot(playerId));
                        });
                seats.add(new PlayerSeat(new PlayerState(id, edition.rounds()), controller));
            }
            for (int id = humans; id < humans + bots; id++) {
                seats.add(new PlayerSeat(new PlayerState(id, edition.rounds()),
                        new BotController(new Random(random.nextLong()))));
                log.println("Player " + id + " is a bot.");
            }
            events.subscribe(this::logProgress);
            List<PlayerResult> ranking = new Game(edition, seats, passing, events, random).play();
            for (Connection connection : connections) {
                try {
                    connection.finish();
                } catch (IOException e) {
                    log.println("Could not send the finish frame to a client: " + e.getMessage());
                }
            }
            return ranking;
        } finally {
            connections.forEach(Connection::close);
            serverSocket.close();
        }
    }

    private Connection acceptPlayer(int id) throws IOException {
        log.println("Waiting for player " + id + " to connect...");
        Socket socket = serverSocket.accept();
        Connection connection = Connections.accept(socket);
        try {
            connection.send(new Welcome(id));
            connection.send(new Info("Waiting for all players to connect..."));
        } catch (IOException e) {
            // The controller notices the broken connection at its first request and lets a bot take over.
            log.println("Player " + id + " disconnected while joining.");
        }
        log.println("Player " + id + " connected from " + socket.getInetAddress().getHostAddress() + ".");
        return connection;
    }

    private void logProgress(GameEvent event) {
        switch (event) {
            case GameEvent.RoundStarted round -> log.println("Round " + (round.round() + 1) + " started.");
            case GameEvent.GameOver over -> over.ranking().forEach(result -> log.println(
                    result.rank() + ". Player " + result.playerId() + ": " + result.total() + " points"));
            default -> {
                // Other events are only of interest to the players.
            }
        }
    }
}
