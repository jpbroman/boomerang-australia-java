package boomerang.scoring;

import boomerang.model.PlayerState;
import java.util.List;

/**
 * What a scoring rule may know about the round besides the scored player's own
 * cards. Australia's rules only need the round, but e.g. Europe's National
 * Treasures needs the other players' cards and the number of players.
 *
 * @param round      the round being scored, 0-based
 * @param allPlayers every player in the game, in seating order
 */
public record RoundContext(int round, List<PlayerState> allPlayers) {

    public RoundContext {
        allPlayers = List.copyOf(allPlayers);
    }

    public int playerCount() {
        return allPlayers.size();
    }
}
