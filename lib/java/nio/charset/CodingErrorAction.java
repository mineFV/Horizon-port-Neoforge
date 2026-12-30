package java.nio.charset;

/** The model of java.nio.charset.CodingErrorAction. */
public class CodingErrorAction {
    public static final CodingErrorAction IGNORE = new CodingErrorAction("IGNORE");
    public static final CodingErrorAction REPLACE = new CodingErrorAction("REPLACE");
    public static final CodingErrorAction REPORT = new CodingErrorAction("REPORT");

    private final String label;

    private CodingErrorAction(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
