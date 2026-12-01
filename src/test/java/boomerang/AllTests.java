package boomerang;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/**
 * Runs every unit test. Add new test classes to the list below.
 * Run with test.sh (macOS/Linux) or test.bat (Windows); see README.md.
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
        boomerang.app.LaunchOptionsTest.class,
        boomerang.edition.australia.AustraliaEditionTest.class,
        boomerang.edition.europe.EuropeEditionTest.class,
        boomerang.model.DeckTest.class,
        boomerang.model.PlayerStateTest.class,
        boomerang.model.ScoreSheetTest.class,
        boomerang.scoring.ScoringRulesTest.class,
        boomerang.scoring.ActivityTableRuleTest.class,
        boomerang.scoring.RegionBonusRuleTest.class,
        boomerang.scoring.HalveAboveSevenRuleTest.class,
        boomerang.scoring.NationalTreasuresRuleTest.class,
        boomerang.scoring.PassportBonusRuleTest.class,
        boomerang.game.PassingStrategyTest.class,
        boomerang.game.WinnerDeciderTest.class,
        boomerang.game.RoundTest.class,
        boomerang.game.DealCarryOverTest.class,
        boomerang.game.GameTest.class,
        boomerang.ui.ConsoleViewTest.class,
        boomerang.network.RemotePlayerControllerTest.class,
        boomerang.network.GameClientTest.class,
        boomerang.network.NetworkGameTest.class,
        boomerang.network.UiProtocolTest.class,
})
public class AllTests {
}
