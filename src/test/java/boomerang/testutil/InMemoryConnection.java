package boomerang.testutil;

import boomerang.network.Connection;
import boomerang.network.Message;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Two connected {@link Connection}s in memory, for testing the protocol without
 * sockets. Every message is serialized and deserialized on the way, so a message
 * that could not be sent over a real socket fails here too.
 */
public final class InMemoryConnection implements Connection {

    private static final Object CLOSED = new Object();
    private static final long TIMEOUT_SECONDS = 5;

    private final BlockingQueue<Object> incoming;
    private final BlockingQueue<Object> outgoing;
    private volatile boolean closed;

    private InMemoryConnection(BlockingQueue<Object> incoming, BlockingQueue<Object> outgoing) {
        this.incoming = incoming;
        this.outgoing = outgoing;
    }

    /** Creates two ends that are connected to each other. */
    public static InMemoryConnection[] pair() {
        BlockingQueue<Object> aToB = new LinkedBlockingQueue<>();
        BlockingQueue<Object> bToA = new LinkedBlockingQueue<>();
        return new InMemoryConnection[] {new InMemoryConnection(bToA, aToB), new InMemoryConnection(aToB, bToA)};
    }

    @Override
    public void send(Message message) throws IOException {
        if (closed) {
            throw new IOException("Connection is closed");
        }
        outgoing.add(roundTrip(message));
    }

    @Override
    public Message receive() throws IOException {
        if (closed) {
            throw new IOException("Connection is closed");
        }
        try {
            Object item = incoming.poll(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (item == null) {
                throw new IOException("Timed out waiting for a message");
            }
            if (item == CLOSED) {
                incoming.add(CLOSED); // keep reporting the closed connection
                throw new IOException("The other side closed the connection");
            }
            return (Message) item;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted", e);
        }
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            outgoing.add(CLOSED);
        }
    }

    private static Message roundTrip(Message message) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(message);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (Message) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException(e);
        }
    }
}
