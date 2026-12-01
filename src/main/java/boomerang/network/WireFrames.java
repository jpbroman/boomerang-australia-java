package boomerang.network;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The language-independent UI protocol: {@code <type><utf8-byte-length>\n<payload>}.
 * The same framing is used by the C++, Rust and Python servers and by code-gui.
 */
public final class WireFrames {

    public static final int MAX_PAYLOAD = 65536;
    public static final int HELLO_TIMEOUT_MS = 100;

    private WireFrames() {
    }

    /** One decoded frame. */
    public record Frame(char kind, String payload) {
    }

    /** Encodes a frame; the length counts UTF-8 bytes, not characters. */
    public static byte[] encode(char kind, String payload) throws IOException {
        if (!isFrameType(kind)) {
            throw new IOException("A frame type must be one ASCII letter.");
        }
        byte[] data = payload.getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_PAYLOAD) {
            throw new IOException("Frame payload exceeds " + MAX_PAYLOAD + " bytes.");
        }
        byte[] header = (kind + Integer.toString(data.length) + "\n").getBytes(StandardCharsets.US_ASCII);
        byte[] frame = new byte[header.length + data.length];
        System.arraycopy(header, 0, frame, 0, header.length);
        System.arraycopy(data, 0, frame, header.length, data.length);
        return frame;
    }

    /**
     * Reads one frame, blocking until it is complete.
     *
     * @return the frame, or {@code null} if the stream ended cleanly before a frame started
     */
    public static Frame read(InputStream in) throws IOException {
        byte[] header = new byte[8];
        int size = 0;
        boolean newline = false;
        while (size < header.length) {
            int value = in.read();
            if (value < 0) {
                return null;
            }
            header[size++] = (byte) value;
            if (value == '\n') {
                newline = true;
                break;
            }
        }
        if (!newline || size < 3) {
            throw new IOException("Invalid frame header.");
        }
        String text = new String(header, 0, size - 1, StandardCharsets.US_ASCII);
        char kind = text.charAt(0);
        if (!isFrameType(kind)) {
            throw new IOException("Invalid frame type: " + kind);
        }
        int length;
        try {
            length = Integer.parseInt(text.substring(1));
        } catch (NumberFormatException e) {
            throw new IOException("Invalid frame length: " + text, e);
        }
        if (length < 0 || length > MAX_PAYLOAD) {
            throw new IOException("Frame length out of range: " + length);
        }
        byte[] payload = in.readNBytes(length);
        if (payload.length != length) {
            throw new IOException("Connection closed inside a frame.");
        }
        return new Frame(kind, new String(payload, StandardCharsets.UTF_8));
    }

    private static boolean isFrameType(char kind) {
        return kind >= 'A' && kind <= 'Z';
    }
}
