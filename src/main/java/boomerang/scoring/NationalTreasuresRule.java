package boomerang.scoring;

import boomerang.model.Card;
import boomerang.model.ChoiceSymbol;
import boomerang.model.PlayerState;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Europe's National Treasures: a player may choose one unscored treasure that is
 * in their own draft and scores it per matching icon in the other players' drafts.
 * The 4/3/2 multiplier depends on the number of players.
 */
public final class NationalTreasuresRule implements ChoiceScoringRule {

    public static final String CATEGORY = "National treasures";

    @Override
    public String category() {
        return CATEGORY;
    }

    @Override
    public List<ScoreOption> options(PlayerState player, RoundContext context) {
        Set<ChoiceSymbol> own = new LinkedHashSet<>();
        for (Card card : player.draft()) {
            card.optionalChoiceSymbol()
                    .filter(symbol -> !player.usedChoices().contains(symbol))
                    .ifPresent(own::add);
        }
        List<ScoreOption> options = new ArrayList<>();
        for (ChoiceSymbol symbol : own) {
            long opponents = context.allPlayers().stream()
                    .filter(other -> other != player)
                    .flatMap(other -> other.draft().stream())
                    .filter(card -> symbol.equals(card.optionalChoiceSymbol().orElse(null)))
                    .count();
            options.add(new ScoreOption(symbol, (int) (opponents * multiplier(context.playerCount()))));
        }
        return options;
    }

    private static int multiplier(int playerCount) {
        return switch (playerCount) {
            case 2 -> 4;
            case 3 -> 3;
            default -> 2;
        };
    }
}
