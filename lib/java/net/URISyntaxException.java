package java.net;

/** The model of java.net.URISyntaxException. */
public class URISyntaxException extends Exception {
    private final String input;
    private final int index;

    public URISyntaxException(String input, String reason, int index) {
        super(reason);
        if (input == null || reason == null) throw new NullPointerException();
        if (index < -1) throw new IllegalArgumentException();
        this.input = input;
        this.index = index;
    }

    public URISyntaxException(String input, String reason) {
        this(input, reason, -1);
    }

    public String getInput() { return input; }

    public String getReason() { return super.getMessage(); }

    public int getIndex() { return index; }

    @Override
    public String getMessage() {
        StringBuilder b = new StringBuilder(getReason());
        if (index > -1) b.append(" at index ").append(index);
        b.append(": ").append(input);
        return b.toString();
    }
}
