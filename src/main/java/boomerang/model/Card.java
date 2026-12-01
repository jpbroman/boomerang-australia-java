package boomerang.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;

/**
 * An immutable card. A card has at most one symbol of each role; a role that is
 * not printed on the card is {@code null}, and the {@code optional...} accessors
 * make that explicit for callers.
 *
 * @param name         name of the tourist site, e.g. "Uluru"
 * @param site         the site's letter on the score sheet, e.g. "E" (also "*" and "-")
 * @param region       the region the site belongs to
 * @param number       the throw number 1-7, used for the Throw and catch score
 * @param valueSymbol  green icon, or {@code null}
 * @param pairSymbol   yellow icon, or {@code null}
 * @param choiceSymbol blue icon, or {@code null}
 */
public record Card(String name, String site, Region region, int number,
                   ValueSymbol valueSymbol, PairSymbol pairSymbol, ChoiceSymbol choiceSymbol)
        implements Serializable {

    public static final int MIN_NUMBER = 1;
    public static final int MAX_NUMBER = 7;

    public Card {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(site, "site");
        Objects.requireNonNull(region, "region");
        if (number < MIN_NUMBER || number > MAX_NUMBER) {
            throw new IllegalArgumentException("Card number must be " + MIN_NUMBER + "-" + MAX_NUMBER
                    + ", but was " + number + " for " + name);
        }
    }

    public Optional<ValueSymbol> optionalValueSymbol() {
        return Optional.ofNullable(valueSymbol);
    }

    public Optional<PairSymbol> optionalPairSymbol() {
        return Optional.ofNullable(pairSymbol);
    }

    public Optional<ChoiceSymbol> optionalChoiceSymbol() {
        return Optional.ofNullable(choiceSymbol);
    }

    @Override
    public String toString() {
        return name + " [" + site + "] (" + number + ")";
    }
}
