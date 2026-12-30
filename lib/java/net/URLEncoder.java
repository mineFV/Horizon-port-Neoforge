package java.net;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Objects;

/** The model of java.net.URLEncoder. */
public class URLEncoder {
    private static final char[] HEX = "0123456789ABCDEF".toCharArray();

    private URLEncoder() {}

    @Deprecated
    public static String encode(String s) {
        return encode(s, StandardCharsets.UTF_8);
    }

    public static String encode(String s, String enc) throws UnsupportedEncodingException {
        Objects.requireNonNull(enc, "charsetName");
        try {
            return encode(s, Charset.forName(enc));
        } catch (IllegalCharsetNameException | UnsupportedCharsetException ex) {
            throw new UnsupportedEncodingException(enc);
        }
    }

    public static String encode(String s, Charset charset) {
        Objects.requireNonNull(s, "s");
        Objects.requireNonNull(charset, "charset");
        StringBuilder out = new StringBuilder(s.length());
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (isSafe(c)) {
                out.append(c);
                i++;
            } else if (c == ' ') {
                out.append('+');
                i++;
            } else {
                int start = i;
                while (i < n && !isSafe(s.charAt(i)) && s.charAt(i) != ' ') i++;
                byte[] bytes = s.substring(start, i).getBytes(charset);
                for (byte b : bytes) {
                    out.append('%');
                    out.append(HEX[(b >>> 4) & 0x0F]);
                    out.append(HEX[b & 0x0F]);
                }
            }
        }
        return out.toString();
    }

    private static boolean isSafe(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9')
                || c == '-' || c == '_' || c == '.' || c == '*';
    }
}
