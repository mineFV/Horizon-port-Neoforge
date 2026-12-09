package net.minecraft.world.level.block.state.properties;

import java.util.Collection;
import java.util.Optional;

/**
 * The stand-in for the game's IntegerProperty: the numbers from its least to its most, named by their digits (observed:
 * FluidProbe, a flowing fluid's level).
 */
public class IntegerProperty extends Property<Integer> {
    private final java.util.Set<Integer> values = new java.util.LinkedHashSet<>();

    protected IntegerProperty(String name, int min, int max) {
        super(name, Integer.class);
        if (min < 0) throw new IllegalArgumentException("Min value of " + name + " must be 0 or greater");
        if (max <= min) throw new IllegalArgumentException("Max value of " + name + " must be greater than min (" + min + ")");
        for (int i = min; i <= max; i++) values.add(i);
    }

    public static IntegerProperty create(String name, int min, int max) {
        return new IntegerProperty(name, min, max);
    }

    @Override
    public Collection<Integer> getPossibleValues() {
        return values;
    }

    /** Observed: a number in its range, written as Integer.parseInt reads it; anything else, none. */
    @Override
    public Optional<Integer> getValue(String text) {
        try {
            int n = Integer.parseInt(text);
            return values.contains(n) ? Optional.of(n) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    @Override
    public String getName(Integer value) {
        return value.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof IntegerProperty other && super.equals(other) && values.equals(other.values);
    }

    /** Observed: 31 times Property's, plus its values' (a set's: their sum). */
    @Override
    public int generateHashCode() {
        return 31 * super.generateHashCode() + values.hashCode();
    }
}
