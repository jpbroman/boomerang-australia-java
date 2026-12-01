package boomerang.network;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A very small JSON reader/writer for the handful of flat objects used by the
 * UI protocol. The project has no third-party dependencies, so this avoids
 * adding one just to encode an answer or decode a hello frame.
 */
final class MiniJson {

    private MiniJson() {
    }

    /** Quotes a string, escaping everything JSON requires. */
    static String quote(String value) {
        StringBuilder out = new StringBuilder(value.length() + 2);
        out.append('"');
        for (int index = 0; index < value.length(); index++) {
            char c = value.charAt(index);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.append('"').toString();
    }

    /** Parses a JSON object; nested arrays and objects are supported too. */
    static Map<String, Object> object(String text) throws IOException {
        Parser parser = new Parser(text);
        Object value = parser.value();
        parser.whitespace();
        if (parser.position != text.length() || !(value instanceof Map<?, ?> map)) {
            throw new IOException("Expected one JSON object.");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        map.forEach((key, item) -> result.put(String.valueOf(key), item));
        return result;
    }

    private static final class Parser {
        private final String text;
        private int position;

        Parser(String text) {
            this.text = text;
        }

        Object value() throws IOException {
            whitespace();
            if (position >= text.length()) {
                throw new IOException("Unexpected end of JSON.");
            }
            return switch (text.charAt(position)) {
                case '{' -> objectValue();
                case '[' -> arrayValue();
                case '"' -> stringValue();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> numberValue();
            };
        }

        private Map<String, Object> objectValue() throws IOException {
            expect('{');
            Map<String, Object> result = new LinkedHashMap<>();
            whitespace();
            if (take('}')) {
                return result;
            }
            while (true) {
                whitespace();
                if (position >= text.length() || text.charAt(position) != '"') {
                    throw new IOException("Expected a JSON key.");
                }
                String key = stringValue();
                whitespace();
                expect(':');
                result.put(key, value());
                whitespace();
                if (take('}')) {
                    return result;
                }
                expect(',');
            }
        }

        private List<Object> arrayValue() throws IOException {
            expect('[');
            List<Object> result = new ArrayList<>();
            whitespace();
            if (take(']')) {
                return result;
            }
            while (true) {
                result.add(value());
                whitespace();
                if (take(']')) {
                    return result;
                }
                expect(',');
            }
        }

        private String stringValue() throws IOException {
            expect('"');
            StringBuilder result = new StringBuilder();
            while (position < text.length()) {
                char c = text.charAt(position++);
                if (c == '"') {
                    return result.toString();
                }
                if (c != '\\') {
                    result.append(c);
                    continue;
                }
                if (position >= text.length()) {
                    throw new IOException("Unfinished JSON escape.");
                }
                char escape = text.charAt(position++);
                switch (escape) {
                    case '"', '\\', '/' -> result.append(escape);
                    case 'b' -> result.append('\b');
                    case 'f' -> result.append('\f');
                    case 'n' -> result.append('\n');
                    case 'r' -> result.append('\r');
                    case 't' -> result.append('\t');
                    case 'u' -> {
                        if (position + 4 > text.length()) {
                            throw new IOException("Short unicode escape.");
                        }
                        try {
                            result.append((char) Integer.parseInt(text.substring(position, position + 4), 16));
                        } catch (NumberFormatException e) {
                            throw new IOException("Bad unicode escape.", e);
                        }
                        position += 4;
                    }
                    default -> throw new IOException("Unknown JSON escape: " + escape);
                }
            }
            throw new IOException("Unterminated JSON string.");
        }

        private Object literal(String word, Object value) throws IOException {
            if (!text.startsWith(word, position)) {
                throw new IOException("Invalid JSON literal.");
            }
            position += word.length();
            return value;
        }

        private Object numberValue() throws IOException {
            int start = position;
            while (position < text.length() && "-+0123456789.eE".indexOf(text.charAt(position)) >= 0) {
                position++;
            }
            if (start == position) {
                throw new IOException("Invalid JSON value.");
            }
            String number = text.substring(start, position);
            try {
                if (number.indexOf('.') >= 0 || number.indexOf('e') >= 0 || number.indexOf('E') >= 0) {
                    return Double.valueOf(number);
                }
                long value = Long.parseLong(number);
                return value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE ? (Object) (int) value : value;
            } catch (NumberFormatException e) {
                throw new IOException("Invalid JSON number: " + number, e);
            }
        }

        private void whitespace() {
            while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
                position++;
            }
        }

        private void expect(char expected) throws IOException {
            if (!take(expected)) {
                throw new IOException("Expected '" + expected + "' in JSON.");
            }
        }

        private boolean take(char expected) {
            if (position < text.length() && text.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }
    }
}
