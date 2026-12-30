package java.util;

/** The model of java.util.Formattable. */
public interface Formattable {
    void formatTo(Formatter formatter, int flags, int width, int precision);
}
