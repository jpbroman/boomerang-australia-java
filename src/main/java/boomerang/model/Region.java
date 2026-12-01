package boomerang.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * A region of tourist sites. Created once per edition, so that cards refer to the
 * same object and a misspelled region name cannot occur.
 *
 * @param name  the region's name, e.g. "Western Australia"
 * @param bonus points for being (among) the first to visit all its sites
 */
public record Region(String name, int bonus) implements Serializable {

    public Region {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("A region needs a name.");
        }
        if (bonus < 0) {
            throw new IllegalArgumentException("A region bonus cannot be negative: " + bonus);
        }
    }

    @Override
    public String toString() {
        return name;
    }
}
