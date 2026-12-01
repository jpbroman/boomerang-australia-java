package boomerang.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.AustraliaEdition;
import boomerang.event.EventBus;
import boomerang.event.GameEvent;
import boomerang.model.Card;
import boomerang.model.PlayerState;
import boomerang.player.ChoicePurpose;
import boomerang.player.PlayerController;
import boomerang.scoring.BonusTracker;
import boomerang.scoring.ScoreOption;
import boomerang.scoring.ThrowCatchDifferenceRule;
import boomerang.testutil.RecordingController;
import boomerang.testutil.RecordingController.Choice;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * One round with four recording players (requirements 4-10). None of these could be
 * tested in the original, where the round loop lived in initGame together with the
 * network code and an uncontrollable shuffle.
 */
public class RoundTest {

    private static final int PLAYERS = 4;

    private final AustraliaEdition edition = new AustraliaEdition();
    private final List<RecordingController> controllers = new ArrayList<>();
    private final List<PlayerSeat> seats = new ArrayList<>();

    @Before
    public void playOneRound() {
        EventBus events = new EventBus();
        for (int id = 0; id < PLAYERS; id++) {
            RecordingController controller = new RecordingController();
            controllers.add(controller);
            seats.add(new PlayerSeat(new PlayerState(id, edition.rounds()), controller));
            events.subscribe(controller);
        }
        new Round(edition, seats, new NextPlayerPassing(), events, new BonusTracker(), new Random(3)).play(0);
    }

    private List<Choice> choicesOf(int player) {
        return controllers.get(player).choices;
    }

    @Test
    public void requirement4_everyPlayerIsDealtSevenDifferentCards() {
        Set<Card> dealt = new HashSet<>();
        for (int p = 0; p < PLAYERS; p++) {
            Choice first = choicesOf(p).get(0);
            assertEquals(ChoicePurpose.THROW, first.purpose());
            assertEquals(7, first.hand().size());
            dealt.addAll(first.hand());
        }
        assertEquals(28, dealt.size());
    }

    @Test
    public void requirement5_throwCardsAreHiddenUntilTheRoundEnds() {
        RecordingController observer = controllers.get(0);
        for (GameEvent.CardsDrafted drafted : observer.eventsOf(GameEvent.CardsDrafted.class)) {
            for (int p = 0; p < PLAYERS; p++) {
                assertFalse("Throw card shown during drafting",
                        drafted.visibleDrafts().get(p).contains(seats.get(p).state().throwCard()));
            }
        }
        List<GameEvent> events = observer.events;
        int revealed = events.indexOf(observer.eventsOf(GameEvent.ThrowCardsRevealed.class).get(0));
        int lastDraft = events.lastIndexOf(observer.eventsOf(GameEvent.CardsDrafted.class).get(4));
        assertTrue("revealed after the drafting", revealed > lastDraft);
        for (int p = 0; p < PLAYERS; p++) {
            assertEquals(choicesOf(p).get(0).chosen(),
                    observer.eventsOf(GameEvent.ThrowCardsRevealed.class).get(0).throwCards().get(p));
        }
    }

    @Test
    public void requirement6_theRemainingCardsArePassedToTheNextPlayer() {
        for (int p = 0; p < PLAYERS; p++) {
            int previous = Math.floorMod(p - 1, PLAYERS);
            for (int k = 1; k < choicesOf(p).size(); k++) {
                Choice before = choicesOf(previous).get(k - 1);
                List<Card> passedOn = new ArrayList<>(before.hand());
                passedOn.remove(before.chosen());
                assertEquals("player " + p + ", choice " + k, passedOn, choicesOf(p).get(k).hand());
            }
        }
    }

    @Test
    public void requirement7_everyDraftedCardIsShownToAllPlayers() {
        List<GameEvent.CardsDrafted> drafted = controllers.get(2).eventsOf(GameEvent.CardsDrafted.class);
        assertEquals(5, drafted.size());
        for (int step = 1; step <= 5; step++) {
            for (int p = 0; p < PLAYERS; p++) {
                assertEquals(step, drafted.get(step - 1).visibleDrafts().get(p).size());
            }
        }
    }

    @Test
    public void requirement8_draftingContinuesUntilOneCardRemains() {
        for (int p = 0; p < PLAYERS; p++) {
            List<Integer> handSizes = choicesOf(p).stream().map(c -> c.hand().size()).toList();
            assertEquals(List.of(7, 6, 5, 4, 3, 2), handSizes);
            assertEquals(7, seats.get(p).state().draft().size());
            assertTrue(seats.get(p).state().hand().isEmpty());
        }
    }

    @Test
    public void requirement9_theFinalCardIsPassedToThePreviousPlayerAsTheCatchCard() {
        for (int p = 0; p < PLAYERS; p++) {
            int next = Math.floorMod(p + 1, PLAYERS); // p is the previous player of next
            Choice lastChoiceOfNext = choicesOf(next).get(5);
            List<Card> leftOver = new ArrayList<>(lastChoiceOfNext.hand());
            leftOver.remove(lastChoiceOfNext.chosen());
            assertEquals(List.of(seats.get(p).state().catchCard()), leftOver);
        }
    }

    @Test
    public void requirement10_everyCategoryIsScoredAndRecorded() {
        GameEvent.RoundScored scored = controllers.get(0).eventsOf(GameEvent.RoundScored.class).get(0);
        assertEquals(PLAYERS, scored.scores().size());
        for (GameEvent.PlayerRoundScore score : scored.scores()) {
            PlayerState player = seats.get(score.playerId()).state();
            assertEquals(List.of("Throw and catch", "Tourist sites", "Collections", "Animals", "Activities",
                    "Region bonus"), List.copyOf(score.points().keySet()));
            int expectedThrowCatch = Math.abs(player.throwCard().number() - player.catchCard().number());
            assertEquals(Integer.valueOf(expectedThrowCatch), score.points().get(ThrowCatchDifferenceRule.CATEGORY));
            assertEquals(score.roundTotal(), player.scoreSheet().roundTotal(0));
            assertEquals(7, player.visitedSites().size()); // sites recorded after scoring
        }
    }

    @Test
    public void aCardThatIsNotInTheHandIsRejected() {
        PlayerController cheater = new PlayerController() {
            @Override
            public Card chooseCard(List<Card> hand, ChoicePurpose purpose) {
                return edition.cards().stream().filter(c -> !hand.contains(c)).findFirst().orElseThrow();
            }

            @Override
            public Optional<ScoreOption> chooseScoreOption(List<ScoreOption> options) {
                return Optional.empty();
            }

            @Override
            public void onEvent(GameEvent event) {
            }
        };
        List<PlayerSeat> table = List.of(new PlayerSeat(new PlayerState(0, 4), cheater),
                new PlayerSeat(new PlayerState(1, 4), new RecordingController()));
        Round round = new Round(edition, table, new NextPlayerPassing(), new EventBus(), new BonusTracker(), new Random(1));
        assertThrows(IllegalStateException.class, () -> round.play(0));
    }
}
