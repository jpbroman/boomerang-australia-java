package boomerang.game;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Requirements 6 and 9, and the optional rule in requirement 13. */
public class PassingStrategyTest {

    private final PassingStrategy standard = new NextPlayerPassing();
    private final PassingStrategy alternating = new AlternatingPassing();

    @Test
    public void handsArePassedToTheNextPlayerAndTheLastPassesToTheFirst() {
        assertEquals(1, standard.receiver(0, 4, 0, false));
        assertEquals(3, standard.receiver(2, 4, 0, false));
        assertEquals(0, standard.receiver(3, 4, 0, false));
    }

    @Test
    public void theFinalCardGoesToThePreviousPlayerAndTheFirstPassesToTheLast() {
        assertEquals(3, standard.receiver(0, 4, 0, true));
        assertEquals(1, standard.receiver(2, 4, 0, true));
    }

    @Test
    public void withTwoPlayersBothDirectionsReachTheOtherPlayer() {
        assertEquals(1, standard.receiver(0, 2, 0, false));
        assertEquals(1, standard.receiver(0, 2, 0, true));
    }

    @Test
    public void theStandardRuleIsTheSameEveryRound() {
        for (int round = 0; round < 4; round++) {
            assertEquals(1, standard.receiver(0, 4, round, false));
        }
    }

    @Test
    public void requirement13_alternatingPassingReversesEverySecondRound() {
        assertEquals(1, alternating.receiver(0, 4, 0, false)); // round 1: next
        assertEquals(3, alternating.receiver(0, 4, 1, false)); // round 2: previous
        assertEquals(1, alternating.receiver(0, 4, 2, false)); // round 3: next again
        assertEquals(1, alternating.receiver(0, 4, 1, true));  // round 2: final card the other way
    }
}
