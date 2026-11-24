package net.minecraft.nbt;

/**
 * The stand-in for the game's NbtOps: the one object a codec is given to write NBT or read it, whose text is "NBT"
 * (observed). Codecs don't encode nor decode yet (game/README.md): what it does for them isn't here.
 */
public class NbtOps implements com.mojang.serialization.DynamicOps<Tag> {
    public static final NbtOps INSTANCE = new NbtOps();

    protected NbtOps() {}

    @Override
    public String toString() {
        return "NBT";
    }
}
