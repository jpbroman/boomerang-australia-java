package boomerang.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Requirement 1: there can be between 2 and 4 players (network players + bots). */
public class LaunchOptionsTest {

    private static LaunchOptions parse(String... args) {
        return LaunchOptions.parse(args);
    }

    @Test
    public void twoHumansIsAValidServer() {
        LaunchOptions options = parse("2", "0");
        assertEquals(new LaunchOptions.ServerOptions(2, 0), options);
    }

    @Test
    public void humansAndBotsAreCountedTogether() {
        LaunchOptions.ServerOptions options = (LaunchOptions.ServerOptions) parse("1", "3");
        assertEquals(4, options.totalPlayers());
    }

    @Test
    public void onlyBotsIsAllowedAndIsNotIncreasedByAHiddenServerPlayer() {
        // The original added a local server player on top, so "0 2" became 3 players and "0 4" became 5.
        assertEquals(2, ((LaunchOptions.ServerOptions) parse("0", "2")).totalPlayers());
        assertEquals(4, ((LaunchOptions.ServerOptions) parse("0", "4")).totalPlayers());
    }

    @Test
    public void fewerThanTwoPlayersIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> parse("1", "0"));
        assertThrows(IllegalArgumentException.class, () -> parse("0", "0"));
    }

    @Test
    public void moreThanFourPlayersIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> parse("3", "2"));
        assertThrows(IllegalArgumentException.class, () -> parse("0", "5"));
    }

    @Test
    public void negativeCountsAreRejectedEvenIfTheTotalLooksValid() {
        // "5 -1" adds up to 4, but is not a valid game.
        assertThrows(IllegalArgumentException.class, () -> parse("5", "-1"));
    }

    @Test
    public void nonNumericCountsAreRejectedWithAClearMessage() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> parse("two", "0"));
        assertTrue(e.getMessage().contains("whole number"));
    }

    @Test
    public void oneArgumentStartsAClient() {
        assertEquals(new LaunchOptions.ClientOptions("127.0.0.1"), parse("127.0.0.1"));
    }

    @Test
    public void theEditionDefaultsToAustralia() {
        LaunchOptions.ServerOptions options = (LaunchOptions.ServerOptions) parse("2", "0");
        assertEquals(LaunchOptions.EditionId.AUSTRALIA, options.edition());
        assertEquals(false, options.alternatePassing());
    }

    @Test
    public void europeAndItsDirectionVariantCanBeSelected() {
        LaunchOptions.ServerOptions options = (LaunchOptions.ServerOptions)
                parse("1", "1", "europe", "--alternate");
        assertEquals(LaunchOptions.EditionId.EUROPE, options.edition());
        assertEquals(true, options.alternatePassing());
    }

    @Test
    public void anUnknownEditionOrOptionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> parse("2", "0", "usa"));
        assertThrows(IllegalArgumentException.class, () -> parse("2", "0", "europe", "--wrong"));
    }

    @Test
    public void wrongNumberOfArgumentsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> parse());
        assertThrows(IllegalArgumentException.class, () -> parse("1", "1", "1"));
        assertThrows(IllegalArgumentException.class, () -> parse("1", "1", "europe", "--alternate", "extra"));
    }
}
