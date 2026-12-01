package boomerang.scoring;

import java.io.Serializable;
import boomerang.model.ChoiceSymbol;
import java.util.Objects;

/**
 * One option a player may choose to score, e.g. "Swimming, 4 points".
 *
 * @param symbol the choice symbol to score
 * @param points the points it would give this round
 */
public record ScoreOption(ChoiceSymbol symbol, int points) implements Serializable {

    public ScoreOption {
        Objects.requireNonNull(symbol, "symbol");
    }

    @Override
    public String toString() {
        return symbol.displayName() + " (" + points + " points)";
    }
}
