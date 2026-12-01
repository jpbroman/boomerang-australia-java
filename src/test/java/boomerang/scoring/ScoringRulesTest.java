package boomerang.scoring;

import static boomerang.testutil.TestCards.playerWithDraft;
import static org.junit.Assert.assertEquals;

import boomerang.model.PlayerState;
import java.util.List;
import org.junit.Test;

/**
 * Requirements 10a-10d. The tests marked "Question 1" failed on the original code
 * and pass on the refactored code.
 */
public class ScoringRulesTest {

    private static final RoundContext ROUND_1 = new RoundContext(0, List.of());

    private static int score(ScoringRule rule, PlayerState player) {
        return rule.score(player, ROUND_1);
    }

    // ----- 10a Throw and catch -----

    @Test
    public void throwAndCatchIsTheDifferenceBetweenTheNumbers() {
        // Throw E (4), Catch Z (7): |4 - 7| = 3
        assertEquals(3, score(new ThrowCatchDifferenceRule(), playerWithDraft("E", "A", "B", "C", "D", "F", "Z")));
    }

    @Test
    public void throwAndCatchIsNeverNegative() {
        // Throw Z (7), Catch A (1): |7 - 1| = 6
        assertEquals(6, score(new ThrowCatchDifferenceRule(), playerWithDraft("Z", "B", "C", "D", "E", "F", "A")));
    }

    // ----- 10b Tourist sites -----

    @Test
    public void everyNewSiteGivesOnePoint() {
        assertEquals(7, score(new TouristSitesRule(), playerWithDraft("A", "B", "C", "D", "E", "F", "G")));
    }

    // ----- 10c Collections -----

    @Test
    public void question1_collectionsAboveSevenScoreTheSumOfTheValues() {
        // Leaves 1 + Wildflowers 2 + Shells 3 + Souvenirs 5 = 11 > 7 -> 11. The original gave 8.
        assertEquals(11, score(new DoubleUpToSevenRule("Collections"), playerWithDraft("A", "D", "C", "K", "B", "E", "F")));
    }

    @Test
    public void collectionsUpToSevenAreDoubled() {
        // Shells 3 + Leaves 1 + Wildflowers 2 = 6 -> 12. The original gave 6 (each type doubled separately).
        assertEquals(12, score(new DoubleUpToSevenRule("Collections"), playerWithDraft("C", "A", "D", "B", "E", "F", "H")));
    }

    @Test
    public void collectionsOfExactlySevenAreDoubledAndEightIsNot() {
        // Shells 3 + Shells 3 + Leaves 1 = 7 -> 14
        assertEquals(14, score(new DoubleUpToSevenRule("Collections"), playerWithDraft("C", "G", "A", "B", "E", "F", "H")));
        // Shells 3 + Souvenirs 5 = 8 -> 8
        assertEquals(8, score(new DoubleUpToSevenRule("Collections"), playerWithDraft("C", "K", "B", "E", "F", "H", "M")));
    }

    @Test
    public void noCollectionsScoresZero() {
        assertEquals(0, score(new DoubleUpToSevenRule("Collections"), playerWithDraft("B", "E", "F", "H", "J", "M", "N")));
    }

    // ----- 10d Animals -----

    @Test
    public void question1_fourOfAKindIsTwoPairs() {
        // Kangaroos B, C, J, O = 2 pairs x 3 = 6. The original gave 0.
        assertEquals(6, score(new PairRule("Animals"), playerWithDraft("B", "C", "J", "O", "E", "F", "A")));
    }

    @Test
    public void question1_threeOfAKindIsOnePair() {
        // Kangaroos B, C, J = 1 pair x 3 = 3. The original gave 0.
        assertEquals(3, score(new PairRule("Animals"), playerWithDraft("B", "C", "J", "E", "F", "A", "D")));
    }

    @Test
    public void differentPairsAreAdded() {
        // Emus E, N (4) + Koalas H, M (7) = 11
        assertEquals(11, score(new PairRule("Animals"), playerWithDraft("E", "N", "H", "M", "A", "D", "B")));
    }

    @Test
    public void aSingleAnimalScoresNothing() {
        assertEquals(0, score(new PairRule("Animals"), playerWithDraft("B", "E", "F", "H", "G", "A", "D")));
    }
}
