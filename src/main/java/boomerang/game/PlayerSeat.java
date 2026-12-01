package boomerang.game;

import boomerang.model.PlayerState;
import boomerang.player.PlayerController;
import java.util.Objects;

/**
 * A player at the table: the player's data together with whoever makes the
 * player's decisions.
 */
public record PlayerSeat(PlayerState state, PlayerController controller) {

    public PlayerSeat {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(controller, "controller");
    }
}
