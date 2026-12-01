package boomerang.scoring;

import static boomerang.edition.europe.Cuisine.BEER;
import static boomerang.edition.europe.Cuisine.CHEESE;
import static boomerang.edition.europe.Cuisine.WINE;
import static org.junit.Assert.assertEquals;

import boomerang.edition.europe.EuropeEdition;
import boomerang.model.Card;
import boomerang.model.PlayerState;
import java.util.List;
import org.junit.Test;

/** Cuisine: up to 7 scores normally, above 7 scores half rounded up. */
public class HalveAboveSevenRuleTest {

    private final HalveAboveSevenRule rule = new HalveAboveSevenRule();
    private final List<Card> cards = new EuropeEdition().cards();

    private int score(Card... cards) {
        PlayerState player = new PlayerState(0, 4);
        for (Card card : cards) {
            player.addCatchCard(card);
        }
        return rule.score(player, new RoundContext(0, List.of(player)));
    }

    @Test
    public void noIconsScoreZero() {
        assertEquals(0, score());
    }

    @Test
    public void sevenScoresSeven() {
        assertEquals(7, score(card('A'), card('B'), card('C'), card('A'))); // 1+2+3+1
    }

    @Test
    public void eightIsHalvedToFour() {
        assertEquals(4, score(card('D'), card('B'), card('A'))); // 5+2+1
    }

    @Test
    public void elevenIsRoundedUpToSix() {
        assertEquals(6, score(card('A'), card('B'), card('C'), card('D'))); // 1+2+3+5
    }

    @Test
    public void sixteenIsEight() {
        assertEquals(8, score(card('D'), card('D'), card('D'), card('A'))); // 5+5+5+1
    }

    @Test
    public void iconsHaveTheirPrintedValuesAndTotalsAboveSevenAreHalved() {
        assertEquals(WINE.value(), score(card('C')));
        assertEquals(BEER.value() + CHEESE.value(), score(card('A'), card('B')));
        assertEquals(4, score(card('A'), card('B'), card('D'))); // 1+2+5=8, halved
    }

    private Card card(char site) {
        return cards.stream()
                .filter(card -> card.site().equals(String.valueOf(site)))
                .findFirst()
                .orElseThrow();
    }
}
