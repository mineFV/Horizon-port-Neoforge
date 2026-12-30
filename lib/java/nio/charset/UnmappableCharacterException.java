package java.nio.charset;

/** The model of java.nio.charset.UnmappableCharacterException. */
public class UnmappableCharacterException extends CharacterCodingException {
    private final int inputLength;

    public UnmappableCharacterException(int inputLength) {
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
