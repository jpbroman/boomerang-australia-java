package boomerang.scoring;

import static boomerang.edition.europe.Treasure.ART;
import static boomerang.edition.europe.Treasure.MUSIC;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import boomerang.edition.europe.EuropeEdition;
import boomerang.model.Card;
import boomerang.model.PlayerState;
import boomerang.scoring.ScoreOption;
import java.util.List;
import org.junit.Test;

/** National Treasures are chosen from your own cards but scored from opponents' cards. */
public class NationalTreasuresRuleTest {

    private final NationalTreasuresRule rule = new NationalTreasuresRule();
    private final List<Card> cards = new EuropeEdition().cards();

    @Test
    public void twoPlayersScoreFourPerOpponentIcon() {
        PlayerState p0 = playerWith(0, 'A');
        PlayerState p1 = playerWith(1, 'F', 'N');
        assertEquals(8, points(p0, p0, p1));
    }

    @Test
    public void threePlayersScoreThreePerOpponentIcon() {
        PlayerState p0 = playerWith(0, 'A');
        PlayerState p1 = playerWith(1, 'F');
        PlayerState p2 = playerWith(2, 'N');
        assertEquals(6, points(p0, p0, p1, p2));
    }

    @Test
    public void fourPlayersScoreTwoPerOpponentIcon() {
        PlayerState p0 = playerWith(0, 'A');
        PlayerState p1 = playerWith(1, 'F');
        PlayerState p2 = playerWith(2, 'N');
        PlayerState p3 = playerWith(3, 'Q');
        assertEquals(6, points(p0, p0, p1, p2, p3));
    }

    @Test
    public void yourOwnIconsDoNotCount() {
        PlayerState p0 = playerWith(0, 'A', 'F');
        PlayerState p1 = playerWith(1, 'N');
        assertEquals(4, points(p0, p0, p1));
    }

    @Test
    public void aTreasureMustBeOneOfYourOwnIcons() {
        PlayerState p0 = playerWith(0, 'B'); // Music, not Art
        PlayerState p1 = playerWith(1, 'F'); // Art
        List<ScoreOption> options = rule.options(p0, new RoundContext(0, List.of(p0, p1)));
        assertEquals(1, options.size());
        assertEquals(MUSIC, options.get(0).symbol());
        assertTrue(options.stream().noneMatch(option -> option.symbol() == ART));
    }

    @Test
    public void aTreasureAlreadyScoredThisGameIsNotOffered() {
        PlayerState p0 = playerWith(0, 'A');
        PlayerState p1 = playerWith(1, 'F');
        p0.markChoiceUsed(ART);
        assertTrue(rule.options(p0, new RoundContext(0, List.of(p0, p1))).isEmpty());
    }

    private int points(PlayerState player, PlayerState... allPlayers) {
        List<ScoreOption> options = rule.options(player, new RoundContext(0, List.of(allPlayers)));
        assertEquals(1, options.size());
        assertEquals(ART, options.get(0).symbol());
        return options.get(0).points();
    }

    private PlayerState playerWith(int id, char... sites) {
        PlayerState player = new PlayerState(id, 4);
        for (char site : sites) {
            player.addCatchCard(card(site));
        }
        return player;
    }

    private Card card(char site) {
        return cards.stream()
                .filter(card -> card.site().equals(String.valueOf(site)))
                .findFirst()
                .orElseThrow();
    }
}
