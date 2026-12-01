package boomerang.network;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/** A {@link Connection} that sends serialized messages over a TCP socket. */
public final class SocketConnection implements Connection {

    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;

    public SocketConnection(Socket socket) throws IOException {
        this(socket, new BufferedInputStream(socket.getInputStream()));
    }

    /** Used when the protocol detector has already buffered the input stream. */
    SocketConnection(Socket socket, InputStream input) throws IOException {
        this.socket = socket;
        // The output stream must be created and flushed first: creating an
        // ObjectInputStream blocks until the other side's stream header arrives.
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(input);
    }

    @Override
    public synchronized void send(Message message) throws IOException {
        out.writeObject(message);
        out.flush();
        out.reset(); // do not let the stream cache objects between messages
    }

    @Override
    public Message receive() throws IOException {
        try {
            Object received = in.readObject();
            if (received instanceof Message message) {
                return message;
            }
            throw new IOException("Unexpected object received: " + received);
        } catch (ClassNotFoundException e) {
            throw new IOException("Unknown message type received", e);
        }
    }

    @Override
    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
            // Closing a broken socket cannot be handled in any useful way.
        }
    }
}
