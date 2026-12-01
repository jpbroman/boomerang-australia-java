package boomerang.scoring;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Remembers which game-wide bonuses have been claimed, e.g. which regions some
 * player has already completed first. Lives for the whole game.
 */
public final class BonusTracker {

    private final Set<String> claimed = new HashSet<>();

    public boolean isClaimed(String key) {
        return claimed.contains(key);
    }

    public void claim(String key) {
        claimed.add(Objects.requireNonNull(key, "key"));
    }
}
