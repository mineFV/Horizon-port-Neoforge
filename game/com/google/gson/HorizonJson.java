package com.google.gson;

import com.google.gson.internal.LazilyParsedNumber;
import java.util.Map;

/**
 * JSON written and read for the stand-ins. Written as Gson's JsonElement.toString writes it (observed, JsonProbe):
 * no spaces, nulls kept, strings with their quotes, backslashes, control characters and line separators escaped.
 * Read as Gson reads plain JSON (the texts Horizon writes): numbers kept as their texts, the last value of a name given
 * twice, in the first one's place. Any other text, some of which Gson reads all the same, is refused.
 */
final class HorizonJson {
    private final String text;
    private int at;

    private HorizonJson(String text) {
        this.text = text;
    }

    static String write(JsonElement element) {
        StringBuilder out = new StringBuilder();
        write(element, out);
        return out.toString();
    }

    private static void write(JsonElement element, StringBuilder out) {
        if (element instanceof JsonObject object) {
            out.append('{');
            boolean first = true;
            for (Map.Entry<String, JsonElement> e : object.entrySet()) {
                if (!first) out.append(',');
                first = false;
                quote(e.getKey(), out);
                out.append(':');
                write(e.getValue(), out);
            }
            out.append('}');
        } else if (element instanceof JsonArray array) {
            out.append('[');
            boolean first = true;
            for (JsonElement e : array) {
                if (!first) out.append(',');
                first = false;
                write(e, out);
            }
            out.append(']');
        } else if (element instanceof JsonPrimitive primitive) {
            if (primitive.isString()) quote(primitive.getAsString(), out);
            else if (primitive.isNumber()) out.append(number(primitive.getAsNumber()));
            else out.append(primitive.getAsBoolean());
        } else {
            out.append("null");
        }
    }

    /** A number's own text; one of a type Gson doesn't know must read as JSON's (infinities and NaN allowed). */
    private static String number(Number n) {
        String s = n.toString();
        if (s.equals("-Infinity") || s.equals("Infinity") || s.equals("NaN")) return s;
        boolean known = n instanceof Integer || n instanceof Long || n instanceof Double || n instanceof Float || n instanceof Byte || n instanceof Short
                || n instanceof java.util.concurrent.atomic.AtomicInteger || n instanceof java.util.concurrent.atomic.AtomicLong;
        if (!known && new HorizonJson(s).numberEnd() != s.length()) {
            throw new IllegalArgumentException("String created by " + n.getClass() + " is not a valid JSON number: " + s);
        }
        return s;
    }

    private static void quote(String s, StringBuilder out) {
        out.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\t' -> out.append("\\t");
                case '\b' -> out.append("\\b");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\f' -> out.append("\\f");
                case '\u2028' -> out.append("\\u2028");
                case '\u2029' -> out.append("\\u2029");
                default -> {
                    if (c < ' ') out.append("\\u00").append(c < 16 ? '0' : '1').append("0123456789abcdef".charAt(c & 15));
                    else out.append(c);
                }
            }
        }
        out.append('"');
    }

    /** A text that is one JSON value. */
    static JsonElement read(String text) {
        HorizonJson json = new HorizonJson(text);
        JsonElement read = json.value();
        json.space();
        if (json.at != text.length()) throw json.wrong();
        return read;
    }

    private JsonElement value() {
        space();
        char c = peek();
        if (c == '{') {
            JsonObject object = new JsonObject();
            at++;
            space();
            if (peek() == '}') {
                at++;
                return object;
            }
            while (true) {
                space();
                String name = string();
                space();
                expect(':');
                object.add(name, value());
                space();
                if (peek() == ',') {
                    at++;
                    continue;
                }
                expect('}');
                return object;
            }
        }
        if (c == '[') {
            JsonArray array = new JsonArray();
            at++;
            space();
            if (peek() == ']') {
                at++;
                return array;
            }
            while (true) {
                array.add(value());
                space();
                if (peek() == ',') {
                    at++;
                    continue;
                }
                expect(']');
                return array;
            }
        }
        if (c == '"') return new JsonPrimitive(string());
        if (word("true")) return new JsonPrimitive(true);
        if (word("false")) return new JsonPrimitive(false);
        if (word("null")) return JsonNull.INSTANCE;
        int from = at, end = numberEnd();
        if (end < 0) throw wrong();
        at = end;
        return new JsonPrimitive(new LazilyParsedNumber(text.substring(from, end)));
    }

    private boolean word(String word) {
        if (!text.startsWith(word, at)) return false;
        at += word.length();
        return true;
    }

    /** Where the JSON number that starts here ends; -1 when none does. */
    private int numberEnd() {
        int i = at;
        if (i < text.length() && text.charAt(i) == '-') i++;
        int from = i;
        i = digits(i);
        if (i == from || i > from + 1 && text.charAt(from) == '0') return -1;
        if (i < text.length() && text.charAt(i) == '.') {
            int end = digits(i + 1);
            if (end == i + 1) return -1;
            i = end;
        }
        if (i < text.length() && (text.charAt(i) == 'e' || text.charAt(i) == 'E')) {
            int first = i + 1;
            if (first < text.length() && (text.charAt(first) == '-' || text.charAt(first) == '+')) first++;
            i = digits(first);
            if (i == first) return -1;
        }
        return i;
    }

    private int digits(int i) {
        while (i < text.length() && text.charAt(i) >= '0' && text.charAt(i) <= '9') i++;
        return i;
    }

    private String string() {
        expect('"');
        int from = at;
        while (at < text.length() && text.charAt(at) != '"' && text.charAt(at) != '\\') at++;
        if (at < text.length() && text.charAt(at) == '"') return text.substring(from, at++);
        StringBuilder out = new StringBuilder(text.substring(from, at));
        while (true) {
            char c = next();
            if (c == '"') return out.toString();
            if (c != '\\') {
                out.append(c);
                continue;
            }
            c = next();
            switch (c) {
                case '"', '\\', '/' -> out.append(c);
                case 't' -> out.append('\t');
                case 'b' -> out.append('\b');
                case 'n' -> out.append('\n');
                case 'r' -> out.append('\r');
                case 'f' -> out.append('\f');
                case 'u' -> {
                    int code = 0;
                    for (int i = 0; i < 4; i++) {
                        int digit = "0123456789abcdef".indexOf(Character.toLowerCase(next()));
                        if (digit < 0) throw wrong();
                        code = code * 16 + digit;
                    }
                    out.append((char) code);
                }
                default -> throw wrong();
            }
        }
    }

    private void space() {
        while (at < text.length() && " \t\n\r".indexOf(text.charAt(at)) >= 0) at++;
    }

    private char peek() {
        if (at >= text.length()) throw wrong();
        return text.charAt(at);
    }

    private char next() {
        char c = peek();
        at++;
        return c;
    }

    private void expect(char c) {
        if (next() != c) throw wrong();
    }

    private UnsupportedOperationException wrong() {
        return new UnsupportedOperationException("a text that isn't plain JSON (at " + at + ") isn't modelled (horizon-port-neoforge): " + text);
    }
}
