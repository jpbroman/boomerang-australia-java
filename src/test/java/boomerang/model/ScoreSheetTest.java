package boomerang.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.List;
import org.junit.Test;

/** Requirement 12: the total includes every category, including tourist sites. */
public class ScoreSheetTest {

    @Test
    public void totalsAreSummedPerCategoryAndOverall() {
        ScoreSheet sheet = new ScoreSheet(4);
        sheet.record(0, "Throw and catch", 3);
        sheet.record(1, "Throw and catch", 2);
        sheet.record(0, "Tourist sites", 7);
        sheet.record(3, "Tourist sites", 4);
        assertEquals(5, sheet.total("Throw and catch"));
        assertEquals(11, sheet.total("Tourist sites"));
        assertEquals(16, sheet.total());
        assertEquals(10, sheet.roundTotal(0));
    }

    @Test
    public void unrecordedValuesAreZero() {
        ScoreSheet sheet = new ScoreSheet(4);
        assertEquals(0, sheet.get(2, "Animals"));
        assertEquals(0, sheet.total("Animals"));
    }

    @Test
    public void categoriesKeepTheirOrder() {
        ScoreSheet sheet = new ScoreSheet(4);
        sheet.record(0, "B", 1);
        sheet.record(0, "A", 1);
        assertEquals(List.of("B", "A"), List.copyOf(sheet.categories()));
    }

    @Test
    public void roundsOutsideTheGameAreRejected() {
        ScoreSheet sheet = new ScoreSheet(4);
        assertThrows(IllegalArgumentException.class, () -> sheet.record(4, "Animals", 1));
    }
}
