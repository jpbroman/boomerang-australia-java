package boomerang.network;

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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Renders game events as readable text for UI-protocol clients. */
public final class EventText {

    private EventText() {
    }

    public static String format(GameEvent event, int viewerId) {
        return switch (event) {
            case GameStarted started -> "\n" + started.editionName() + " starts: "
                    + started.playerCount() + " players, " + started.rounds() + " rounds.";
            case RoundStarted round -> "\n========== Round " + (round.round() + 1) + " ==========";
            case CardsDrafted drafted -> draftText(drafted, viewerId);
            case ThrowCardsRevealed revealed -> {
                StringBuilder text = new StringBuilder("\nThe Throw cards are revealed:");
                revealed.throwCards().forEach((id, card) ->
                        text.append("\n  ").append(name(id, viewerId)).append(": ").append(card));
                yield text.toString();
            }
            case RoundScored scored -> scoreText(scored, viewerId);
            case PlayerReplacedByBot replaced ->
                    name(replaced.playerId(), viewerId) + " lost the connection; a bot plays for them from now on.";
            case GameOver over -> resultsText(over, viewerId);
        };
    }

    private static String draftText(CardsDrafted drafted, int viewerId) {
        StringBuilder text = new StringBuilder(
                "\nDrafted cards after step " + drafted.step() + " (Throw cards are hidden):");
        for (Map.Entry<Integer, List<Card>> entry : drafted.visibleDrafts().entrySet()) {
            text.append("\n").append(name(entry.getKey(), viewerId)).append(":");
            for (Card card : entry.getValue()) {
                text.append("\n  ").append(card);
            }
        }
        return text.toString();
    }

    private static String scoreText(RoundScored scored, int viewerId) {
        StringBuilder text = new StringBuilder("\nScores for round " + (scored.round() + 1) + ":");
        for (PlayerRoundScore score : scored.scores()) {
            text.append("\n").append(name(score.playerId(), viewerId)).append(" drafted:");
            for (Card card : score.draft()) {
                text.append("\n  ").append(card);
            }
            score.points().forEach((category, points) ->
                    text.append(String.format("\n  %-18s %3d", category, points)));
            text.append(String.format("\n  %-18s %3d", "Round total", score.roundTotal()));
            if (!score.completedRegions().isEmpty()) {
                text.append("\n  Completed regions: ").append(String.join(", ", score.completedRegions()));
            }
        }
        return text.toString();
    }

    private static String resultsText(GameOver over, int viewerId) {
        StringBuilder text = new StringBuilder("\n================ Final scores ================");
        for (PlayerResult result : over.ranking()) {
            text.append("\n").append(result.rank()).append(". ")
                    .append(name(result.playerId(), viewerId)).append(": ")
                    .append(result.total()).append(" points");
            result.categoryTotals().forEach((category, points) ->
                    text.append(String.format("\n     %-18s %3d", category, points)));
        }
        String winners = over.ranking().stream()
                .filter(result -> result.rank() == 1)
                .map(result -> name(result.playerId(), viewerId))
                .collect(Collectors.joining(" and "));
        return text.append("\n\nThe winner is ").append(winners).append("!").toString();
    }

    private static String name(int id, int viewerId) {
        return id == viewerId ? "Player " + id + " (you)" : "Player " + id;
    }
}
