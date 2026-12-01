package boomerang.scoring;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import boomerang.edition.europe.EuropeEdition;
import boomerang.model.Card;
import boomerang.model.PlayerState;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** Europe's 7/3/1 passport bonus, including same-round ties. */
public class PassportBonusRuleTest {

    private static final char[] ONE_SITE_PER_REGION = {'A', 'E', 'I', 'M', 'Q', 'U', 'Y'};

    private final List<Card> cards = new EuropeEdition().cards();
    private final PassportBonusRule rule = new PassportBonusRule(cards);
    private final BonusTracker tracker = new BonusTracker();

    @Test
    public void playersCompletingInTheSameRoundShareTheTopBonus() {
        PlayerState p0 = new PlayerState(0, 4);
        PlayerState p1 = new PlayerState(1, 4);
        PlayerState p2 = new PlayerState(2, 4);
        List<PlayerState> players = List.of(p0, p1, p2);
        qualify(p0, p1, p2);

        Map<PlayerState, Integer> awarded = rule.award(players, tracker);
        assertEquals(3, awarded.size());
        awarded.values().forEach(points -> assertEquals(7, points.intValue()));
    }

    @Test
    public void laterPlayersReceiveThreeThenOnePoint() {
        PlayerState p0 = new PlayerState(0, 4);
        PlayerState p1 = new PlayerState(1, 4);
        PlayerState p2 = new PlayerState(2, 4);
        List<PlayerState> players = List.of(p0, p1, p2);

        qualify(p0);
        assertEquals(7, rule.award(players, tracker).get(p0).intValue());
        qualify(p1);
        assertEquals(3, rule.award(players, tracker).get(p1).intValue());
        qualify(p2);
        assertEquals(1, rule.award(players, tracker).get(p2).intValue());
    }

    @Test
    public void aTwoPlayerGameHasNoThirdBonus() {
        PlayerState p0 = new PlayerState(0, 4);
        PlayerState p1 = new PlayerState(1, 4);
        List<PlayerState> players = List.of(p0, p1);

        qualify(p0, p1);
        Map<PlayerState, Integer> awarded = rule.award(players, tracker);
        assertEquals(7, awarded.get(p0).intValue());
        assertEquals(7, awarded.get(p1).intValue());
        assertTrue(rule.award(players, tracker).isEmpty());
    }

    @Test
    public void aPlayerCannotScoreThePassportBonusTwice() {
        PlayerState p0 = new PlayerState(0, 4);
        PlayerState p1 = new PlayerState(1, 4);
        List<PlayerState> players = List.of(p0, p1);

        qualify(p0);
        assertEquals(7, rule.award(players, tracker).get(p0).intValue());
        qualify(p0);
        assertTrue(rule.award(players, tracker).isEmpty());
    }

    @Test
    public void visitingOneSitePerRegionIsEnough() {
        PlayerState p0 = new PlayerState(0, 4);
        qualify(p0);
        assertEquals(7, rule.award(List.of(p0, new PlayerState(1, 4)), tracker).get(p0).intValue());
    }

    private void qualify(PlayerState... players) {
        for (PlayerState player : players) {
            player.clearRoundCards();
            for (char site : ONE_SITE_PER_REGION) {
                player.addCatchCard(card(site));
            }
        }
    }

    private Card card(char site) {
        return cards.stream()
                .filter(card -> card.site().equals(String.valueOf(site)))
                .findFirst()
                .orElseThrow();
    }
}
