package boomerang.network;

import boomerang.model.Card;
import boomerang.model.Symbol;
import boomerang.network.Message.CardChosen;
import boomerang.network.Message.ChooseCardRequest;
import boomerang.network.Message.ChooseScoreOptionRequest;
import boomerang.network.Message.EventMessage;
import boomerang.network.Message.Info;
import boomerang.network.Message.ScoreOptionChosen;
import boomerang.network.Message.Welcome;
import boomerang.network.WireFrames.Frame;
import boomerang.player.ChoicePurpose;
import boomerang.scoring.ScoreOption;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A {@link Connection} that speaks the language-independent UI protocol instead
 * of Java object streams. Structured mode uses JSON {@code P} frames; legacy
 * mode uses the original plain-text {@code Q} frames. Both use the same framing
 * as the C++, Rust and Python servers.
 */
public final class FrameConnection implements Connection {

    private final Socket socket;
    private final InputStream input;
    private final OutputStream output;
    private final boolean structured;

    private int playerId = -1;
    private int promptNumber;
    private Pending pending;
    private boolean finished;

    private FrameConnection(Socket socket, InputStream input, boolean structured) throws IOException {
        this.socket = socket;
        this.input = input;
        this.output = socket.getOutputStream();
        this.structured = structured;
    }

    /** Detects a v1 hello and returns a connection in the matching mode. */
    static FrameConnection create(Socket socket, BufferedInputStream input) throws IOException {
        Frame first = null;
        socket.setSoTimeout(WireFrames.HELLO_TIMEOUT_MS);
        try {
            first = WireFrames.read(input);
        } catch (SocketTimeoutException ignored) {
            // Legacy clients wait for the server's first frame instead of sending a hello.
        } finally {
            socket.setSoTimeout(0);
        }
        boolean structured = first != null && first.kind() == 'H' && isStructuredHello(first.payload());
        return new FrameConnection(socket, input, structured);
    }

    static boolean isStructuredHello(String payload) {
        try {
            Map<String, Object> hello = MiniJson.object(payload);
            return hello.get("v") instanceof Integer version && version == 1
                    && Boolean.TRUE.equals(hello.get("structured"))
                    && hello.get("ui") instanceof String;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public void send(Message message) throws IOException {
        switch (message) {
            case Welcome welcome -> {
                playerId = welcome.playerId();
                notify("Connected as player " + playerId + ".\n");
            }
            case Info info -> notify(info.text());
            case ChooseCardRequest request -> askCards(request);
            case ChooseScoreOptionRequest request -> askOptions(request);
            case EventMessage event -> notify(EventText.format(event.event(), playerId));
            default -> throw new IOException("The server cannot send " + message.getClass().getSimpleName() + ".");
        }
    }

    @Override
    public Message receive() throws IOException {
        if (pending == null) {
            throw new IOException("Received an answer without a pending question.");
        }
        while (true) {
            Frame frame = WireFrames.read(input);
            if (frame == null) {
                throw new IOException("Connection closed before an answer was given.");
            }
            if (frame.kind() != 'A') {
                notify("Expected an answer frame.");
                resendPrompt();
                continue;
            }
            String value;
            if (structured) {
                Map<String, Object> answer = MiniJson.object(frame.payload());
                String id = (String) answer.get("id");
                value = (String) answer.get("value");
                if (!pending.id().equals(id) || value == null) {
                    notify("Answer does not match the current prompt.");
                    resendPrompt();
                    continue;
                }
            } else {
                value = frame.payload();
            }
            if (pending.cards() != null) {
                if (!pending.cards().containsKey(value)) {
                    notify("That card is not in your hand. Please choose again.");
                    resendPrompt();
                    continue;
                }
                Card chosen = pending.cards().get(value);
                pending = null;
                return new CardChosen(chosen);
            }
            if (!pending.options().containsKey(value)) {
                notify("That option was not offered. Please choose again.");
                resendPrompt();
                continue;
            }
            ScoreOption option = pending.options().get(value);
            pending = null;
            return new ScoreOptionChosen(option);
        }
    }

    @Override
    public void finish() throws IOException {
        if (!finished) {
            String payload = structured ? "{\"kind\":\"finish\",\"text\":\"Game finished.\"}" : "";
            writeFrame('F', payload);
            finished = true;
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

    // ----- prompts -----

    private void askCards(ChooseCardRequest request) throws IOException {
        String title = request.purpose() == ChoicePurpose.THROW
                ? "Choose your hidden Throw card." : "Choose a card to draft.";
        Map<String, Card> cards = new LinkedHashMap<>();
        StringBuilder choices = new StringBuilder();
        StringBuilder text = new StringBuilder(title).append('\n');
        for (Card card : request.hand()) {
            cards.put(card.site(), card);
            Map<String, String> attributes = new LinkedHashMap<>();
            attributes.put("Number", Integer.toString(card.number()));
            attributes.put("Region", card.region().name());
            attributes.put("Collection", symbol(card.valueSymbol()));
            attributes.put("Animal", symbol(card.pairSymbol()));
            attributes.put("Activity", symbol(card.choiceSymbol()));
            if (choices.length() > 0) {
                choices.append(',');
            }
            choices.append("{\"id\":").append(MiniJson.quote(card.site()))
                    .append(",\"label\":").append(MiniJson.quote(card.name()))
                    .append(",\"attributes\":").append(attributesJson(attributes)).append('}');
            text.append("  [").append(card.site()).append("] ").append(card.name())
                    .append(" (").append(card.number()).append("), ")
                    .append(card.region().name()).append(" | ")
                    .append(symbol(card.valueSymbol())).append(" | ")
                    .append(symbol(card.pairSymbol())).append(" | ")
                    .append(symbol(card.choiceSymbol())).append('\n');
        }
        text.append("Type a card letter or symbol: ");
        setPrompt("cards", title, choices.toString(), cards, null, text.toString());
    }

    private void askOptions(ChooseScoreOptionRequest request) throws IOException {
        String title = "Choose one activity to score. Each activity can be scored once per game.";
        Map<String, ScoreOption> options = new LinkedHashMap<>();
        options.put("0", null);
        StringBuilder choices = new StringBuilder(
                "{\"id\":\"0\",\"label\":\"Skip\",\"attributes\":{}}");
        StringBuilder text = new StringBuilder(title).append("\n  0) Skip\n");
        List<ScoreOption> offered = request.options();
        for (int index = 0; index < offered.size(); index++) {
            String id = Integer.toString(index + 1);
            ScoreOption option = offered.get(index);
            options.put(id, option);
            text.append("  ").append(id).append(") ").append(option)
                    .append('\n');
            choices.append(",{\"id\":").append(MiniJson.quote(id))
                    .append(",\"label\":").append(MiniJson.quote(option.symbol().displayName()))
                    .append(",\"attributes\":{\"Points\":")
                    .append(MiniJson.quote(Integer.toString(option.points()))).append("}}");
        }
        text.append("Type a number: ");
        setPrompt("buttons", title, choices.toString(), null, options, text.toString());
    }

    private void setPrompt(String mode, String title, String choices, Map<String, Card> cards,
                           Map<String, ScoreOption> options, String legacyText) throws IOException {
        String id = "p" + (++promptNumber);
        String payload = structured
                ? "{\"kind\":\"prompt\",\"id\":" + MiniJson.quote(id)
                        + ",\"title\":" + MiniJson.quote(title)
                        + ",\"mode\":" + MiniJson.quote(mode)
                        + ",\"choices\":[" + choices + "],\"allowText\":true}"
                : legacyText;
        pending = new Pending(id, payload, cards, options);
        writeFrame('P', payload);
    }

    private void resendPrompt() throws IOException {
        writeFrame('P', pending.payload());
    }

    // ----- framing helpers -----

    private void notify(String text) throws IOException {
        if (text.isEmpty() || text.endsWith("\n")) {
            writeFrame('M', structured ? messagePayload(text) : text);
        } else {
            writeFrame('M', structured ? messagePayload(text + "\n") : text + "\n");
        }
    }

    private String messagePayload(String text) {
        return "{\"kind\":\"message\",\"text\":" + MiniJson.quote(text) + "}";
    }

    private void writeFrame(char kind, String payload) throws IOException {
        output.write(WireFrames.encode(kind, payload));
        output.flush();
    }

    private static String symbol(Symbol symbol) {
        return symbol == null ? "-" : symbol.displayName();
    }

    private static String attributesJson(Map<String, String> attributes) {
        StringBuilder json = new StringBuilder("{");
        attributes.forEach((key, value) -> {
            if (json.length() > 1) {
                json.append(',');
            }
            json.append(MiniJson.quote(key)).append(':').append(MiniJson.quote(value));
        });
        return json.append('}').toString();
    }

    private record Pending(String id, String payload, Map<String, Card> cards,
                           Map<String, ScoreOption> options) {
    }
}
