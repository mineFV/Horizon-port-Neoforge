package org.example.openlib;

/** Concrete generic subclass of {@link AbstractProcessor}, generating javac bridge methods. */
public class StringProcessor extends AbstractProcessor<String, Integer> {
    private final int scale;

    public StringProcessor(String prefix, int scale) {
        super(prefix);
        this.scale = scale;
    }

    @Override
    public Integer transform(String input) {
        return input == null ? -1 : input.length() * scale;
    }
}
