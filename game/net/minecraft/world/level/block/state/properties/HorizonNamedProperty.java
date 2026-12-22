package net.minecraft.world.level.block.state.properties;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Not the game's: a property of a block of the game's whose values this model has no constants for (a stair's shape, an
 * axis), by the words of its values. No mod names one: it is there to be kept, and written back.
 */
public final class HorizonNamedProperty extends Property<String> {
    private final Set<String> values;

    private HorizonNamedProperty(String name, List<String> values) {
        super(name, String.class);
        this.values = new LinkedHashSet<>(values);
    }

    public static HorizonNamedProperty create(String name, List<String> values) {
        return new HorizonNamedProperty(name, values);
    }

    @Override
    public Collection<String> getPossibleValues() {
        return values;
    }

    @Override
    public Optional<String> getValue(String text) {
        return values.contains(text) ? Optional.of(text) : Optional.empty();
    }

    @Override
    public String getName(String value) {
        return value;
    }
}
