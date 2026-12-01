package boomerang.ui;

import static boomerang.testutil.TestCards.card;
import static boomerang.testutil.TestCards.cards;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.Activity;
import boomerang.event.GameEvent;
import boomerang.model.PlayerResult;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.ScoreOption;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;

/** The console asks again until the input is valid (requirement 7: a card must be selected). */
public class ConsoleViewTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleView viewWithInput(String input) {
        return new ConsoleView(new BufferedReader(new StringReader(input)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void aLetterNotInTheHandIsRejectedAndTheUserIsAskedAgain() {
        // The original drafted nothing for an invalid letter and crashed later.
        ConsoleView view = viewWithInput("Q\nb\n");
        assertEquals(card("B"), view.askCard(cards("A", "B", "C"), ChoicePurpose.DRAFT));
        assertTrue(output().contains("\"Q\" is not a card in your hand"));
    }

    @Test
    public void lettersAreCaseInsensitive() {
        assertEquals(card("C"), viewWithInput("c\n").askCard(cards("A", "B", "C"), ChoicePurpose.THROW));
    }

    @Test
    public void anActivityIsChosenByNumberAndInvalidNumbersAreRejected() {
        List<ScoreOption> options = List.of(new ScoreOption(Activity.SWIMMING, 4), new ScoreOption(Activity.SIGHTSEEING, 0));
        assertEquals(Optional.of(options.get(0)), viewWithInput("x\n5\n1\n").askScoreOption(options));
        assertEquals(Optional.empty(), viewWithInput("0\n").askScoreOption(options));
    }

    @Test
    public void closedInputGivesAClearError() {
        assertThrows(IllegalStateException.class, () -> viewWithInput("").askCard(cards("A"), ChoicePurpose.DRAFT));
    }

    @Test
    public void theOwnPlayerIsMarkedAndTheWinnerIsAnnounced() {
        ConsoleView view = viewWithInput("");
        view.welcome(1);
        view.show(new GameEvent.CardsDrafted(0, 1, Map.of(0, cards("A"), 1, cards("B"))));
        view.show(new GameEvent.GameOver(List.of(
                new PlayerResult(1, 1, 40, Map.of("Tourist sites", 20)),
                new PlayerResult(0, 2, 35, Map.of("Tourist sites", 18)))));
        assertTrue(output().contains("Player 1 (you)"));
        assertTrue(output().contains("The winner is Player 1 (you)!"));
    }
}
