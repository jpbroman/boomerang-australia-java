package boomerang.network;

import static boomerang.testutil.TestCards.card;
import static boomerang.testutil.TestCards.cards;
import static org.junit.Assert.assertEquals;

import boomerang.event.GameEvent;
import boomerang.network.Message.CardChosen;
import boomerang.network.Message.ChooseCardRequest;
import boomerang.network.Message.EventMessage;
import boomerang.network.Message.Welcome;
import boomerang.player.ChoicePurpose;
import boomerang.testutil.InMemoryConnection;
import boomerang.ui.ConsoleView;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.Test;

/** The client answers the server's requests and stops when the game is over. */
public class GameClientTest {

    @Test(timeout = 10_000)
    public void theClientAsksTheUserAndSendsAValidCard() throws Exception {
        InMemoryConnection[] ends = InMemoryConnection.pair();
        InMemoryConnection server = ends[0];
        ConsoleView view = new ConsoleView(new BufferedReader(new StringReader("Q\nA\n")),
                new PrintStream(new ByteArrayOutputStream()));
        CompletableFuture<Void> client = CompletableFuture.runAsync(() -> {
            try {
                new GameClient(ends[1], view).run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        server.send(new Welcome(0));
        server.send(new ChooseCardRequest(cards("A", "B"), ChoicePurpose.THROW));
        assertEquals(new CardChosen(card("A")), server.receive()); // "Q" was rejected by the view
        server.send(new EventMessage(new GameEvent.GameOver(List.of())));
        client.get(5, TimeUnit.SECONDS); // the client stops after GameOver
    }
}
