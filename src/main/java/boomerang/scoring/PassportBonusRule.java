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
 * Europe's passport bonus: the first players to visit at least one country in
 * every region score 7/3/1 points (1 point only with 3 or 4 players). Several
 * players completing it in the same round share the highest remaining place.
 */
public final class PassportBonusRule implements BonusRule {

    public static final String CATEGORY = "Passport bonus";

    private static final int[] TWO_PLAYER_TIERS = {7, 3};
    private static final int[] THREE_OR_FOUR_PLAYER_TIERS = {7, 3, 1};

    private final Map<Region, Set<String>> sitesByRegion = new LinkedHashMap<>();

    public PassportBonusRule(List<Card> cards) {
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
        List<PlayerState> qualifying = new ArrayList<>();
        for (PlayerState player : players) {
            if (!tracker.isClaimed(doneKey(player)) && hasVisitedOneSitePerRegion(player)) {
                qualifying.add(player);
            }
        }
        if (qualifying.isEmpty()) {
            return Map.of();
        }
        qualifying.forEach(player -> tracker.claim(doneKey(player)));

        int[] tiers = players.size() >= 3 ? THREE_OR_FOUR_PLAYER_TIERS : TWO_PLAYER_TIERS;
        int tier = 0;
        while (tier < tiers.length && tracker.isClaimed(tierKey(tier))) {
            tier++;
        }
        if (tier == tiers.length) {
            return Map.of();
        }
        tracker.claim(tierKey(tier));
        int points = tiers[tier];

        Map<PlayerState, Integer> awarded = new LinkedHashMap<>();
        qualifying.forEach(player -> awarded.put(player, points));
        return awarded;
    }

    /** Sites from earlier rounds plus all cards of the current draft. */
    private static Set<String> sitesVisited(PlayerState player) {
        Set<String> sites = new HashSet<>(player.visitedSites());
        player.draft().forEach(card -> sites.add(card.site()));
        return sites;
    }

    /** One country per region is enough; {@code regions} is a set of region objects. */
    private boolean hasVisitedOneSitePerRegion(PlayerState player) {
        Set<String> sites = sitesVisited(player);
        return sitesByRegion.values().stream()
                .allMatch(regionSites -> regionSites.stream().anyMatch(sites::contains));
    }

    private static String doneKey(PlayerState player) {
        return "passport-done:" + player.id();
    }

    private static String tierKey(int tier) {
        return "passport-tier:" + tier;
    }
}
