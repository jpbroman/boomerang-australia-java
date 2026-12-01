package boomerang.game;

import static org.junit.Assert.assertEquals;

import boomerang.edition.europe.EuropeEdition;
import boomerang.event.EventBus;
import boomerang.model.Card;
import boomerang.model.PlayerState;
import boomerang.scoring.BonusTracker;
import boomerang.testutil.RecordingController;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

/** With fewer than four players, cards left over in a round are dealt first next round. */
public class DealCarryOverTest {

    @Test
    public void twoPlayerGameCarriesTheFourteenUndealtCardsForward() {
        EuropeEdition edition = new EuropeEdition();
        EventBus events = new EventBus();
        List<PlayerSeat> seats = new ArrayList<>();
        for (int id = 0; id < 2; id++) {
            RecordingController controller = new RecordingController();
            seats.add(new PlayerSeat(new PlayerState(id, edition.rounds()), controller));
            events.subscribe(controller);
        }
        Round round = new Round(edition, seats, new NextPlayerPassing(), events,
                new BonusTracker(), new Random(42));

        round.play(0);
        assertEquals(14, draftedCards(seats).size());
        Set<Card> unused = new HashSet<>(edition.cards());
        unused.removeAll(draftedCards(seats));
        assertEquals(14, unused.size());

        round.play(1);
        assertEquals(unused, draftedCards(seats));
    }

    private static Set<Card> draftedCards(List<PlayerSeat> seats) {
        Set<Card> drafted = new HashSet<>();
        for (PlayerSeat seat : seats) {
            drafted.addAll(seat.state().draft());
        }
        return drafted;
    }
}
