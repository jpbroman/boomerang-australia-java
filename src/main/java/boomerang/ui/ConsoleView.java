package boomerang.ui;

import boomerang.event.GameEvent;
import boomerang.event.GameEvent.CardsDrafted;
import boomerang.event.GameEvent.GameOver;
import boomerang.event.GameEvent.GameStarted;
import boomerang.event.GameEvent.PlayerReplacedByBot;
import boomerang.event.GameEvent.PlayerRoundScore;
import boomerang.event.GameEvent.RoundScored;
import boomerang.event.GameEvent.RoundStarted;
import boomerang.event.GameEvent.ThrowCardsRevealed;
import boomerang.model.Card;
import boomerang.model.PlayerResult;
import boomerang.model.Symbol;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.ScoreOption;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Text-based {@link ClientView}. Input and output are injected so the view can be
 * tested with scripted input. Invalid input is never passed on: the user is asked
 * again until the answer is valid.
 */
public final class ConsoleView implements ClientView {

    private static final int COLUMN_WIDTH = 30;

    private final BufferedReader in;
    private final PrintStream out;
    private int myId = -1;

    /** A view on the program's own console. */
    public ConsoleView() {
        this(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), System.out);
    }

    public ConsoleView(BufferedReader in, PrintStream out) {
        this.in = Objects.requireNonNull(in, "in");
        this.out = Objects.requireNonNull(out, "out");
    }

    @Override
    public void welcome(int playerId) {
        myId = playerId;
        out.println("You are connected to the server as player " + playerId + ".");
    }

    @Override
    public void info(String text) {
        out.println(text);
    }

    @Override
    public void show(GameEvent event) {
        switch (event) {
            case GameStarted started -> out.println("\n" + started.editionName() + " starts: "
                    + started.playerCount() + " players, " + started.rounds() + " rounds.");
            case RoundStarted round -> out.println("\n========== Round " + (round.round() + 1) + " ==========");
            case CardsDrafted drafted -> showDrafts(drafted);
            case ThrowCardsRevealed revealed -> showThrowCards(revealed);
            case RoundScored scored -> showRoundScores(scored);
            case PlayerReplacedByBot replaced -> out.println(playerName(replaced.playerId())
                    + " lost the connection; a bot plays for them from now on.");
            case GameOver over -> showResults(over);
        }
    }

    @Override
    public Card askCard(List<Card> hand, ChoicePurpose purpose) {
        out.println("\nYour hand:\n" + formatCards(hand));
        String prompt = purpose == ChoicePurpose.THROW
                ? "Choose your Throw card (hidden from the others until the round ends). Type its letter:"
                : "Type the letter of the card to draft:";
        while (true) {
            out.println(prompt);
            String answer = readLine().trim();
            for (Card card : hand) {
                if (card.site().equalsIgnoreCase(answer)) {
                    return card;
                }
            }
            out.println("\"" + answer + "\" is not a card in your hand. Letters in your hand: "
                    + hand.stream().map(Card::site).collect(Collectors.joining(", ")));
        }
    }

    @Override
    public Optional<ScoreOption> askScoreOption(List<ScoreOption> options) {
        out.println("\nYou may score one activity this round (each activity only once per game):");
        for (int i = 0; i < options.size(); i++) {
            out.println("  " + (i + 1) + ") " + options.get(i));
        }
        out.println("  0) Do not score an activity this round");
        while (true) {
            out.println("Type a number 0-" + options.size() + ":");
            String answer = readLine().trim();
            try {
                int choice = Integer.parseInt(answer);
                if (choice == 0) {
                    return Optional.empty();
                }
                if (choice >= 1 && choice <= options.size()) {
                    return Optional.of(options.get(choice - 1));
                }
            } catch (NumberFormatException e) {
                // Not a number: fall through and ask again.
            }
            out.println("\"" + answer + "\" is not one of the choices.");
        }
    }

    // ----- formatting -----

    private void showDrafts(CardsDrafted drafted) {
        out.println("\nDrafted cards after step " + drafted.step() + " (Throw cards are hidden):");
        for (Map.Entry<Integer, List<Card>> entry : drafted.visibleDrafts().entrySet()) {
            out.println(playerName(entry.getKey()) + ":\n" + formatCards(entry.getValue()));
        }
    }

    private void showThrowCards(ThrowCardsRevealed revealed) {
        out.println("\nThe Throw cards are revealed:");
        revealed.throwCards().forEach((id, card) -> out.println("  " + playerName(id) + ": " + card));
    }

    private void showRoundScores(RoundScored scored) {
        out.println("\nScores for round " + (scored.round() + 1) + ":");
        for (PlayerRoundScore score : scored.scores()) {
            out.println(playerName(score.playerId()) + " drafted:\n" + formatCards(score.draft()));
            score.points().forEach((category, points) ->
                    out.println(String.format("  %-18s %3d", category, points)));
            out.println(String.format("  %-18s %3d", "Round total", score.roundTotal()));
            if (!score.completedRegions().isEmpty()) {
                out.println("  Completed regions: " + String.join(", ", score.completedRegions()));
            }
        }
    }

    private void showResults(GameOver over) {
        out.println("\n================ Final scores ================");
        for (PlayerResult result : over.ranking()) {
            out.println(result.rank() + ". " + playerName(result.playerId()) + ": " + result.total() + " points");
            result.categoryTotals().forEach((category, points) ->
                    out.println(String.format("     %-18s %3d", category, points)));
        }
        String winners = over.ranking().stream()
                .filter(result -> result.rank() == 1)
                .map(result -> playerName(result.playerId()))
                .collect(Collectors.joining(" and "));
        out.println("\nThe winner is " + winners + "!");
    }

    /** One column per card: name, region and the three symbols. */
    static String formatCards(List<Card> cards) {
        if (cards.isEmpty()) {
            return "  (no cards)";
        }
        StringBuilder text = new StringBuilder();
        row(text, cards, "Site [letter] (nr)", Card::toString);
        row(text, cards, "Region", card -> card.region().name());
        row(text, cards, "Collection", card -> name(card.valueSymbol()));
        row(text, cards, "Animal", card -> name(card.pairSymbol()));
        row(text, cards, "Activity", card -> name(card.choiceSymbol()));
        return text.toString().stripTrailing();
    }

    private static void row(StringBuilder text, List<Card> cards, String label,
                            Function<Card, String> value) {
        text.append(String.format("%20s  ", label + ":"));
        for (Card card : cards) {
            text.append(String.format("%-" + COLUMN_WIDTH + "s", value.apply(card)));
        }
        text.append('\n');
    }

    private static String name(Symbol symbol) {
        return symbol == null ? "-" : symbol.displayName();
    }

    private String playerName(int id) {
        return id == myId ? "Player " + id + " (you)" : "Player " + id;
    }

    private String readLine() {
        try {
            String line = in.readLine();
            if (line == null) {
                throw new IllegalStateException("The input was closed before an answer was given.");
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read from the console", e);
        }
    }
}
