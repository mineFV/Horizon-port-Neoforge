package net.minecraft.network.chat;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.component.HorizonCarried;
import net.minecraft.nbt.Tag;

/**
 * Not the game's: a text of a stack of Horizon's (its name, a line of its lore) that says more than this model reads, or
 * says it otherwise than it would write it: what it could read, and the data it came from, written back as they were.
 */
public final class HorizonCarriedText extends MutableComponent {
    private final Tag data;

    private HorizonCarriedText(Component read, Tag data) {
        super(read.getContents(), new ArrayList<>(read.getSiblings()), read.getStyle());
        this.data = data;
    }

    /** Contents that can't be told: their plain text refuses (HorizonText). */
    private record Unread(Tag data) implements ComponentContents {
        @Override
        public String toString() {
            return "unread{" + data + "}";
        }
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof HorizonCarriedText t && data.equals(t.data) && super.equals(other);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * A text as Minecraft 26.3 saves it in a stack: as NBT by its structure (where 1.21.1 saves its JSON in a string), a
     * plain one as its string. What this model would write otherwise is kept beside what it reads of it.
     */
    public static final Codec<Component> LATER = new Codec<>() {
        @Override
        public <T> DataResult<Pair<Component, T>> decode(DynamicOps<T> ops, T input) {
            Component read;
            try {
                Optional<Component> made = ComponentSerialization.CODEC.parse(ops, input).result();
                if (made.isPresent() && input.equals(ComponentSerialization.CODEC.encodeStart(ops, made.get()).result().orElse(null))) return DataResult.success(Pair.of(made.get(), ops.empty()));
                read = made.orElse(null);
            } catch (UnsupportedOperationException e) {
                read = null;
            }
            Tag data = HorizonCarried.tag(input);
            return DataResult.success(Pair.of(new HorizonCarriedText(read != null ? read : MutableComponent.create(new Unread(data)), data), ops.empty()));
        }

        @Override
        public <T> DataResult<T> encode(Component input, DynamicOps<T> ops, T prefix) {
            return input instanceof HorizonCarriedText t ? DataResult.success(HorizonCarried.write(ops, t.data)) : ComponentSerialization.CODEC.encode(input, ops, prefix);
        }
    };
}
