package java.net;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

/** The model of java.net.URI per RFC 3986 and Java SE URI semantics. */
public final class URI implements Comparable<URI>, Serializable {
    private static final char[] HEX = "0123456789ABCDEF".toCharArray();

    private final String raw;
    private final String scheme;
    private final String rawSsp;
    private final String rawAuthority;
    private final String rawUserInfo;
    private final String host;
    private final int port;
    private final String rawPath;
    private final String rawQuery;
    private final String rawFragment;
    private final boolean opaque;

    private URI(String raw, String scheme, String rawSsp, String rawAuthority,
                String rawUserInfo, String host, int port,
                String rawPath, String rawQuery, String rawFragment, boolean opaque) {
        this.raw = raw;
        this.scheme = scheme;
        this.rawSsp = rawSsp;
        this.rawAuthority = rawAuthority;
        this.rawUserInfo = rawUserInfo;
        this.host = host;
        this.port = port;
        this.rawPath = rawPath;
        this.rawQuery = rawQuery;
        this.rawFragment = rawFragment;
        this.opaque = opaque;
    }

    public URI(String str) throws URISyntaxException {
        Objects.requireNonNull(str, "str");
        Parsed p = parseUri(str);
        this.raw = str;
        this.scheme = p.scheme;
        this.rawSsp = p.rawSsp;
        this.rawAuthority = p.rawAuthority;
        this.rawUserInfo = p.rawUserInfo;
        this.host = p.host;
        this.port = p.port;
        this.rawPath = p.rawPath;
        this.rawQuery = p.rawQuery;
        this.rawFragment = p.rawFragment;
        this.opaque = p.opaque;
    }

    public URI(String scheme, String userInfo, String host, int port,
               String path, String query, String fragment) throws URISyntaxException {
        String built = buildHierarchical(scheme, null, userInfo, host, port, path, query, fragment);
        Parsed p = parseUri(built);
        if (scheme != null && path != null && !path.isEmpty() && !path.startsWith("/")) {
            throw new URISyntaxException(built, "Relative path in absolute URI");
        }
        this.raw = built;
        this.scheme = p.scheme;
        this.rawSsp = p.rawSsp;
        this.rawAuthority = p.rawAuthority;
        this.rawUserInfo = p.rawUserInfo;
        this.host = p.host;
        this.port = p.port;
        this.rawPath = p.rawPath;
        this.rawQuery = p.rawQuery;
        this.rawFragment = p.rawFragment;
        this.opaque = p.opaque;
    }

    public URI(String scheme, String authority, String path, String query, String fragment) throws URISyntaxException {
        String built = buildHierarchical(scheme, authority, null, null, -1, path, query, fragment);
        Parsed p = parseUri(built);
        if (scheme != null && path != null && !path.isEmpty() && !path.startsWith("/")) {
            throw new URISyntaxException(built, "Relative path in absolute URI");
        }
        this.raw = built;
        this.scheme = p.scheme;
        this.rawSsp = p.rawSsp;
        this.rawAuthority = p.rawAuthority;
        this.rawUserInfo = p.rawUserInfo;
        this.host = p.host;
        this.port = p.port;
        this.rawPath = p.rawPath;
        this.rawQuery = p.rawQuery;
        this.rawFragment = p.rawFragment;
        this.opaque = p.opaque;
    }

    public URI(String scheme, String host, String path, String fragment) throws URISyntaxException {
        this(scheme, null, host, -1, path, null, fragment);
    }

    public URI(String scheme, String ssp, String fragment) throws URISyntaxException {
        StringBuilder b = new StringBuilder();
        if (scheme != null) b.append(scheme).append(':');
        if (ssp != null) b.append(quote(ssp, MODE_URIC));
        if (fragment != null) b.append('#').append(quote(fragment, MODE_URIC));
        String built = b.toString();
        Parsed p = parseUri(built);
        this.raw = built;
        this.scheme = p.scheme;
        this.rawSsp = p.rawSsp;
        this.rawAuthority = p.rawAuthority;
        this.rawUserInfo = p.rawUserInfo;
        this.host = p.host;
        this.port = p.port;
        this.rawPath = p.rawPath;
        this.rawQuery = p.rawQuery;
        this.rawFragment = p.rawFragment;
        this.opaque = p.opaque;
    }

    public static URI create(String str) {
        try {
            return new URI(str);
        } catch (URISyntaxException ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    private static String buildHierarchical(String scheme, String authority, String userInfo,
                                            String host, int port, String path, String query, String fragment)
            throws URISyntaxException {
        StringBuilder b = new StringBuilder();
        if (scheme != null) b.append(scheme).append(':');
        if (authority != null) {
            b.append("//").append(quote(authority, MODE_REGNAME));
        } else if (host != null) {
            b.append("//");
            if (userInfo != null) b.append(quote(userInfo, MODE_USERINFO)).append('@');
            boolean ipv6 = host.indexOf(':') >= 0 && !host.startsWith("[") && !host.endsWith("]");
            if (ipv6) b.append('[').append(host).append(']');
            else b.append(host);
            if (port != -1) b.append(':').append(port);
        } else if (userInfo != null || port != -1) {
            throw new URISyntaxException("", "Cannot have userInfo or port without host");
        }
        if (path != null) {
            if ((authority != null || host != null) && !path.isEmpty() && !path.startsWith("/")) {
                throw new URISyntaxException(path, "Relative path in absolute URI");
            }
            b.append(quote(path, MODE_PATH));
        }
        if (query != null) b.append('?').append(quote(query, MODE_URIC));
        if (fragment != null) b.append('#').append(quote(fragment, MODE_URIC));
        return b.toString();
    }

    // ---- Parser ----

    private static final class Parsed {
        String scheme;
        String rawSsp;
        String rawAuthority;
        String rawUserInfo;
        String host;
        int port = -1;
        String rawPath;
        String rawQuery;
        String rawFragment;
        boolean opaque;
    }

    private static Parsed parseUri(String s) throws URISyntaxException {
        Parsed p = new Parsed();
        int n = s.length();
        // Reject unescaped illegal characters (spaces, control chars, < > " { } | \ ^ `)
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c <= 0x20 || c == 0x7F || c == '<' || c == '>' || c == '"' || c == '{' || c == '}'
                    || c == '|' || c == '\\' || c == '^' || c == '`') {
                throw new URISyntaxException(s, "Illegal character in URI", i);
            }
            if (c == '%') {
                if (i + 2 >= n || hexVal(s.charAt(i + 1)) < 0 || hexVal(s.charAt(i + 2)) < 0) {
                    throw new URISyntaxException(s, "Malformed escape pair", i);
                }
            }
        }
        int pos = 0;
        // Fragment
        int hash = s.indexOf('#');
        int end = hash >= 0 ? hash : n;
        if (hash >= 0) {
            p.rawFragment = s.substring(hash + 1);
        }
        // Scheme: ALPHA *( ALPHA / DIGIT / "+" / "-" / "." ) ":"
        int colon = -1;
        for (int i = 0; i < end; i++) {
            char c = s.charAt(i);
            if (c == ':') { colon = i; break; }
            if (c == '/' || c == '?' || c == '#') break;
        }
        if (colon == 0) {
            throw new URISyntaxException(s, "Expected scheme name", 0);
        }
        if (colon > 0) {
            char c0 = s.charAt(0);
            if (!isAlpha(c0)) throw new URISyntaxException(s, "Illegal character in scheme name", 0);
            for (int i = 1; i < colon; i++) {
                char c = s.charAt(i);
                if (!isAlpha(c) && !isDigit(c) && c != '+' && c != '-' && c != '.') {
                    throw new URISyntaxException(s, "Illegal character in scheme name", i);
                }
            }
            p.scheme = s.substring(0, colon);
            pos = colon + 1;
            if (pos == end) {
                throw new URISyntaxException(s, "Expected scheme-specific part", pos);
            }
        }
        p.rawSsp = s.substring(pos, end);

        if (p.scheme != null && (pos >= end || s.charAt(pos) != '/')) {
            // Opaque URI
            p.opaque = true;
            return p;
        }

        // Hierarchical URI: [ "//" authority ] path [ "?" query ]
        int q = s.indexOf('?', pos);
        if (q >= end) q = -1;
        int hierEnd = q >= 0 ? q : end;
        if (q >= 0) {
            p.rawQuery = s.substring(q + 1, end);
        }
        if (pos + 1 < hierEnd && s.charAt(pos) == '/' && s.charAt(pos + 1) == '/') {
            pos += 2;
            int slash = s.indexOf('/', pos);
            int authEnd = (slash >= 0 && slash < hierEnd) ? slash : hierEnd;
            if (authEnd > pos) {
                p.rawAuthority = s.substring(pos, authEnd);
                parseAuthority(s, pos, p.rawAuthority, p, false);
            }
            pos = authEnd;
        }
        p.rawPath = s.substring(pos, hierEnd);
        return p;
    }

    private static void parseAuthority(String full, int baseOffset, String auth, Parsed p, boolean strict)
            throws URISyntaxException {
        if (auth.isEmpty()) return;
        int at = auth.indexOf('@');
        String hostPort;
        int hpOffset = baseOffset;
        if (at >= 0) {
            p.rawUserInfo = auth.substring(0, at);
            hostPort = auth.substring(at + 1);
            hpOffset = baseOffset + at + 1;
        } else {
            hostPort = auth;
        }
        if (hostPort.isEmpty()) {
            if (strict) throw new URISyntaxException(full, "Empty host", hpOffset);
            p.rawUserInfo = null;
            return;
        }
        String host;
        int port = -1;
        if (hostPort.startsWith("[")) {
            int close = hostPort.indexOf(']');
            if (close < 0) {
                throw new URISyntaxException(full, "Missing closing ']'", full.length());
            }
            host = hostPort.substring(0, close + 1);
            if (close + 1 < hostPort.length()) {
                if (hostPort.charAt(close + 1) != ':') {
                    if (strict) throw new URISyntaxException(full, "Expected ':' after IPv6 address", hpOffset + close + 1);
                    p.rawUserInfo = null;
                    return;
                }
                String portStr = hostPort.substring(close + 2);
                port = parsePort(full, hpOffset + close + 2, portStr, strict);
                if (port == -2) { p.rawUserInfo = null; return; }
            }
        } else {
            int colon = hostPort.lastIndexOf(':');
            host = colon >= 0 ? hostPort.substring(0, colon) : hostPort;
            int badIdx = invalidHostCharIndex(host);
            if (badIdx >= 0) {
                if (strict) throw new URISyntaxException(full, "Illegal character in hostname", hpOffset + badIdx);
                p.rawUserInfo = null;
                return;
            }
            if (colon >= 0) {
                String portStr = hostPort.substring(colon + 1);
                port = parsePort(full, hpOffset + colon + 1, portStr, strict);
                if (port == -2) { p.rawUserInfo = null; return; }
            }
        }
        p.host = host;
        p.port = port;
    }

    private static int parsePort(String full, int idx, String portStr, boolean strict) throws URISyntaxException {
        if (portStr.isEmpty()) return -1;
        for (int i = 0; i < portStr.length(); i++) {
            if (!isDigit(portStr.charAt(i))) {
                if (strict) throw new URISyntaxException(full, "Illegal character in port number", idx + i);
                return -2;
            }
        }
        try {
            int v = Integer.parseInt(portStr);
            if (v < 0) {
                if (strict) throw new URISyntaxException(full, "Illegal port number", idx);
                return -2;
            }
            return v;
        } catch (NumberFormatException ex) {
            if (strict) throw new URISyntaxException(full, "Illegal port number", idx);
            return -2;
        }
    }

    private static int invalidHostCharIndex(String h) {
        if (h.isEmpty()) return 0;
        if (h.startsWith("-") || h.startsWith(".")) return 0;
        for (int i = 0; i < h.length(); i++) {
            char c = h.charAt(i);
            if (!(isAlpha(c) || isDigit(c) || c == '-' || c == '.')) return i;
        }
        return -1;
    }

    public URI parseServerAuthority() throws URISyntaxException {
        if (host != null || rawAuthority == null) return this;
        Parsed p = new Parsed();
        parseAuthority(raw, raw.indexOf("//") + 2, rawAuthority, p, true);
        return new URI(raw, scheme, rawSsp, rawAuthority, p.rawUserInfo, p.host, p.port, rawPath, rawQuery, rawFragment, opaque);
    }

    // ---- Accessors ----

    public String getScheme() { return scheme; }
    public boolean isAbsolute() { return scheme != null; }
    public boolean isOpaque() { return opaque; }
    public String getRawSchemeSpecificPart() { return rawSsp; }
    public String getSchemeSpecificPart() { return decode(rawSsp); }
    public String getRawAuthority() { return rawAuthority; }
    public String getAuthority() { return decode(rawAuthority); }
    public String getRawUserInfo() { return rawUserInfo; }
    public String getUserInfo() { return decode(rawUserInfo); }
    public String getHost() { return host; }
    public int getPort() { return port; }
    public String getRawPath() { return rawPath; }
    public String getPath() { return decode(rawPath); }
    public String getRawQuery() { return rawQuery; }
    public String getQuery() { return decode(rawQuery); }
    public String getRawFragment() { return rawFragment; }
    public String getFragment() { return decode(rawFragment); }

    // ---- Normalize, Resolve, Relativize ----

    public URI normalize() {
        if (opaque || rawPath == null || rawPath.isEmpty()) return this;
        String normPath = normalizePath(rawPath);
        if (normPath.equals(rawPath)) return this;
        return rebuild(scheme, rawAuthority, rawUserInfo, host, port, normPath, rawQuery, rawFragment);
    }

    private static String normalizePath(String path) {
        if (path.isEmpty()) return path;
        boolean leadingSlash = path.startsWith("/");
        boolean trailingSlash = path.endsWith("/");
        String[] rawSegs = path.split("/", -1);
        ArrayList<String> out = new ArrayList<>();
        for (int i = 0; i < rawSegs.length; i++) {
            String seg = rawSegs[i];
            if (seg.isEmpty() || seg.equals(".")) continue;
            if (seg.equals("..")) {
                if (!out.isEmpty() && !out.get(out.size() - 1).equals("..")) {
                    out.remove(out.size() - 1);
                } else {
                    out.add("..");
                }
            } else {
                out.add(seg);
            }
        }
        StringBuilder b = new StringBuilder();
        if (leadingSlash) b.append('/');
        for (int i = 0; i < out.size(); i++) {
            if (i > 0) b.append('/');
            b.append(out.get(i));
        }
        if (trailingSlash || path.endsWith("/.") || path.endsWith("/..")) {
            if (b.isEmpty() || b.charAt(b.length() - 1) != '/') {
                if (!out.isEmpty() || leadingSlash) b.append('/');
            }
        }
        if (!leadingSlash && !out.isEmpty() && out.get(0).indexOf(':') >= 0) {
            b.insert(0, "./");
        }
        return b.toString();
    }

    public URI resolve(String str) {
        return resolve(create(str));
    }

    public URI resolve(URI uri) {
        Objects.requireNonNull(uri, "uri");
        if (uri.isOpaque() || this.isOpaque()) return uri;
        if (uri.scheme == null && uri.rawAuthority == null && (uri.rawPath == null || uri.rawPath.isEmpty())
                && uri.rawQuery == null && uri.rawFragment != null) {
            return rebuild(scheme, rawAuthority, rawUserInfo, host, port, rawPath, rawQuery, uri.rawFragment);
        }
        if (uri.scheme != null) return uri;
        if (uri.rawAuthority != null) {
            return rebuild(scheme, uri.rawAuthority, uri.rawUserInfo, uri.host, uri.port, uri.rawPath, uri.rawQuery, uri.rawFragment);
        }
        String resPath;
        String resQuery;
        if (uri.rawPath == null || uri.rawPath.isEmpty()) {
            if (uri.rawQuery != null) {
                resPath = normalizePath(mergePaths(rawPath, ""));
                resQuery = uri.rawQuery;
            } else {
                resPath = rawPath;
                resQuery = rawQuery;
            }
        } else {
            if (uri.rawPath.startsWith("/")) {
                resPath = uri.rawPath;
            } else {
                resPath = mergePaths(rawPath, uri.rawPath);
            }
            resPath = normalizePath(resPath);
            resQuery = uri.rawQuery;
        }
        return rebuild(scheme, rawAuthority, rawUserInfo, host, port, resPath, resQuery, uri.rawFragment);
    }

    private static String mergePaths(String basePath, String relPath) {
        if (basePath == null || basePath.isEmpty()) return "/" + relPath;
        int lastSlash = basePath.lastIndexOf('/');
        if (lastSlash < 0) return relPath;
        return basePath.substring(0, lastSlash + 1) + relPath;
    }

    public URI relativize(URI uri) {
        Objects.requireNonNull(uri, "uri");
        if (this.isOpaque() || uri.isOpaque()) return uri;
        if (!equalIgnoreCase(scheme, uri.scheme) || !Objects.equals(rawAuthority, uri.rawAuthority)) {
            return uri;
        }
        String bp = normalizePath(rawPath == null ? "" : rawPath);
        String tp = normalizePath(uri.rawPath == null ? "" : uri.rawPath);
        if (!bp.equals(tp)) {
            if (!bp.endsWith("/")) bp = bp + "/";
            if (!tp.startsWith(bp)) return uri;
        }
        String relPath = tp.substring(Math.min(bp.length(), tp.length()));
        return rebuild(null, null, null, null, -1, relPath, uri.rawQuery, uri.rawFragment);
    }

    private static URI rebuild(String scheme, String rawAuthority, String rawUserInfo, String host, int port,
                               String rawPath, String rawQuery, String rawFragment) {
        StringBuilder ssp = new StringBuilder();
        if (rawAuthority != null) ssp.append("//").append(rawAuthority);
        if (rawPath != null) ssp.append(rawPath);
        if (rawQuery != null) ssp.append('?').append(rawQuery);
        String sspStr = ssp.toString();
        StringBuilder full = new StringBuilder();
        if (scheme != null) full.append(scheme).append(':');
        full.append(sspStr);
        if (rawFragment != null) full.append('#').append(rawFragment);
        return new URI(full.toString(), scheme, sspStr, rawAuthority, rawUserInfo, host, port, rawPath, rawQuery, rawFragment, false);
    }

    public URL toURL() throws MalformedURLException {
        if (!isAbsolute()) throw new IllegalArgumentException("URI is not absolute");
        return new URL(toString());
    }

    public String toASCIIString() {
        StringBuilder b = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c < 0x80) {
                b.append(c);
            } else {
                byte[] utf8 = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
                for (byte by : utf8) {
                    b.append('%').append(HEX[(by >>> 4) & 0x0F]).append(HEX[by & 0x0F]);
                }
            }
        }
        return b.toString();
    }

    @Override
    public String toString() { return raw; }

    // ---- Equality, Hashing, Comparison ----

    @Override
    public boolean equals(Object ob) {
        if (ob == this) return true;
        if (!(ob instanceof URI that)) return false;
        if (this.opaque != that.opaque) return false;
        if (!equalIgnoreCase(this.scheme, that.scheme)) return false;
        if (!equalEscaped(this.rawFragment, that.rawFragment)) return false;
        if (this.opaque) return equalEscaped(this.rawSsp, that.rawSsp);
        if (!equalEscaped(this.rawPath, that.rawPath)) return false;
        if (!equalEscaped(this.rawQuery, that.rawQuery)) return false;
        if (this.rawAuthority == that.rawAuthority) return true;
        if (this.host != null && that.host != null) {
            return equalEscaped(this.rawUserInfo, that.rawUserInfo)
                    && equalIgnoreCase(this.host, that.host)
                    && this.port == that.port;
        }
        return equalEscaped(this.rawAuthority, that.rawAuthority);
    }

    @Override
    public int hashCode() {
        int h = hashIgnoreCase(0, scheme);
        h = hashEscaped(h, rawFragment);
        if (opaque) {
            h = hashEscaped(h, rawSsp);
        } else {
            h = hashEscaped(h, rawPath);
            h = hashEscaped(h, rawQuery);
            if (host != null) {
                h = hashEscaped(h, rawUserInfo);
                h = hashIgnoreCase(h, host);
                h += 1949 * port;
            } else {
                h = hashEscaped(h, rawAuthority);
            }
        }
        return h;
    }

    @Override
    public int compareTo(URI that) {
        int c;
        if ((c = compareIgnoreCase(this.scheme, that.scheme)) != 0) return c;
        if (this.opaque) {
            if (!that.opaque) return 1;
            if ((c = compareStrings(this.rawSsp, that.rawSsp)) != 0) return c;
            return compareStrings(this.rawFragment, that.rawFragment);
        }
        if (that.opaque) return -1;
        if (this.host != null && that.host != null) {
            if ((c = compareStrings(this.rawUserInfo, that.rawUserInfo)) != 0) return c;
            if ((c = compareIgnoreCase(this.host, that.host)) != 0) return c;
            if ((c = Integer.compare(this.port, that.port)) != 0) return c;
        } else {
            if ((c = compareStrings(this.rawAuthority, that.rawAuthority)) != 0) return c;
        }
        if ((c = compareStrings(this.rawPath, that.rawPath)) != 0) return c;
        if ((c = compareStrings(this.rawQuery, that.rawQuery)) != 0) return c;
        return compareStrings(this.rawFragment, that.rawFragment);
    }

    // ---- Percent encoding / decoding helpers ----

    private static final int MODE_USERINFO = 0;
    private static final int MODE_REGNAME = 1;
    private static final int MODE_PATH = 2;
    private static final int MODE_URIC = 3;

    private static String quote(String s, int mode) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (isAllowedIn(c, mode)) {
                b.append(c);
            } else {
                byte[] utf8 = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
                for (byte by : utf8) {
                    b.append('%').append(HEX[(by >>> 4) & 0x0F]).append(HEX[by & 0x0F]);
                }
            }
        }
        return b.toString();
    }

    private static boolean isAllowedIn(char c, int mode) {
        if (isAlpha(c) || isDigit(c) || c == '-' || c == '_' || c == '.' || c == '!'
                || c == '~' || c == '*' || c == '\'' || c == '(' || c == ')') return true;
        if (c > 0x7F && !Character.isWhitespace(c) && !Character.isISOControl(c)) return true;
        return switch (mode) {
            case MODE_USERINFO -> c == ';' || c == ':' || c == '&' || c == '=' || c == '+' || c == '$' || c == ',';
            case MODE_REGNAME -> c == '$' || c == ',' || c == ';' || c == ':' || c == '@' || c == '&' || c == '=' || c == '+';
            case MODE_PATH -> c == '/' || c == ':' || c == '@' || c == '&' || c == '=' || c == '+' || c == '$' || c == ',' || c == ';';
            case MODE_URIC -> c == ';' || c == '/' || c == '?' || c == ':' || c == '@' || c == '&' || c == '=' || c == '+' || c == '$' || c == ',' || c == '[' || c == ']';
            default -> false;
        };
    }

    private static String decode(String s) {
        if (s == null || s.indexOf('%') < 0) return s;
        int n = s.length();
        StringBuilder out = new StringBuilder(n);
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c != '%') {
                out.append(c);
                i++;
            } else {
                raw.reset();
                while (i < n && s.charAt(i) == '%' && i + 2 < n) {
                    int hi = hexVal(s.charAt(i + 1));
                    int lo = hexVal(s.charAt(i + 2));
                    if (hi < 0 || lo < 0) break;
                    raw.write((hi << 4) | lo);
                    i += 3;
                }
                out.append(new String(raw.toByteArray(), StandardCharsets.UTF_8));
            }
        }
        return out.toString();
    }

    private static boolean isAlpha(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }
    private static boolean isDigit(char c) { return c >= '0' && c <= '9'; }

    private static int hexVal(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'a' && c <= 'f') return c - 'a' + 10;
        if (c >= 'A' && c <= 'F') return c - 'A' + 10;
        return -1;
    }

    private static boolean equalIgnoreCase(String a, String b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return a.equalsIgnoreCase(b);
    }

    private static boolean equalEscaped(String a, String b) {
        if (a == b) return true;
        if (a == null || b == null || a.length() != b.length()) return false;
        int n = a.length();
        for (int i = 0; i < n; i++) {
            char ca = a.charAt(i), cb = b.charAt(i);
            if (ca != cb) return false;
            if (ca == '%' && i + 2 < n) {
                if (hexVal(a.charAt(i + 1)) != hexVal(b.charAt(i + 1))
                        || hexVal(a.charAt(i + 2)) != hexVal(b.charAt(i + 2))) return false;
                i += 2;
            }
        }
        return true;
    }

    private static int hashIgnoreCase(int h, String s) {
        if (s == null) return h;
        return h * 127 + s.toLowerCase(Locale.ROOT).hashCode();
    }

    private static int hashEscaped(int h, String s) {
        if (s == null) return h;
        int v = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '%' && i + 2 < s.length()) {
                v = 31 * v + '%';
                v = 31 * v + Character.toLowerCase(s.charAt(i + 1));
                v = 31 * v + Character.toLowerCase(s.charAt(i + 2));
                i += 2;
            } else {
                v = 31 * v + c;
            }
        }
        return h * 127 + v;
    }

    private static int compareStrings(String a, String b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        int na = a.length(), nb = b.length();
        int lim = Math.min(na, nb);
        for (int i = 0; i < lim; i++) {
            char ca = a.charAt(i), cb = b.charAt(i);
            if (ca != cb) return ca - cb;
            if (ca == '%' && i + 2 < lim) {
                int d1 = Character.toLowerCase(a.charAt(i + 1)) - Character.toLowerCase(b.charAt(i + 1));
                if (d1 != 0) return d1;
                int d2 = Character.toLowerCase(a.charAt(i + 2)) - Character.toLowerCase(b.charAt(i + 2));
                if (d2 != 0) return d2;
                i += 2;
            }
        }
        return na - nb;
    }

    private static int compareIgnoreCase(String a, String b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return a.compareToIgnoreCase(b);
    }
}
