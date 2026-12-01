package boomerang.event;

/** Receives game events (Observer pattern). */
public interface GameEventListener {

    void onEvent(GameEvent event);
}
