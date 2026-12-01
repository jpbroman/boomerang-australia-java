package boomerang.network;

import java.io.IOException;

/**
 * A two-way channel for {@link Message}s. The game only depends on this interface,
 * so the transport (today Java object streams over a socket) can be replaced
 * without changing the rest of the program (modifiability).
 */
public interface Connection extends AutoCloseable {

    /**
     * Sends a message.
     *
     * @param message the message to send
     * @throws IOException if the connection is broken
     */
    void send(Message message) throws IOException;

    /**
     * Waits for the next message.
     *
     * @return the received message
     * @throws IOException if the connection is broken or closed
     */
    Message receive() throws IOException;

    /**
     * Signals the end of the game to the other side. Transports that have no
     * end-of-game frame do nothing.
     *
     * @throws IOException if the connection is broken
     */
    default void finish() throws IOException {
        // No explicit finish on the Java object-stream transport.
    }

    /** Closes the connection; never throws. */
    @Override
    void close();
}
