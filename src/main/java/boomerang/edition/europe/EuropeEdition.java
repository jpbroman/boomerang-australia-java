package boomerang.edition.europe;

import static boomerang.edition.europe.Cuisine.BEER;
import static boomerang.edition.europe.Cuisine.CHEESE;
import static boomerang.edition.europe.Cuisine.SPIRITS;
import static boomerang.edition.europe.Cuisine.WINE;
import static boomerang.edition.europe.Transport.BICYCLE;
import static boomerang.edition.europe.Transport.BOAT;
import static boomerang.edition.europe.Transport.CAR;
import static boomerang.edition.europe.Transport.PLANE;
import static boomerang.edition.europe.Transport.TRAIN;
import static boomerang.edition.europe.Treasure.ARCHITECTURE;
import static boomerang.edition.europe.Treasure.ART;
import static boomerang.edition.europe.Treasure.MUSIC;
import static boomerang.edition.europe.Treasure.NATURAL_WONDERS;

import boomerang.edition.Edition;
import boomerang.model.Card;
import boomerang.model.Region;
import boomerang.scoring.BonusRule;
import boomerang.scoring.ChoiceScoringRule;
import boomerang.scoring.HalveAboveSevenRule;
import boomerang.scoring.NationalTreasuresRule;
import boomerang.scoring.PairRule;
import boomerang.scoring.PassportBonusRule;
import boomerang.scoring.RegionBonusRule;
import boomerang.scoring.ScoringRule;
import boomerang.scoring.ThrowCatchDifferenceRule;
import boomerang.scoring.TouristSitesRule;
import java.util.List;

/**
 * Boomerang Europe from the rulebook. The deck has the same 28 unique site
 * letters and seven four-site regions as Australia; the throw numbers and the
 * Benelux group M-P follow the printed score sheet.
 */
public final class EuropeEdition implements Edition {

    public static final Region BRITISH_ISLES = new Region("British Isles", 2);
    public static final Region FRANCE = new Region("France", 4);
    public static final Region ITALY = new Region("Italy", 5);
    public static final Region BENELUX = new Region("Benelux", 3);
    public static final Region GERMANY = new Region("Germany", 4);
    public static final Region SCANDINAVIA = new Region("Scandinavia", 5);
    public static final Region IBERIA = new Region("Iberia", 2);

    private static final List<Card> CARDS = List.of(
            new Card("Eire", "A", BRITISH_ISLES, 1, BEER, CAR, ART),
            new Card("United Kingdom", "B", BRITISH_ISLES, 1, CHEESE, TRAIN, MUSIC),
            new Card("Scotland", "C", BRITISH_ISLES, 1, WINE, BICYCLE, ARCHITECTURE),
            new Card("Wales", "D", BRITISH_ISLES, 1, SPIRITS, BOAT, NATURAL_WONDERS),

            new Card("France", "E", FRANCE, 4, CHEESE, BOAT, MUSIC),
            new Card("Monaco", "F", FRANCE, 4, WINE, PLANE, ART),
            new Card("Andorra", "G", FRANCE, 4, BEER, CAR, ARCHITECTURE),
            new Card("Switzerland", "H", FRANCE, 4, SPIRITS, TRAIN, NATURAL_WONDERS),

            new Card("Italy", "I", ITALY, 6, WINE, TRAIN, ART),
            new Card("Vatican City", "J", ITALY, 6, BEER, BICYCLE, MUSIC),
            new Card("San Marino", "K", ITALY, 6, CHEESE, BOAT, ARCHITECTURE),
            new Card("Malta", "L", ITALY, 6, SPIRITS, PLANE, NATURAL_WONDERS),

            new Card("Luxembourg", "M", BENELUX, 3, BEER, BICYCLE, MUSIC),
            new Card("Belgium", "N", BENELUX, 3, CHEESE, CAR, ART),
            new Card("Netherlands", "O", BENELUX, 3, WINE, BOAT, ARCHITECTURE),
            new Card("Brussels", "P", BENELUX, 3, SPIRITS, TRAIN, NATURAL_WONDERS),

            new Card("Germany", "Q", GERMANY, 5, CHEESE, PLANE, ART),
            new Card("Austria", "R", GERMANY, 5, BEER, CAR, MUSIC),
            new Card("Czech Republic", "S", GERMANY, 5, WINE, TRAIN, ARCHITECTURE),
            new Card("Slovakia", "T", GERMANY, 5, SPIRITS, BICYCLE, NATURAL_WONDERS),

            new Card("Denmark", "U", SCANDINAVIA, 2, BEER, BOAT, MUSIC),
            new Card("Norway", "V", SCANDINAVIA, 2, CHEESE, TRAIN, ART),
            new Card("Sweden", "W", SCANDINAVIA, 2, WINE, PLANE, ARCHITECTURE),
            new Card("Finland", "X", SCANDINAVIA, 2, SPIRITS, CAR, NATURAL_WONDERS),

            new Card("Spain", "Y", IBERIA, 7, WINE, BICYCLE, ART),
            new Card("Portugal", "Z", IBERIA, 7, BEER, BOAT, MUSIC),
            new Card("Gibraltar", "*", IBERIA, 7, CHEESE, PLANE, ARCHITECTURE),
            new Card("Madeira", "-", IBERIA, 7, SPIRITS, TRAIN, NATURAL_WONDERS));

    @Override
    public String name() {
        return "Boomerang Europe";
    }

    @Override
    public List<Card> cards() {
        return CARDS;
    }

    @Override
    public List<ScoringRule> scoringRules() {
        return List.of(
                new ThrowCatchDifferenceRule(),
                new TouristSitesRule(),
                new HalveAboveSevenRule(),
                new PairRule("Transport"));
    }

    @Override
    public List<ChoiceScoringRule> choiceRules() {
        return List.of(new NationalTreasuresRule());
    }

    @Override
    public List<BonusRule> bonusRules() {
        return List.of(new RegionBonusRule(CARDS), new PassportBonusRule(CARDS));
    }

    /** The rulebook breaks ties on the passport bonus before Throw and catch. */
    @Override
    public List<String> tieBreakCategories() {
        return List.of(PassportBonusRule.CATEGORY, ThrowCatchDifferenceRule.CATEGORY);
    }
}
