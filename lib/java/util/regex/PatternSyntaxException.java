package java.util.regex;

/**
 * Unchecked exception thrown when a regular expression cannot be compiled.
 */
public class PatternSyntaxException extends IllegalArgumentException {
    private static final long serialVersionUID = -3864639126226059218L;

    private final String reason;
    private final String source;
    private final int position;

    public PatternSyntaxException(String desc, String regex, int index) {
        this.reason = desc;
        this.source = regex;
        this.position = index;
    }

    public int getIndex() {
        return position;
    }

    public String getDescription() {
        return reason;
    }

    public String getPattern() {
        return source;
    }

    @Override
    public String getMessage() {
        StringBuilder out = new StringBuilder();
        out.append(reason);
        if (position >= 0) {
            out.append(" near index ").append(position);
        }
        out.append('\n').append(source);
        if (source != null && position >= 0 && position < source.length()) {
            out.append('\n');
            for (int k = 0; k < position; k++) out.append(' ');
            out.append('^');
        }
        return out.toString();
    }
}
