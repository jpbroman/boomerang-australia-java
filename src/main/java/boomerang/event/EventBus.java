package boomerang.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Delivers published events to every subscribed listener, in subscription order
 * (the Subject in the Observer pattern). Delivery is synchronous.
 */
public final class EventBus {

    private final List<GameEventListener> listeners = new ArrayList<>();

    public void subscribe(GameEventListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void publish(GameEvent event) {
        Objects.requireNonNull(event, "event");
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
