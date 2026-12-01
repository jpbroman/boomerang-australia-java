package boomerang.game;

import boomerang.edition.Edition;
import boomerang.event.EventBus;
import boomerang.event.GameEvent;
import boomerang.model.PlayerResult;
import boomerang.model.PlayerState;
import boomerang.scoring.BonusTracker;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * A whole game: the edition's number of rounds, then the ranking (requirements 11
 * and 12). Every dependency is passed in, so a test can run a complete game in
 * memory with bots, a fixed random seed and recording listeners.
 */
public final class Game {

    private final Edition edition;
    private final List<PlayerSeat> seats;
    private final PassingStrategy passing;
    private final EventBus events;
    private final Random random;

    public Game(Edition edition, List<PlayerSeat> seats, PassingStrategy passing, EventBus events, Random random) {
        this.edition = Objects.requireNonNull(edition, "edition");
        this.seats = List.copyOf(seats);
        this.passing = Objects.requireNonNull(passing, "passing");
        this.events = Objects.requireNonNull(events, "events");
        this.random = Objects.requireNonNull(random, "random");
        // Requirement 1: there can be between 2 and 4 players.
        if (this.seats.size() < edition.minPlayers() || this.seats.size() > edition.maxPlayers()) {
            throw new IllegalArgumentException(edition.name() + " is for " + edition.minPlayers() + "-"
                    + edition.maxPlayers() + " players, but " + this.seats.size() + " were given.");
        }
        for (PlayerSeat seat : this.seats) {
            events.subscribe(seat.controller());
        }
    }

    /** Plays every round and returns the players ordered by rank. */
    public List<PlayerResult> play() {
        events.publish(new GameEvent.GameStarted(edition.name(), seats.size(), edition.rounds()));
        BonusTracker bonusTracker = new BonusTracker();
        Round round = new Round(edition, seats, passing, events, bonusTracker, random);
        for (int r = 0; r < edition.rounds(); r++) {
            round.play(r);
        }
        List<PlayerState> players = seats.stream().map(PlayerSeat::state).toList();
        List<PlayerResult> ranking = new WinnerDecider(edition.tieBreakCategories()).rank(players);
        events.publish(new GameEvent.GameOver(ranking));
        return ranking;
    }
}
