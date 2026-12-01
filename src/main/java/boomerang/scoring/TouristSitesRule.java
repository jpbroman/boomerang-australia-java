package boomerang.scoring;

import boomerang.model.PlayerState;

/** Requirement 10b: one point per site not visited in an earlier round. */
public final class TouristSitesRule implements ScoringRule {

    public static final String CATEGORY = "Tourist sites";

    @Override
    public String category() {
        return CATEGORY;
    }

    @Override
    public int score(PlayerState player, RoundContext context) {
        return player.newSitesInDraft().size();
    }
}
