package boomerang.edition.australia;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import boomerang.model.Card;
import boomerang.model.Region;
import boomerang.model.Symbol;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/** Requirement 2: the deck consists of the 28 cards in the exam's table. */
public class AustraliaEditionTest {

    private final AustraliaEdition edition = new AustraliaEdition();

    /**
     * The card table from the exam, written out independently of AustraliaEdition:
     * site | name | region | number | collection | animal | activity ("" = no symbol).
     */
    private static final String[] EXPECTED = {
        "A|The Bungle Bungles|Western Australia|1|Leaves||Indigenous Culture",
        "B|The Pinnacles|Western Australia|1||Kangaroos|Sightseeing",
        "C|Margaret River|Western Australia|1|Shells|Kangaroos|",
        "D|Kalbarri National Park|Western Australia|1|Wildflowers||Bushwalking",
        "E|Uluru|Northern Territory|4||Emus|Indigenous Culture",
        "F|Kakadu National Park|Northern Territory|4||Wombats|Sightseeing",
        "G|Nitmiluk National Park|Northern Territory|4|Shells|Platypuses|",
        "H|King's Canyon|Northern Territory|4||Koalas|Swimming",
        "I|The Great Barrier Reef|Queensland|6|Wildflowers||Sightseeing",
        "J|The Whitsundays|Queensland|6||Kangaroos|Indigenous Culture",
        "K|Daintree Rainforest|Queensland|6|Souvenirs||Bushwalking",
        "L|Surfers Paradise|Queensland|6|Wildflowers||Swimming",
        "M|Barossa Valley|South Australia|3||Koalas|Bushwalking",
        "N|Lake Eyre|South Australia|3||Emus|Swimming",
        "O|Kangaroo Island|South Australia|3||Kangaroos|Bushwalking",
        "P|Mount Gambier|South Australia|3|Wildflowers||Sightseeing",
        "Q|Blue Mountains|New South Wales|5||Wombats|Indigenous Culture",
        "R|Sydney Harbour|New South Wales|5||Emus|Sightseeing",
        "S|Bondi Beach|New South Wales|5||Wombats|Swimming",
        "T|Hunter Valley|New South Wales|5||Emus|Bushwalking",
        "U|Melbourne|Victoria|2||Wombats|Bushwalking",
        "V|The MCG|Victoria|2|Leaves||Indigenous Culture",
        "W|Twelve Apostles|Victoria|2|Shells||Swimming",
        "X|Royal Exhibition Building|Victoria|2|Leaves|Platypuses|",
        "Y|Salamanca Markets|Tasmania|7|Leaves|Emus|",
        "Z|Mount Wellington|Tasmania|7||Koalas|Sightseeing",
        "*|Port Arthur|Tasmania|7|Leaves||Indigenous Culture",
        "-|Richmond|Tasmania|7||Kangaroos|Swimming",
    };

    @Test
    public void theDeckHas28Cards() {
        assertEquals(28, edition.cards().size());
    }

    @Test
    public void everyCardMatchesTheExamTable() {
        assertEquals(EXPECTED.length, edition.cards().size());
        for (String row : EXPECTED) {
            String[] f = row.split("\\|", -1);
            Card card = cardWithSite(f[0]);
            assertEquals(row, f[1], card.name());
            assertEquals(row, f[2], card.region().name());
            assertEquals(row, Integer.parseInt(f[3]), card.number());
            assertEquals(row, f[4], name(card.valueSymbol()));
            assertEquals(row, f[5], name(card.pairSymbol()));
            assertEquals(row, f[6], name(card.choiceSymbol()));
        }
    }

    @Test
    public void siteLettersAreUnique() {
        Set<String> sites = new HashSet<>();
        for (Card card : edition.cards()) {
            assertTrue("duplicate site " + card.site(), sites.add(card.site()));
        }
    }

    @Test
    public void everyCardHasExactlyTwoSymbols() {
        for (Card card : edition.cards()) {
            int symbols = (card.valueSymbol() != null ? 1 : 0) + (card.pairSymbol() != null ? 1 : 0)
                    + (card.choiceSymbol() != null ? 1 : 0);
            assertEquals(card.toString(), 2, symbols);
        }
    }

    @Test
    public void thereAreSevenRegionsWithFourSitesEach() {
        Set<Region> regions = edition.regions();
        assertEquals(7, regions.size());
        for (Region region : regions) {
            assertEquals(region.name(), 4, edition.sitesIn(region).size());
            assertEquals(AustraliaEdition.REGION_BONUS, region.bonus());
        }
    }

    @Test
    public void westernAustraliaIsSpelledCorrectlyAndHasSitesAToD() {
        // The original misspelled it "Wester Australia", so it could never be completed.
        assertEquals("Western Australia", AustraliaEdition.WESTERN_AUSTRALIA.name());
        assertEquals(Set.of("A", "B", "C", "D"), edition.sitesIn(AustraliaEdition.WESTERN_AUSTRALIA));
    }

    @Test
    public void symbolValuesMatchTheRules() {
        // Requirement 10c: Leaves 1, Wildflowers 2, Shells 3, Souvenirs 5.
        assertEquals(List.of(1, 2, 3, 5),
                List.of(Collection.LEAVES.value(), Collection.WILDFLOWERS.value(),
                        Collection.SHELLS.value(), Collection.SOUVENIRS.value()));
        // Requirement 10d: Kangaroos 3, Emus 4, Wombats 5, Koalas 7, Platypuses 9.
        assertEquals(List.of(3, 4, 5, 7, 9),
                List.of(Animal.KANGAROOS.pairValue(), Animal.EMUS.pairValue(), Animal.WOMBATS.pairValue(),
                        Animal.KOALAS.pairValue(), Animal.PLATYPUSES.pairValue()));
    }

    @Test
    public void aGameHasFourRoundsAndHandsOfSeven() {
        assertEquals(4, edition.rounds());
        assertEquals(7, edition.handSize());
    }

    private Card cardWithSite(String site) {
        Card found = edition.cards().stream().filter(c -> c.site().equals(site)).findFirst().orElse(null);
        assertNotNull("no card with site " + site, found);
        return found;
    }

    private static String name(Symbol symbol) {
        return symbol == null ? "" : symbol.displayName();
    }
}
