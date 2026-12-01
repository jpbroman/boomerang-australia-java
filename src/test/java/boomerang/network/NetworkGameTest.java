package boomerang.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.AustraliaEdition;
import boomerang.event.GameEvent;
import boomerang.model.PlayerResult;
import boomerang.network.Message.Welcome;
import boomerang.testutil.AutoView;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.Socket;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.Test;

/** Whole games over real sockets on localhost: server, clients and bots together. */
public class NetworkGameTest {

    private static PrintStream silentLog() {
        return new PrintStream(new ByteArrayOutputStream());
    }

    private static CompletableFuture<List<PlayerResult>> startServer(GameServer server) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return server.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static CompletableFuture<Void> startClient(int port, AutoView view) {
        return CompletableFuture.runAsync(() -> {
            try {
                GameClient.connect("127.0.0.1", port, view).run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test(timeout = 30_000)
    public void twoNetworkPlayersAndOneBotPlayAWholeGame() throws Exception {
        GameServer server = new GameServer(new AustraliaEdition(), 2, 1, new Random(5), silentLog());
        int port = server.bind(0);
        CompletableFuture<List<PlayerResult>> game = startServer(server);
        AutoView first = new AutoView();
        AutoView second = new AutoView();
        CompletableFuture<Void> c1 = startClient(port, first);
        CompletableFuture<Void> c2 = startClient(port, second);

        List<PlayerResult> ranking = game.get(20, TimeUnit.SECONDS);
        c1.get(5, TimeUnit.SECONDS);
        c2.get(5, TimeUnit.SECONDS);

        assertEquals(3, ranking.size());
        // The clients may connect in either order; together they are players 0 and 1.
        assertEquals(java.util.Set.of(0, 1), java.util.Set.of(first.playerId, second.playerId));
        for (AutoView view : List.of(first, second)) {
            assertEquals(4, view.eventsOf(GameEvent.RoundScored.class).size());
            assertEquals(ranking, view.eventsOf(GameEvent.GameOver.class).get(0).ranking());
        }
    }

    @Test(timeout = 30_000)
    public void aDisconnectedPlayerIsReplacedByABotAndTheGameFinishes() throws Exception {
        GameServer server = new GameServer(new AustraliaEdition(), 2, 0, new Random(8), silentLog());
        int port = server.bind(0);
        CompletableFuture<List<PlayerResult>> game = startServer(server);
        AutoView stays = new AutoView();
        CompletableFuture<Void> c1 = startClient(port, stays);
        // Another player connects, reads the welcome message and leaves.
        int leaverId;
        try (SocketConnection leaver = new SocketConnection(new Socket("127.0.0.1", port))) {
            leaverId = ((Welcome) leaver.receive()).playerId();
        }

        List<PlayerResult> ranking = game.get(20, TimeUnit.SECONDS);
        c1.get(5, TimeUnit.SECONDS);

        assertEquals(2, ranking.size());
        assertTrue(stays.eventsOf(GameEvent.PlayerReplacedByBot.class).contains(new GameEvent.PlayerReplacedByBot(leaverId)));
        assertEquals(1, stays.eventsOf(GameEvent.GameOver.class).size());
    }
}
