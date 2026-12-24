package com.mojang.brigadier.context;

import java.util.Map;

/** The stand-in for Brigadier's CommandContext: who runs a command, and what its arguments are, by their names, as Horizon's dispatcher read them (HorizonCommands). */
public class CommandContext<S> {
    private final S source;
    private final String input;
    private final Map<String, Object> arguments;

    /** Not Brigadier's: its own takes what it read of the line. */
    public CommandContext(S source, String input, Map<String, Object> arguments) {
        this.source = source;
        this.input = input;
        this.arguments = arguments;
    }

    public S getSource() {
        return source;
    }

    public String getInput() {
        return input;
    }

    @SuppressWarnings("unchecked")
    public <V> V getArgument(String name, Class<V> clazz) {
        Object value = arguments.get(name);
        if (value == null) throw new IllegalArgumentException("No such argument '" + name + "' exists on this command");
        boolean fits = clazz.isInstance(value) || clazz == double.class && value instanceof Double || clazz == int.class && value instanceof Integer || clazz == boolean.class && value instanceof Boolean;
        if (!fits) throw new IllegalArgumentException("Argument '" + name + "' is defined as " + value.getClass().getSimpleName() + ", not " + clazz);
        return (V) value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof CommandContext<?> other && arguments.equals(other.arguments) && source.equals(other.source);
    }

    @Override
    public int hashCode() {
        return 31 * source.hashCode() + arguments.hashCode();
    }
}
