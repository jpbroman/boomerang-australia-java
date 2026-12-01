package boomerang.network;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;

/**
 * Chooses the wire protocol of an accepted socket. Java clients announce
 * themselves with the Java serialization stream header ({@code AC ED}); any
 * other client is treated as a UI-protocol client, which may optionally send a
 * v1 hello frame.
 */
public final class Connections {

    private Connections() {
    }

    public static Connection accept(Socket socket) throws IOException {
        BufferedInputStream input = new BufferedInputStream(socket.getInputStream());
        input.mark(8);
        byte[] prefix = new byte[2];
        int count = 0;
        socket.setSoTimeout(WireFrames.HELLO_TIMEOUT_MS);
        try {
            while (count < prefix.length) {
                int value = input.read();
                if (value < 0) {
                    break;
                }
                prefix[count++] = (byte) value;
            }
        } catch (SocketTimeoutException ignored) {
            // A UI client may wait for the server to speak first.
        } finally {
            socket.setSoTimeout(0);
            input.reset();
        }
        boolean javaSerialization = count == 2
                && (prefix[0] & 0xFF) == 0xAC && (prefix[1] & 0xFF) == 0xED;
        return javaSerialization
                ? new SocketConnection(socket, input)
                : FrameConnection.create(socket, input);
    }
}
