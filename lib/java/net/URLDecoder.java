package java.net;

import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Objects;

/** The model of java.net.URLDecoder. */
public class URLDecoder {
    private URLDecoder() {}

    @Deprecated
    public static String decode(String s) {
        return decode(s, StandardCharsets.UTF_8);
    }

    public static String decode(String s, String enc) throws UnsupportedEncodingException {
        Objects.requireNonNull(enc, "charsetName");
        if (enc.isEmpty()) throw new UnsupportedEncodingException("URLDecoder: empty string enc parameter");
        try {
            return decode(s, Charset.forName(enc));
        } catch (IllegalCharsetNameException | UnsupportedCharsetException ex) {
            throw new UnsupportedEncodingException(enc);
        }
    }

    public static String decode(String s, Charset charset) {
        Objects.requireNonNull(s, "s");
        Objects.requireNonNull(charset, "charset");
        int n = s.length();
        StringBuilder out = new StringBuilder(n);
        ByteArrayOutputStream raw = null;
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '+') {
                out.append(' ');
                i++;
            } else if (c == '%') {
                if (raw == null) raw = new ByteArrayOutputStream();
                else raw.reset();
                while (i < n && s.charAt(i) == '%') {
                    if (i + 2 >= n) {
                        throw new IllegalArgumentException("URLDecoder: Incomplete trailing escape (%) pattern");
                    }
                    int hi = hexDigit(s.charAt(i + 1));
                    int lo = hexDigit(s.charAt(i + 2));
                    if (hi < 0 || lo < 0) {
                        throw new IllegalArgumentException("URLDecoder: Illegal hex characters in escape (%) pattern - " + s.substring(i, i + 3));
                    }
                    raw.write((hi << 4) | lo);
                    i += 3;
                }
                out.append(new String(raw.toByteArray(), charset));
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static int hexDigit(char c) {
        if (c >= '0' && c <= '9') return c - '0';
        if (c >= 'a' && c <= 'f') return c - 'a' + 10;
        if (c >= 'A' && c <= 'F') return c - 'A' + 10;
        return -1;
    }
}
