package net.neoforged.neoforge.client.model.data;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/** The stand-in for NeoForge's ModelData: what a block entity tells its model to be drawn by, by property (observed: probe/ShownProbe). */
public final class ModelData {
    public static final ModelData EMPTY = builder().build();

    private final Map<ModelProperty<?>, Object> properties;

    private ModelData(Map<ModelProperty<?>, Object> properties) {
        this.properties = properties;
    }

    public Set<ModelProperty<?>> getProperties() {
        return Collections.unmodifiableSet(properties.keySet());
    }

    public boolean has(ModelProperty<?> property) {
        return properties.containsKey(property);
    }

    /** Null for one it hasn't. */
    @SuppressWarnings("unchecked")
    public <T> T get(ModelProperty<T> property) {
        return (T) properties.get(property);
    }

    /** What it says already, to say more. */
    public Builder derive() {
        return new Builder(this);
    }

    public static Builder builder() {
        return new Builder(null);
    }

    public static <T> ModelData of(ModelProperty<T> property, T value) {
        return builder().with(property, value).build();
    }

    /** The stand-in for ModelData.Builder. */
    public static final class Builder {
        private final Map<ModelProperty<?>, Object> properties = new IdentityHashMap<>();

        private Builder(ModelData parent) {
            if (parent != null) properties.putAll(parent.properties);
        }

        public <T> Builder with(ModelProperty<T> property, T value) {
            properties.put(property, value);
            return this;
        }

        public ModelData build() {
            return new ModelData(new IdentityHashMap<>(properties));
        }
    }
}
