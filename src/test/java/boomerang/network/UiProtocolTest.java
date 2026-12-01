package boomerang.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import boomerang.edition.australia.AustraliaEdition;
import boomerang.model.PlayerResult;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.Test;

/** The language-independent v1 protocol served alongside Java serialization. */
public class UiProtocolTest {

    private static PrintStream silentLog() {
        return new PrintStream(new ByteArrayOutputStream());
    }

    @Test
    public void framesUseUtf8ByteLengths() throws Exception {
        String text = "Hej Åäö 🏄";
        byte[] frame = WireFrames.encode('M', text);
        WireFrames.Frame decoded = WireFrames.read(new ByteArrayInputStream(frame));
        assertEquals('M', decoded.kind());
        assertEquals(text, decoded.payload());
        assertEquals(text.getBytes(StandardCharsets.UTF_8).length,
                Integer.parseInt(new String(frame, 0, frame.length - 1, StandardCharsets.US_ASCII)
                        .split("\n")[0].substring(1)));
    }

    @Test
    public void jsonHandlesAnswersAndEscapes() throws Exception {
        Map<String, Object> answer = MiniJson.object("{\"id\":\"p7\",\"value\":\"A\\nB\"}");
        assertEquals("p7", answer.get("id"));
        assertEquals("A\nB", answer.get("value"));
        assertEquals("\"line\\n\\\"quoted\\\"\"", MiniJson.quote("line\n\"quoted\""));
    }

    @Test
    public void helloNeedsVersionOneAndStructuredFlag() {
        assertTrue(FrameConnection.isStructuredHello(
                "{\"v\":1,\"structured\":true,\"ui\":\"desktop\"}"));
        assertFalse(FrameConnection.isStructuredHello(
                "{\"v\":2,\"structured\":true,\"ui\":\"desktop\"}"));
        assertFalse(FrameConnection.isStructuredHello(
                "{\"v\":1,\"structured\":false,\"ui\":\"desktop\"}"));
        assertFalse(FrameConnection.isStructuredHello("not json"));
    }

    @Test(timeout = 30_000)
    public void aStructuredUiClientCanPlayAWholeGame() throws Exception {
        GameServer server = new GameServer(new AustraliaEdition(), 1, 1, new Random(11), silentLog());
        int port = server.bind(0);
        CompletableFuture<List<PlayerResult>> game = CompletableFuture.supplyAsync(() -> {
            try {
                return server.run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        int prompts = 0;
        boolean finished = false;
        try (Socket socket = new Socket("127.0.0.1", port)) {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();
            out.write(WireFrames.encode('H', "{\"v\":1,\"structured\":true,\"ui\":\"test\"}"));
            out.flush();
            while (!finished) {
                WireFrames.Frame frame = WireFrames.read(in);
                assertNotNull(frame);
                switch (frame.kind()) {
                    case 'P' -> {
                        Map<String, Object> prompt = MiniJson.object(frame.payload());
                        String id = (String) prompt.get("id");
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> choices = (List<Map<String, Object>>) prompt.get("choices");
                        assertNotNull(choices);
                        assertFalse(choices.isEmpty());
                        String value = (String) choices.get(0).get("id");
                        out.write(WireFrames.encode('A', "{\"id\":" + MiniJson.quote(id)
                                + ",\"value\":" + MiniJson.quote(value) + "}"));
                        out.flush();
                        prompts++;
                    }
                    case 'F' -> {
                        Map<String, Object> finish = MiniJson.object(frame.payload());
                        assertEquals("finish", finish.get("kind"));
                        finished = true;
                    }
                    case 'M', 'Q' -> {
                        // Informational frames need no answer.
                    }
                    default -> throw new AssertionError("Unexpected frame: " + frame.kind());
                }
            }
        }

        assertTrue(prompts > 0);
        assertEquals(2, game.get(10, TimeUnit.SECONDS).size());
    }
}
