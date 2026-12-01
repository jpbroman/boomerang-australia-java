package boomerang.edition.australia;

import static boomerang.edition.australia.Activity.BUSHWALKING;
import static boomerang.edition.australia.Activity.INDIGENOUS_CULTURE;
import static boomerang.edition.australia.Activity.SIGHTSEEING;
import static boomerang.edition.australia.Activity.SWIMMING;
import static boomerang.edition.australia.Animal.EMUS;
import static boomerang.edition.australia.Animal.KANGAROOS;
import static boomerang.edition.australia.Animal.KOALAS;
import static boomerang.edition.australia.Animal.PLATYPUSES;
import static boomerang.edition.australia.Animal.WOMBATS;
import static boomerang.edition.australia.Collection.LEAVES;
import static boomerang.edition.australia.Collection.SHELLS;
import static boomerang.edition.australia.Collection.SOUVENIRS;
import static boomerang.edition.australia.Collection.WILDFLOWERS;

import boomerang.edition.Edition;
import boomerang.model.Card;
import boomerang.model.Region;
import boomerang.scoring.ActivityTableRule;
import boomerang.scoring.BonusRule;
import boomerang.scoring.ChoiceScoringRule;
import boomerang.scoring.DoubleUpToSevenRule;
import boomerang.scoring.PairRule;
import boomerang.scoring.RegionBonusRule;
import boomerang.scoring.ScoringRule;
import boomerang.scoring.ThrowCatchDifferenceRule;
import boomerang.scoring.TouristSitesRule;
import java.util.List;

/** Boomerang Australia (requirement 2: the 28 cards). */
public final class AustraliaEdition implements Edition {

    /** Bonus for being (among) the first to complete a region (requirement 10b i). */
    public static final int REGION_BONUS = 3;

    public static final Region WESTERN_AUSTRALIA = new Region("Western Australia", REGION_BONUS);
    public static final Region NORTHERN_TERRITORY = new Region("Northern Territory", REGION_BONUS);
    public static final Region QUEENSLAND = new Region("Queensland", REGION_BONUS);
    public static final Region SOUTH_AUSTRALIA = new Region("South Australia", REGION_BONUS);
    public static final Region NEW_SOUTH_WALES = new Region("New South Wales", REGION_BONUS);
    public static final Region VICTORIA = new Region("Victoria", REGION_BONUS);
    public static final Region TASMANIA = new Region("Tasmania", REGION_BONUS);

    private static final List<Card> CARDS = List.of(
            new Card("The Bungle Bungles", "A", WESTERN_AUSTRALIA, 1, LEAVES, null, INDIGENOUS_CULTURE),
            new Card("The Pinnacles", "B", WESTERN_AUSTRALIA, 1, null, KANGAROOS, SIGHTSEEING),
            new Card("Margaret River", "C", WESTERN_AUSTRALIA, 1, SHELLS, KANGAROOS, null),
            new Card("Kalbarri National Park", "D", WESTERN_AUSTRALIA, 1, WILDFLOWERS, null, BUSHWALKING),
            new Card("Uluru", "E", NORTHERN_TERRITORY, 4, null, EMUS, INDIGENOUS_CULTURE),
            new Card("Kakadu National Park", "F", NORTHERN_TERRITORY, 4, null, WOMBATS, SIGHTSEEING),
            new Card("Nitmiluk National Park", "G", NORTHERN_TERRITORY, 4, SHELLS, PLATYPUSES, null),
            new Card("King's Canyon", "H", NORTHERN_TERRITORY, 4, null, KOALAS, SWIMMING),
            new Card("The Great Barrier Reef", "I", QUEENSLAND, 6, WILDFLOWERS, null, SIGHTSEEING),
            new Card("The Whitsundays", "J", QUEENSLAND, 6, null, KANGAROOS, INDIGENOUS_CULTURE),
            new Card("Daintree Rainforest", "K", QUEENSLAND, 6, SOUVENIRS, null, BUSHWALKING),
            new Card("Surfers Paradise", "L", QUEENSLAND, 6, WILDFLOWERS, null, SWIMMING),
            new Card("Barossa Valley", "M", SOUTH_AUSTRALIA, 3, null, KOALAS, BUSHWALKING),
            new Card("Lake Eyre", "N", SOUTH_AUSTRALIA, 3, null, EMUS, SWIMMING),
            new Card("Kangaroo Island", "O", SOUTH_AUSTRALIA, 3, null, KANGAROOS, BUSHWALKING),
            new Card("Mount Gambier", "P", SOUTH_AUSTRALIA, 3, WILDFLOWERS, null, SIGHTSEEING),
            new Card("Blue Mountains", "Q", NEW_SOUTH_WALES, 5, null, WOMBATS, INDIGENOUS_CULTURE),
            new Card("Sydney Harbour", "R", NEW_SOUTH_WALES, 5, null, EMUS, SIGHTSEEING),
            new Card("Bondi Beach", "S", NEW_SOUTH_WALES, 5, null, WOMBATS, SWIMMING),
            new Card("Hunter Valley", "T", NEW_SOUTH_WALES, 5, null, EMUS, BUSHWALKING),
            new Card("Melbourne", "U", VICTORIA, 2, null, WOMBATS, BUSHWALKING),
            new Card("The MCG", "V", VICTORIA, 2, LEAVES, null, INDIGENOUS_CULTURE),
            new Card("Twelve Apostles", "W", VICTORIA, 2, SHELLS, null, SWIMMING),
            new Card("Royal Exhibition Building", "X", VICTORIA, 2, LEAVES, PLATYPUSES, null),
            new Card("Salamanca Markets", "Y", TASMANIA, 7, LEAVES, EMUS, null),
            new Card("Mount Wellington", "Z", TASMANIA, 7, null, KOALAS, SIGHTSEEING),
            new Card("Port Arthur", "*", TASMANIA, 7, LEAVES, null, INDIGENOUS_CULTURE),
            new Card("Richmond", "-", TASMANIA, 7, null, KANGAROOS, SWIMMING));

    @Override
    public String name() {
        return "Boomerang Australia";
    }

    @Override
    public List<Card> cards() {
        return CARDS;
    }

    /** Requirement 10a-d, in the order they appear on the score sheet. */
    @Override
    public List<ScoringRule> scoringRules() {
        return List.of(
                new ThrowCatchDifferenceRule(),
                new TouristSitesRule(),
                new DoubleUpToSevenRule("Collections"),
                new PairRule("Animals"));
    }

    /** Requirement 10e. */
    @Override
    public List<ChoiceScoringRule> choiceRules() {
        return List.of(new ActivityTableRule("Activities", ActivityTableRule.AUSTRALIA_TABLE));
    }

    /** Requirement 10b(i-ii). */
    @Override
    public List<BonusRule> bonusRules() {
        return List.of(new RegionBonusRule(CARDS));
    }

    /** Requirement 12a: a tie is won by the most Throw and catch points. */
    @Override
    public List<String> tieBreakCategories() {
        return List.of(ThrowCatchDifferenceRule.CATEGORY);
    }
}
