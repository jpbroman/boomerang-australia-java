package boomerang.scoring;

import boomerang.model.Card;
import boomerang.model.PlayerState;
import boomerang.model.Region;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Requirement 10b(i-ii): the first player to have visited every site of a region
 * gets the region's bonus. If several players complete it in the same round, they
 * all get it. Sites from earlier rounds count, and so does the whole current draft
 * including the Catch card.
 *
 * <p>The rule is given the edition's cards rather than the Edition itself, so the
 * scoring package does not depend on the edition package (no package cycle).
 */
public final class RegionBonusRule implements BonusRule {

    public static final String CATEGORY = "Region bonus";

    /** Each region and the site letters that belong to it, in card order. */
    private final Map<Region, Set<String>> sitesByRegion = new LinkedHashMap<>();

    public RegionBonusRule(List<Card> cards) {
        Objects.requireNonNull(cards, "cards");
        for (Card card : cards) {
            sitesByRegion.computeIfAbsent(card.region(), r -> new LinkedHashSet<>()).add(card.site());
        }
    }

    @Override
    public String category() {
        return CATEGORY;
    }

    @Override
    public Map<PlayerState, Integer> award(List<PlayerState> players, BonusTracker tracker) {
        Map<PlayerState, Integer> awarded = new LinkedHashMap<>();
        for (Map.Entry<Region, Set<String>> entry : sitesByRegion.entrySet()) {
            Region region = entry.getKey();
            Set<String> regionSites = entry.getValue();
            List<PlayerState> completedNow = new ArrayList<>();
            for (PlayerState player : players) {
                if (!player.completedRegions().contains(region) && sitesVisited(player).containsAll(regionSites)) {
                    completedNow.add(player);
                }
            }
            String key = "region:" + region.name();
            boolean stillAvailable = !tracker.isClaimed(key);
            for (PlayerState player : completedNow) {
                player.markRegionCompleted(region);
                if (stillAvailable) {
                    awarded.merge(player, region.bonus(), Integer::sum);
                }
            }
            if (stillAvailable && !completedNow.isEmpty()) {
                tracker.claim(key);
            }
        }
        return awarded;
    }

    /** Sites from earlier rounds plus every card in the current draft. */
    private static Set<String> sitesVisited(PlayerState player) {
        Set<String> sites = new HashSet<>(player.visitedSites());
        for (Card card : player.draft()) {
            sites.add(card.site());
        }
        return sites;
    }
}
