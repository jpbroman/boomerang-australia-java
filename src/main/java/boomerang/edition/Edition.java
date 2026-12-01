package boomerang.edition;

import boomerang.model.Card;
import boomerang.model.Region;
import boomerang.scoring.BonusRule;
import boomerang.scoring.ChoiceScoringRule;
import boomerang.scoring.ScoringRule;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Everything that differs between Boomerang editions (Abstract Factory: an edition
 * provides a matching family of cards, regions and scoring rules).
 * Adding Boomerang Europe or USA (requirement 14) means adding a new implementation,
 * without changing the game core.
 */
public interface Edition {

    /**
     * The edition's name.
     *
     * @return e.g. "Boomerang Australia"
     */
    String name();

    /**
     * All cards of the edition, in a fixed order (the deck shuffles them).
     *
     * @return an unmodifiable list of the cards
     */
    List<Card> cards();

    /**
     * Rules scored for every player each round.
     *
     * @return the rules, in score sheet order
     */
    List<ScoringRule> scoringRules();

    /**
     * Optional rules where the player chooses what to score (e.g. Activities).
     *
     * @return the choice rules; empty if the edition has none
     */
    List<ChoiceScoringRule> choiceRules();

    /**
     * Game-wide "first to ..." bonuses (e.g. region bonus).
     *
     * @return the bonus rules; empty if the edition has none
     */
    List<BonusRule> bonusRules();

    /**
     * Score sheet categories used to break a tie on the grand total, in order
     * (requirement 12a: Australia uses Throw and catch; Europe and USA first use
     * their passport / west-east bonus).
     *
     * @return the category names, most important first
     */
    List<String> tieBreakCategories();

    /**
     * Fewest players allowed (requirement 1).
     *
     * @return 2 unless an edition says otherwise
     */
    default int minPlayers() {
        return 2;
    }

    /**
     * Most players allowed (requirement 1).
     *
     * @return 4 unless an edition says otherwise
     */
    default int maxPlayers() {
        return 4;
    }

    /**
     * Number of rounds in a game (requirement 12).
     *
     * @return 4 unless an edition says otherwise
     */
    default int rounds() {
        return 4;
    }

    /**
     * Cards dealt to each player per round (requirement 4).
     *
     * @return 7 unless an edition says otherwise
     */
    default int handSize() {
        return 7;
    }

    /**
     * The regions, derived from the cards so that no separate list can get out of sync.
     *
     * @return the regions, in card order
     */
    default Set<Region> regions() {
        return cards().stream().map(Card::region).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * The site letters that belong to a region.
     *
     * @param region a region of this edition
     * @return the site letters, in card order
     */
    default Set<String> sitesIn(Region region) {
        return cards().stream()
                .filter(card -> card.region().equals(region))
                .map(Card::site)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
