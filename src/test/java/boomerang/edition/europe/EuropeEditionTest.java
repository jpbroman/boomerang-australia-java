package boomerang.edition.europe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import boomerang.model.Card;
import boomerang.model.Region;
import boomerang.scoring.HalveAboveSevenRule;
import boomerang.scoring.NationalTreasuresRule;
import boomerang.scoring.PassportBonusRule;
import boomerang.scoring.ThrowCatchDifferenceRule;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/** The 28-card deck and the score sheet categories from the Europe rulebook. */
public class EuropeEditionTest {

    private final EuropeEdition edition = new EuropeEdition();

    @Test
    public void theDeckHasSevenRegionsOfFourSites() {
        assertEquals(28, edition.cards().size());
        assertEquals(7, edition.regions().size());
        assertEquals(Set.of("M", "N", "O", "P"), edition.sitesIn(EuropeEdition.BENELUX));
        Set<String> sites = new HashSet<>();
        for (Card card : edition.cards()) {
            assertTrue("Duplicate site " + card.site(), sites.add(card.site()));
        }
        for (Region region : edition.regions()) {
            assertEquals(4, edition.sitesIn(region).size());
        }
    }

    @Test
    public void eachThrowNumberAppearsFourTimes() {
        for (int number = Card.MIN_NUMBER; number <= Card.MAX_NUMBER; number++) {
            final int expectedNumber = number;
            long count = edition.cards().stream()
                    .filter(card -> card.number() == expectedNumber)
                    .count();
            assertEquals("Throw number " + number, 4, count);
        }
    }

    @Test
    public void theScoreSheetUsesTheEuropeRulesInOrder() {
        assertEquals(List.of("Throw and catch", "Tourist sites", "Cuisine", "Transport",
                        "National treasures", "Region bonus", "Passport bonus"), categories());
        assertEquals(List.of(PassportBonusRule.CATEGORY, ThrowCatchDifferenceRule.CATEGORY),
                edition.tieBreakCategories());
    }

    @Test
    public void theEuropeSpecificRulesAreInstalled() {
        assertTrue(edition.scoringRules().stream().anyMatch(rule -> rule instanceof HalveAboveSevenRule));
        assertTrue(edition.choiceRules().stream().anyMatch(rule -> rule instanceof NationalTreasuresRule));
        assertTrue(edition.bonusRules().stream().anyMatch(rule -> rule instanceof PassportBonusRule));
    }

    private List<String> categories() {
        List<String> categories = new java.util.ArrayList<>();
        edition.scoringRules().forEach(rule -> categories.add(rule.category()));
        edition.choiceRules().forEach(rule -> categories.add(rule.category()));
        edition.bonusRules().forEach(rule -> categories.add(rule.category()));
        return categories;
    }
}
