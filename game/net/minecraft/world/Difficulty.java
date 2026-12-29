package net.minecraft.world;

import java.util.function.IntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

/** The stand-in for the game's Difficulty (observed: probe/WiringProbe). */
public enum Difficulty implements StringRepresentable {
    PEACEFUL(0, "peaceful"), EASY(1, "easy"), NORMAL(2, "normal"), HARD(3, "hard");

    public static final StringRepresentable.EnumCodec<Difficulty> CODEC = StringRepresentable.fromEnum(Difficulty::values);
    private static final IntFunction<Difficulty> BY_ID = ByIdMap.continuous(Difficulty::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    private final int id;
    private final String key;

    Difficulty(int id, String key) {
        this.id = id;
        this.key = key;
    }

    public int getId() {
        return id;
    }

    public Component getDisplayName() {
        return Component.translatable("options.difficulty." + key);
    }

    public Component getInfo() {
        return Component.translatable("options.difficulty." + key + ".info");
    }

    public static Difficulty byId(int id) {
        return BY_ID.apply(id);
    }

    public static Difficulty byName(String name) {
        return CODEC.byName(name);
    }

    public String getKey() {
        return key;
    }

    @Override
    public String getSerializedName() {
        return key;
    }
}
