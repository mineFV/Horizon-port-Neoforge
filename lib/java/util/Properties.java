package java.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/** The model of java.util.Properties. */
public class Properties extends Hashtable<Object, Object> {
    protected volatile Properties defaults;

    public Properties() {
        this(null);
    }

    public Properties(int initialCapacity) {
        super(initialCapacity);
    }

    public Properties(Properties defaults) {
        this.defaults = defaults;
    }

    public synchronized Object setProperty(String key, String value) {
        return put(key, value);
    }

    public String getProperty(String key) {
        Object val = super.get(key);
        String s = val instanceof String str ? str : null;
        return (s == null && defaults != null) ? defaults.getProperty(key) : s;
    }

    public String getProperty(String key, String defaultValue) {
        String s = getProperty(key);
        return s == null ? defaultValue : s;
    }

    public Enumeration<?> propertyNames() {
        Map<String, Object> all = new HashMap<>();
        collectNames(all);
        return Collections.enumeration(all.keySet());
    }

    public Set<String> stringPropertyNames() {
        Map<String, String> all = new HashMap<>();
        collectStringProps(all);
        return Collections.unmodifiableSet(all.keySet());
    }

    private synchronized void collectNames(Map<String, Object> out) {
        if (defaults != null) defaults.collectNames(out);
        for (Map.Entry<Object, Object> e : entrySet()) {
            if (e.getKey() instanceof String k) out.put(k, e.getValue());
        }
    }

    private synchronized void collectStringProps(Map<String, String> out) {
        if (defaults != null) defaults.collectStringProps(out);
        for (Map.Entry<Object, Object> e : entrySet()) {
            if (e.getKey() instanceof String k && e.getValue() instanceof String v) {
                out.put(k, v);
            }
        }
    }

    public synchronized void load(InputStream inStream) throws IOException {
        Objects.requireNonNull(inStream, "inStream");
        load(new InputStreamReader(inStream, StandardCharsets.ISO_8859_1));
    }

    public synchronized void load(Reader reader) throws IOException {
        Objects.requireNonNull(reader, "reader");
        BufferedReader br = reader instanceof BufferedReader b ? b : new BufferedReader(reader);
        String raw;
        while ((raw = readLogicalLine(br)) != null) {
            parseEntryLine(raw);
        }
    }

    private static String readLogicalLine(BufferedReader br) throws IOException {
        StringBuilder acc = null;
        while (true) {
            String line = br.readLine();
            if (line == null) return acc == null ? null : acc.toString();
            int start = 0;
            int len = line.length();
            while (start < len && isPropSpace(line.charAt(start))) start++;
            if (acc == null) {
                if (start == len) continue;
                char first = line.charAt(start);
                if (first == '#' || first == '!') continue;
                acc = new StringBuilder();
            }
            // Count trailing backslashes to detect line continuation
            int backslashes = 0;
            for (int i = len - 1; i >= start && line.charAt(i) == '\\'; i--) backslashes++;
            if ((backslashes & 1) == 1) {
                acc.append(line, start, len - 1);
            } else {
                acc.append(line, start, len);
                return acc.toString();
            }
        }
    }

    private void parseEntryLine(String line) {
        int len = line.length();
        int i = 0;
        boolean escaped = false;
        int keyEnd = len;
        int valStart = len;
        while (i < len) {
            char c = line.charAt(i);
            if (escaped) {
                escaped = false;
                i++;
                continue;
            }
            if (c == '\\') {
                escaped = true;
                i++;
                continue;
            }
            if (c == '=' || c == ':' || isPropSpace(c)) {
                keyEnd = i;
                while (i < len && isPropSpace(line.charAt(i))) i++;
                if (i < len && (line.charAt(i) == '=' || line.charAt(i) == ':')) {
                    i++;
                    while (i < len && isPropSpace(line.charAt(i))) i++;
                }
                valStart = i;
                break;
            }
            i++;
        }
        String key = decodeEscapes(line, 0, keyEnd);
        String value = decodeEscapes(line, valStart, len);
        put(key, value);
    }

    private static boolean isPropSpace(char c) {
        return c == ' ' || c == '\t' || c == '\f';
    }

    private static String decodeEscapes(String s, int from, int to) {
        StringBuilder out = new StringBuilder(to - from);
        for (int i = from; i < to; i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= to) {
                out.append(c);
                continue;
            }
            char next = s.charAt(++i);
            switch (next) {
                case 't' -> out.append('\t');
                case 'r' -> out.append('\r');
                case 'n' -> out.append('\n');
                case 'f' -> out.append('\f');
                case 'u' -> {
                    if (i + 4 >= to) throw new IllegalArgumentException("Malformed \\uxxxx encoding.");
                    int code = 0;
                    for (int k = 0; k < 4; k++) {
                        int d = Character.digit(s.charAt(++i), 16);
                        if (d < 0) throw new IllegalArgumentException("Malformed \\uxxxx encoding.");
                        code = (code << 4) | d;
                    }
                    out.append((char) code);
                }
                default -> out.append(next);
            }
        }
        return out.toString();
    }

    public void store(OutputStream out, String comments) throws IOException {
        Objects.requireNonNull(out, "out");
        storeToWriter(new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.ISO_8859_1)), comments, true);
    }

    public void store(Writer writer, String comments) throws IOException {
        Objects.requireNonNull(writer, "writer");
        storeToWriter(writer instanceof BufferedWriter bw ? bw : new BufferedWriter(writer), comments, false);
    }

    @Deprecated
    public void save(OutputStream out, String comments) {
        try {
            store(out, comments);
        } catch (IOException ignored) {}
    }

    private void storeToWriter(BufferedWriter bw, String comments, boolean escapeNonAscii) throws IOException {
        if (comments != null) {
            writeComment(bw, comments);
        }
        bw.write("#" + new Date());
        bw.newLine();
        synchronized (this) {
            for (Map.Entry<Object, Object> e : entrySet()) {
                String k = escapeText((String) e.getKey(), true, escapeNonAscii);
                String v = escapeText((String) e.getValue(), false, escapeNonAscii);
                bw.write(k);
                bw.write('=');
                bw.write(v);
                bw.newLine();
            }
        }
        bw.flush();
    }

    private static void writeComment(BufferedWriter bw, String comments) throws IOException {
        bw.write('#');
        int len = comments.length();
        for (int i = 0; i < len; i++) {
            char c = comments.charAt(i);
            if (c == '\r' || c == '\n') {
                bw.newLine();
                if (c == '\r' && i + 1 < len && comments.charAt(i + 1) == '\n') i++;
                if (i + 1 < len) {
                    char nxt = comments.charAt(i + 1);
                    if (nxt != '#' && nxt != '!') bw.write('#');
                }
            } else if (c > 0xFF) {
                bw.write(unicodeEscape(c));
            } else {
                bw.write(c);
            }
        }
        bw.newLine();
    }

    private static String escapeText(String s, boolean isKey, boolean escapeNonAscii) {
        StringBuilder b = new StringBuilder(s.length() * 2);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case ' ' -> {
                    if (i == 0 || isKey) b.append('\\');
                    b.append(' ');
                }
                case '\\' -> b.append("\\\\");
                case '\t' -> b.append("\\t");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\f' -> b.append("\\f");
                case '=', ':', '#', '!' -> b.append('\\').append(c);
                default -> {
                    if ((c < 0x20 || c > 0x7E) && escapeNonAscii) b.append(unicodeEscape(c));
                    else b.append(c);
                }
            }
        }
        return b.toString();
    }

    private static String unicodeEscape(char c) {
        String hex = Integer.toHexString(c).toUpperCase(Locale.ROOT);
        return "\\u" + "0".repeat(4 - hex.length()) + hex;
    }

    public void list(PrintStream out) {
        out.println("-- listing properties --");
        Map<String, Object> all = new HashMap<>();
        collectNames(all);
        for (Map.Entry<String, Object> e : all.entrySet()) {
            String val = String.valueOf(e.getValue());
            if (val.length() > 40) val = val.substring(0, 37) + "...";
            out.println(e.getKey() + "=" + val);
        }
    }

    public void list(PrintWriter out) {
        out.println("-- listing properties --");
        Map<String, Object> all = new HashMap<>();
        collectNames(all);
        for (Map.Entry<String, Object> e : all.entrySet()) {
            String val = String.valueOf(e.getValue());
            if (val.length() > 40) val = val.substring(0, 37) + "...";
            out.println(e.getKey() + "=" + val);
        }
    }

    public synchronized void loadFromXML(InputStream in) throws IOException {
        Objects.requireNonNull(in, "in");
        String xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        int openRoot = xml.indexOf("<properties");
        int closeRoot = xml.lastIndexOf("</properties>");
        if (openRoot < 0 || closeRoot < openRoot) {
            throw new InvalidPropertiesFormatException("Missing <properties> root element");
        }
        int bodyStart = xml.indexOf('>', openRoot);
        if (bodyStart < 0 || bodyStart > closeRoot) {
            throw new InvalidPropertiesFormatException("Malformed <properties> tag");
        }
        String body = xml.substring(bodyStart + 1, closeRoot);
        int pos = 0;
        while (pos < body.length()) {
            int tagStart = body.indexOf("<entry", pos);
            if (tagStart < 0) break;
            int tagEnd = body.indexOf('>', tagStart);
            if (tagEnd < 0) throw new InvalidPropertiesFormatException("Unterminated <entry> tag");
            String header = body.substring(tagStart + 6, tagEnd);
            String key = extractXmlKey(header);
            if (key == null) throw new InvalidPropertiesFormatException("Missing key attribute on <entry>");
            if (header.endsWith("/")) {
                put(unescapeXml(key), "");
                pos = tagEnd + 1;
            } else {
                int entryClose = body.indexOf("</entry>", tagEnd + 1);
                if (entryClose < 0) throw new InvalidPropertiesFormatException("Missing </entry>");
                String val = body.substring(tagEnd + 1, entryClose);
                put(unescapeXml(key), unescapeXml(val));
                pos = entryClose + 8;
            }
        }
    }

    private static String extractXmlKey(String attrs) {
        int k = attrs.indexOf("key=");
        if (k < 0) return null;
        int q = k + 4;
        if (q >= attrs.length()) return null;
        char quote = attrs.charAt(q);
        if (quote != '"' && quote != '\'') return null;
        int end = attrs.indexOf(quote, q + 1);
        return end < 0 ? null : attrs.substring(q + 1, end);
    }

    private static String unescapeXml(String s) {
        if (s.indexOf('&') < 0) return s;
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '&') {
                int semi = s.indexOf(';', i + 1);
                if (semi > i) {
                    String ent = s.substring(i + 1, semi);
                    if (ent.equals("amp")) out.append('&');
                    else if (ent.equals("lt")) out.append('<');
                    else if (ent.equals("gt")) out.append('>');
                    else if (ent.equals("quot")) out.append('"');
                    else if (ent.equals("apos")) out.append('\'');
                    else if (ent.startsWith("#x") || ent.startsWith("#X")) {
                        out.append((char) Integer.parseInt(ent.substring(2), 16));
                    } else if (ent.startsWith("#")) {
                        out.append((char) Integer.parseInt(ent.substring(1)));
                    } else {
                        out.append('&').append(ent).append(';');
                    }
                    i = semi;
                    continue;
                }
            }
            out.append(c);
        }
        return out.toString();
    }

    private static String escapeXml(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&' -> b.append("&amp;");
                case '<' -> b.append("&lt;");
                case '>' -> b.append("&gt;");
                case '"' -> b.append("&quot;");
                case '\'' -> b.append("&apos;");
                default -> b.append(c);
            }
        }
        return b.toString();
    }

    public void storeToXML(OutputStream os, String comment) throws IOException {
        storeToXML(os, comment, StandardCharsets.UTF_8);
    }

    public void storeToXML(OutputStream os, String comment, String encoding) throws IOException {
        Objects.requireNonNull(encoding, "encoding");
        storeToXML(os, comment, Charset.forName(encoding));
    }

    public void storeToXML(OutputStream os, String comment, Charset charset) throws IOException {
        Objects.requireNonNull(os, "os");
        Objects.requireNonNull(charset, "charset");
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"").append(charset.name()).append("\"?>\n");
        xml.append("<!DOCTYPE properties SYSTEM \"http://java.sun.com/dtd/properties.dtd\">\n");
        xml.append("<properties>\n");
        if (comment != null) {
            xml.append("<comment>").append(escapeXml(comment)).append("</comment>\n");
        }
        synchronized (this) {
            for (Map.Entry<Object, Object> e : entrySet()) {
                if (e.getKey() instanceof String k && e.getValue() instanceof String v) {
                    xml.append("<entry key=\"").append(escapeXml(k)).append("\">")
                            .append(escapeXml(v)).append("</entry>\n");
                }
            }
        }
        xml.append("</properties>\n");
        os.write(xml.toString().getBytes(charset));
        os.flush();
    }
}
