import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Day 38 - JSON Parser
 *
 * A small recursive-descent parser for JSON text. It converts JSON into
 * plain Java values:
 *   object -> LinkedHashMap<String, Object> (keeps the written order)
 *   array  -> ArrayList<Object>
 *   string -> String
 *   number -> Long (whole numbers) or Double (decimals / exponents)
 *   true / false -> Boolean
 *   null -> null
 *
 * It also pretty-prints a parsed value back as indented JSON and reports
 * the exact position when the input is invalid.
 */
public class JsonParser {

    /** Thrown when the input is not valid JSON. Carries the error position. */
    static class JsonParseException extends Exception {
        JsonParseException(String message, int position) {
            super(message + " (at position " + position + ")");
        }
    }

    private final String text;
    private int pos;

    public JsonParser(String text) {
        this.text = text;
        this.pos = 0;
    }

    /** Parses the whole input and makes sure nothing is left over. */
    public Object parse() throws JsonParseException {
        Object value = parseValue();
        skipWhitespace();
        if (pos != text.length()) {
            throw new JsonParseException("Unexpected extra characters after the JSON value", pos);
        }
        return value;
    }

    private Object parseValue() throws JsonParseException {
        skipWhitespace();
        if (pos >= text.length()) {
            throw new JsonParseException("Unexpected end of input, a value was expected", pos);
        }
        char c = text.charAt(pos);
        return switch (c) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't' -> parseLiteral("true", Boolean.TRUE);
            case 'f' -> parseLiteral("false", Boolean.FALSE);
            case 'n' -> parseLiteral("null", null);
            default -> {
                if (c == '-' || Character.isDigit(c)) {
                    yield parseNumber();
                }
                throw new JsonParseException("Unexpected character '" + c + "'", pos);
            }
        };
    }

    private Map<String, Object> parseObject() throws JsonParseException {
        Map<String, Object> object = new LinkedHashMap<>();
        pos++; // consume '{'
        skipWhitespace();
        if (consume('}')) {
            return object;
        }
        while (true) {
            skipWhitespace();
            if (pos >= text.length() || text.charAt(pos) != '"') {
                throw new JsonParseException("Object keys must be strings in double quotes", pos);
            }
            String key = parseString();
            skipWhitespace();
            expect(':');
            Object value = parseValue();
            object.put(key, value);
            skipWhitespace();
            if (consume(',')) {
                continue;
            }
            if (consume('}')) {
                return object;
            }
            throw new JsonParseException("Expected ',' or '}' in object", pos);
        }
    }

    private List<Object> parseArray() throws JsonParseException {
        List<Object> array = new ArrayList<>();
        pos++; // consume '['
        skipWhitespace();
        if (consume(']')) {
            return array;
        }
        while (true) {
            array.add(parseValue());
            skipWhitespace();
            if (consume(',')) {
                continue;
            }
            if (consume(']')) {
                return array;
            }
            throw new JsonParseException("Expected ',' or ']' in array", pos);
        }
    }

    private String parseString() throws JsonParseException {
        StringBuilder sb = new StringBuilder();
        pos++; // consume opening quote
        while (pos < text.length()) {
            char c = text.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                if (pos >= text.length()) {
                    break;
                }
                char esc = text.charAt(pos++);
                switch (esc) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 > text.length()) {
                            throw new JsonParseException("Incomplete \\u escape in string", pos);
                        }
                        String hex = text.substring(pos, pos + 4);
                        try {
                            sb.append((char) Integer.parseInt(hex, 16));
                        } catch (NumberFormatException e) {
                            throw new JsonParseException("Invalid \\u escape '\\u" + hex + "'", pos);
                        }
                        pos += 4;
                    }
                    default -> throw new JsonParseException("Invalid escape '\\" + esc + "' in string", pos - 1);
                }
            } else {
                sb.append(c);
            }
        }
        throw new JsonParseException("Unterminated string", pos);
    }

    private Object parseNumber() throws JsonParseException {
        int start = pos;
        if (pos < text.length() && text.charAt(pos) == '-') {
            pos++;
        }
        while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
            pos++;
        }
        boolean isDouble = false;
        if (pos < text.length() && text.charAt(pos) == '.') {
            isDouble = true;
            pos++;
            if (pos >= text.length() || !Character.isDigit(text.charAt(pos))) {
                throw new JsonParseException("Digits expected after the decimal point", pos);
            }
            while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
                pos++;
            }
        }
        if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
            isDouble = true;
            pos++;
            if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) {
                pos++;
            }
            if (pos >= text.length() || !Character.isDigit(text.charAt(pos))) {
                throw new JsonParseException("Digits expected in the exponent", pos);
            }
            while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
                pos++;
            }
        }
        String number = text.substring(start, pos);
        if (number.equals("-") || number.isEmpty()) {
            throw new JsonParseException("Invalid number", start);
        }
        try {
            return isDouble ? (Object) Double.parseDouble(number) : (Object) Long.parseLong(number);
        } catch (NumberFormatException e) {
            throw new JsonParseException("Invalid number '" + number + "'", start);
        }
    }

    private Object parseLiteral(String literal, Object value) throws JsonParseException {
        if (text.startsWith(literal, pos)) {
            pos += literal.length();
            return value;
        }
        throw new JsonParseException("Invalid literal, expected '" + literal + "'", pos);
    }

    private void skipWhitespace() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    private boolean consume(char expected) {
        if (pos < text.length() && text.charAt(pos) == expected) {
            pos++;
            return true;
        }
        return false;
    }

    private void expect(char expected) throws JsonParseException {
        if (!consume(expected)) {
            throw new JsonParseException("Expected '" + expected + "'", pos);
        }
    }

    // ---------- Pretty printing ----------

    public static String prettyPrint(Object value) {
        StringBuilder sb = new StringBuilder();
        writeValue(value, 0, sb);
        return sb.toString();
    }

    private static void writeValue(Object value, int indent, StringBuilder sb) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String s) {
            sb.append('"').append(escape(s)).append('"');
        } else if (value instanceof Map<?, ?> map) {
            if (map.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append("{\n");
            int i = 0;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                sb.append("  ".repeat(indent + 1))
                  .append('"').append(escape(String.valueOf(entry.getKey()))).append("\": ");
                writeValue(entry.getValue(), indent + 1, sb);
                if (++i < map.size()) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            sb.append("  ".repeat(indent)).append('}');
        } else if (value instanceof List<?> list) {
            if (list.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append("[\n");
            for (int i = 0; i < list.size(); i++) {
                sb.append("  ".repeat(indent + 1));
                writeValue(list.get(i), indent + 1, sb);
                if (i < list.size() - 1) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            sb.append("  ".repeat(indent)).append(']');
        } else {
            sb.append(value);
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /** Short description of the top-level type, for the demo output. */
    private static String describe(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Map<?, ?> map) {
            return "object with " + map.size() + " key(s): " + map.keySet();
        }
        if (value instanceof List<?> list) {
            return "array with " + list.size() + " element(s)";
        }
        return value.getClass().getSimpleName() + " value: " + value;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String sample = "{\"name\":\"Thakur\",\"semester\":3,\"skills\":[\"Java\",\"DevOps\"],"
                + "\"cgpa\":8.5,\"active\":true,\"mentor\":null}";

        while (true) {
            System.out.println();
            System.out.println("=== JSON Parser ===");
            System.out.println("1. Parse the built-in sample");
            System.out.println("2. Parse your own JSON (one line)");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "3";
            if (choice.equals("3")) {
                System.out.println("Bye!");
                break;
            }

            String input;
            if (choice.equals("1")) {
                input = sample;
                System.out.println("Input: " + input);
            } else if (choice.equals("2")) {
                System.out.print("Enter JSON: ");
                input = scanner.hasNextLine() ? scanner.nextLine() : "";
            } else {
                System.out.println("Invalid option, please choose 1, 2 or 3.");
                continue;
            }

            try {
                Object parsed = new JsonParser(input).parse();
                System.out.println("Parsed OK - top level: " + describe(parsed));
                System.out.println("Pretty printed:");
                System.out.println(prettyPrint(parsed));
            } catch (JsonParseException e) {
                System.out.println("Invalid JSON: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
