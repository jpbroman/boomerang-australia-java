package boomerang.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.AustraliaEdition;
import boomerang.event.EventBus;
import boomerang.event.GameEvent;
import boomerang.model.ChoiceSymbol;
import boomerang.model.PlayerResult;
import boomerang.model.PlayerState;
import boomerang.player.BotController;
import boomerang.scoring.ScoreOption;
import boomerang.scoring.TouristSitesRule;
import boomerang.testutil.RecordingController;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

/** Whole games in memory (requirements 1, 10b, 10e(ii), 11 and 12). */
public class GameTest {

    private final AustraliaEdition edition = new AustraliaEdition();

    private record Played(List<PlayerResult> ranking, List<PlayerSeat> seats, List<RecordingController> controllers) {
    }

    private Played play(int players, long seed) {
        List<PlayerSeat> seats = new ArrayList<>();
        List<RecordingController> controllers = new ArrayList<>();
        for (int id = 0; id < players; id++) {
            RecordingController controller = new RecordingController();
            controllers.add(controller);
            seats.add(new PlayerSeat(new PlayerState(id, edition.rounds()), controller));
        }
        List<PlayerResult> ranking = new Game(edition, seats, new NextPlayerPassing(), new EventBus(),
                new Random(seed)).play();
        return new Played(ranking, seats, controllers);
    }

    @Test
    public void requirement11_fourRoundsAreDealtAndPlayed() {
        Played game = play(4, 1);
        RecordingController observer = game.controllers().get(0);
        assertEquals(4, observer.eventsOf(GameEvent.RoundStarted.class).size());
        assertEquals(4, observer.eventsOf(GameEvent.RoundScored.class).size());
        for (GameEvent.RoundScored round : observer.eventsOf(GameEvent.RoundScored.class)) {
            round.scores().forEach(score -> assertEquals(7, score.draft().size()));
        }
        assertEquals(4 * 6, game.controllers().get(1).choices.size()); // 6 choices per round
    }

    @Test
    public void requirement12_theGameEndsWithARankingOfAllPlayers() {
        Played game = play(3, 2);
        assertEquals(3, game.ranking().size());
        assertEquals(1, game.ranking().get(0).rank());
        for (PlayerResult result : game.ranking()) {
            PlayerState player = game.seats().get(result.playerId()).state();
            assertEquals(player.scoreSheet().total(), result.total());
        }
        List<GameEvent> events = game.controllers().get(0).events;
        assertTrue(events.get(events.size() - 1) instanceof GameEvent.GameOver);
    }

    @Test
    public void requirement10b_aSiteOnlyScoresTheFirstTimeItIsVisited() {
        Played game = play(4, 5);
        for (PlayerSeat seat : game.seats()) {
            PlayerState player = seat.state();
            assertEquals(player.visitedSites().size(), player.scoreSheet().total(TouristSitesRule.CATEGORY));
        }
    }

    @Test
    public void requirement10e_eachActivityIsScoredAtMostOncePerGame() {
        Played game = play(4, 7);
        for (RecordingController controller : game.controllers()) {
            Set<ChoiceSymbol> scored = new HashSet<>();
            for (List<ScoreOption> offered : controller.offeredOptions) {
                ScoreOption chosen = offered.stream().max((a, b) -> Integer.compare(a.points(), b.points())).get();
                assertTrue(chosen.symbol() + " offered again", scored.add(chosen.symbol()));
            }
        }
    }

    @Test
    public void requirement1_fewerThanTwoOrMoreThanFourPlayersIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> play(1, 1));
        assertThrows(IllegalArgumentException.class, () -> play(5, 1));
    }

    @Test
    public void twoPlayersCanPlayAFullGame() {
        assertEquals(2, play(2, 3).ranking().size());
    }

    @Test
    public void theSameSeedGivesTheSameGame() {
        assertEquals(play(4, 9).ranking(), play(4, 9).ranking());
    }

    @Test
    public void botsCanPlayAWholeGame() {
        List<PlayerSeat> seats = new ArrayList<>();
        for (int id = 0; id < 4; id++) {
            seats.add(new PlayerSeat(new PlayerState(id, edition.rounds()), new BotController(new Random(id))));
        }
        List<PlayerResult> ranking = new Game(edition, seats, new NextPlayerPassing(), new EventBus(), new Random(11)).play();
        assertEquals(4, ranking.size());
        assertTrue(ranking.get(0).total() >= ranking.get(3).total());
    }
}
