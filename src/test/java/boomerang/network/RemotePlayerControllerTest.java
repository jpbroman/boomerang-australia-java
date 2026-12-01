package boomerang.network;

import static boomerang.testutil.TestCards.card;
import static boomerang.testutil.TestCards.cards;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.Activity;
import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.network.Message.CardChosen;
import boomerang.network.Message.ChooseCardRequest;
import boomerang.network.Message.ChooseScoreOptionRequest;
import boomerang.network.Message.EventMessage;
import boomerang.network.Message.Info;
import boomerang.network.Message.ScoreOptionChosen;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.ScoreOption;
import boomerang.testutil.InMemoryConnection;
import boomerang.testutil.RecordingController;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.Before;
import org.junit.Test;

/** The server's side of a network player: validation and fallback to a bot. */
public class RemotePlayerControllerTest {

    private final List<Card> hand = cards("A", "B", "C");
    private InMemoryConnection server;
    private InMemoryConnection client;
    private final List<Integer> disconnected = new CopyOnWriteArrayList<>();
    private RemotePlayerController controller;

    @Before
    public void setUp() {
        InMemoryConnection[] ends = InMemoryConnection.pair();
        server = ends[0];
        client = ends[1];
        controller = new RemotePlayerController(3, server, new RecordingController(), disconnected::add);
    }

    /** Runs the client side in the background. */
    private CompletableFuture<Void> clientDoes(ThrowingRunnable action) {
        return CompletableFuture.runAsync(() -> {
            try {
                action.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    @Test
    public void theClientsValidChoiceIsReturned() {
        clientDoes(() -> {
            ChooseCardRequest request = (ChooseCardRequest) client.receive();
            assertEquals(ChoicePurpose.DRAFT, request.purpose());
            client.send(new CardChosen(request.hand().get(1)));
        });
        assertEquals(card("B"), controller.chooseCard(hand, ChoicePurpose.DRAFT));
    }

    @Test
    public void aCardThatIsNotInTheHandIsRejectedAndTheClientIsAskedAgain() {
        CompletableFuture<Void> clientSide = clientDoes(() -> {
            client.receive();
            client.send(new CardChosen(card("Z"))); // not in the hand
            assertTrue(client.receive() instanceof Info);
            client.receive();
            client.send(new CardChosen(card("C")));
        });
        assertEquals(card("C"), controller.chooseCard(hand, ChoicePurpose.DRAFT));
        clientSide.join();
        assertFalse(controller.isDisconnected());
    }

    @Test
    public void afterRepeatedInvalidAnswersTheFallbackChoosesAValidCard() {
        clientDoes(() -> {
            for (int i = 0; i < RemotePlayerController.MAX_INVALID_ANSWERS; i++) {
                client.receive();
                client.send(new CardChosen(card("Z")));
                client.receive(); // the Info message
            }
        });
        assertEquals(card("A"), controller.chooseCard(hand, ChoicePurpose.DRAFT)); // fallback picks the first
    }

    @Test
    public void whenTheClientDisconnectsABotTakesOverAndTheGameIsTold() {
        client.close();
        Card chosen = controller.chooseCard(hand, ChoicePurpose.THROW);
        assertTrue(hand.contains(chosen));
        assertTrue(controller.isDisconnected());
        assertEquals(List.of(3), disconnected);
        // Later calls go straight to the bot and never throw.
        controller.onEvent(new GameEvent.RoundStarted(1));
        assertTrue(hand.contains(controller.chooseCard(hand, ChoicePurpose.DRAFT)));
        assertEquals(List.of(3), disconnected); // reported only once
    }

    @Test
    public void aScoreOptionCanBeChosenOrDeclined() {
        List<ScoreOption> options = List.of(new ScoreOption(Activity.SWIMMING, 4), new ScoreOption(Activity.BUSHWALKING, 2));
        clientDoes(() -> {
            ChooseScoreOptionRequest request = (ChooseScoreOptionRequest) client.receive();
            client.send(new ScoreOptionChosen(request.options().get(1)));
            client.receive();
            client.send(new ScoreOptionChosen(null));
        });
        assertEquals(Optional.of(options.get(1)), controller.chooseScoreOption(options));
        assertEquals(Optional.empty(), controller.chooseScoreOption(options));
    }

    @Test
    public void eventsAreForwardedToTheClient() throws Exception {
        controller.onEvent(new GameEvent.RoundStarted(2));
        EventMessage message = (EventMessage) client.receive();
        assertEquals(new GameEvent.RoundStarted(2), message.event());
    }
}
