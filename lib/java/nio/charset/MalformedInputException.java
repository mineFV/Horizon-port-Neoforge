package java.nio.charset;

/** The model of java.nio.charset.MalformedInputException. */
public class MalformedInputException extends CharacterCodingException {
    private final int inputLength;

    public MalformedInputException(int inputLength) {
        this.inputLength = inputLength;
    }

    public int getInputLength() {
        return inputLength;
    }

    @Override
    public String getMessage() {
        return "Input length = ".concat(Integer.toString(inputLength));
    }
}
