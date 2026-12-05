package horizonneo.probe;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;

/**
 * A codec's ops over the game's registries (createSerializationContext), as GameProbe observes the rest (see there): the
 * stand-ins are asked with what their bridge gives a block entity's load and save, the game with the server's
 * registries. Each is new, and equal to the others of the same ops and registries.
 */
final class OpsProbe {
    private OpsProbe() {}

    static void run() {
        HolderLookup.Provider r = GameProbe.registries();
        p("serialization context", () -> {
            RegistryOps<Tag> a = r.createSerializationContext(NbtOps.INSTANCE), b = r.createSerializationContext(NbtOps.INSTANCE);
            RegistryOps<Tag> c = RegistryOps.create(NbtOps.INSTANCE, r);
            return a.getClass().getName() + " " + (a == b) + " " + a.equals(b) + " " + b.equals(a) + " " + (a.hashCode() == b.hashCode()) + " " + a.equals(c)
                    + " " + a.equals(null) + " " + a.equals(NbtOps.INSTANCE) + " " + NbtOps.INSTANCE.equals(a) + " " + (a instanceof net.minecraft.resources.DelegatingOps)
                    + " " + a.toString().startsWith(a.getClass().getName() + "@") + " " + (a.hashCode() == NbtOps.INSTANCE.hashCode() * 31 + r.hashCode());
        });
        p("serialization context ops", () -> {
            RegistryOps<Tag> a = r.createSerializationContext(NbtOps.INSTANCE);
            Object mb = a.mapBuilder(), lb = a.listBuilder();
            return mb.getClass().getName() + " " + (a.mapBuilder().ops() == NbtOps.INSTANCE) + " " + (a.mapBuilder().ops() == a) + " " + lb.getClass().getName() + " "
                    + (a.listBuilder().ops() == NbtOps.INSTANCE) + " " + (a.listBuilder().ops() == a)
                    + " " + a.empty() + " " + a.compressMaps() + " " + a.createNumeric(3) + " " + a.getNumberValue(net.minecraft.nbt.StringTag.valueOf("x")) + " " + a.emptyList()
                    + " " + a.emptyMap() + " " + a.remove(net.minecraft.nbt.StringTag.valueOf("x"), "a");
        });
        p("serialization context codecs", () -> {
            RegistryOps<Tag> a = r.createSerializationContext(NbtOps.INSTANCE);
            com.mojang.serialization.Codec<java.util.List<Long>> longs = com.mojang.serialization.Codec.LONG.listOf();
            com.mojang.serialization.Codec<Integer> field = com.mojang.serialization.Codec.INT.fieldOf("n").codec();
            return longs.encodeStart(a, java.util.List.of(1L, 2L)) + " " + longs.parse(a, longs.encodeStart(a, java.util.List.of(3L)).getOrThrow()) + " " + field.encodeStart(a, 4)
                    + " " + field.parse(a, field.encodeStart(a, 5).getOrThrow()) + " " + field.parse(a, net.minecraft.nbt.IntTag.valueOf(1)) + " " + net.minecraft.core.Direction.CODEC.encodeStart(a, net.minecraft.core.Direction.SOUTH);
        });
        p("serialization context builders", () -> {
            RegistryOps<Tag> a = r.createSerializationContext(NbtOps.INSTANCE);
            net.minecraft.nbt.CompoundTag prefix = new net.minecraft.nbt.CompoundTag();
            prefix.putInt("z", 9);
            Object one = a.mapBuilder().add("a", net.minecraft.nbt.IntTag.valueOf(1)).add("b", a.createString("x")).build(a.empty());
            Object two = a.mapBuilder().add("a", net.minecraft.nbt.IntTag.valueOf(1)).build(prefix);
            Object errors = a.mapBuilder().add("a", com.mojang.serialization.DataResult.error(() -> "bad a")).add("b", com.mojang.serialization.DataResult.error(() -> "bad b", net.minecraft.nbt.IntTag.valueOf(2))).build(a.empty());
            Object half = a.mapBuilder().add("a", com.mojang.serialization.DataResult.error(() -> "half", net.minecraft.nbt.IntTag.valueOf(7))).add("b", net.minecraft.nbt.IntTag.valueOf(2)).build(a.empty());
            Object keys = a.mapBuilder().add(net.minecraft.nbt.IntTag.valueOf(5), net.minecraft.nbt.IntTag.valueOf(1)).add("c", net.minecraft.nbt.IntTag.valueOf(3)).build(a.empty());
            Object prefixes = a.mapBuilder().add("a", net.minecraft.nbt.IntTag.valueOf(1)).build(net.minecraft.nbt.IntTag.valueOf(3));
            Object again = a.mapBuilder().add("a", net.minecraft.nbt.IntTag.valueOf(1)).add("a", net.minecraft.nbt.IntTag.valueOf(2)).build(a.empty());
            Object list = a.listBuilder().add(net.minecraft.nbt.IntTag.valueOf(1)).add(com.mojang.serialization.DataResult.error(() -> "e")).build(a.empty());
            Object pairs = a.mapBuilder().add(com.mojang.serialization.DataResult.error(() -> "k"), com.mojang.serialization.DataResult.error(() -> "v")).add(com.mojang.serialization.DataResult.success(a.createString("q")), com.mojang.serialization.DataResult.success(net.minecraft.nbt.IntTag.valueOf(4))).build(a.empty());
            Object three = a.mapBuilder().add(com.mojang.serialization.DataResult.success(a.createString("k1")), com.mojang.serialization.DataResult.error(() -> "e1"))
                    .add(com.mojang.serialization.DataResult.success(a.createString("k2")), com.mojang.serialization.DataResult.error(() -> "e2"))
                    .add(com.mojang.serialization.DataResult.success(a.createString("k3")), com.mojang.serialization.DataResult.error(() -> "e3")).build(a.empty());
            Object nbtThree = NbtOps.INSTANCE.mapBuilder().add(com.mojang.serialization.DataResult.success(a.createString("k1")), com.mojang.serialization.DataResult.error(() -> "e1"))
                    .add(com.mojang.serialization.DataResult.success(a.createString("k2")), com.mojang.serialization.DataResult.error(() -> "e2")).build(a.empty());
            return one + " " + two + " " + prefix + " " + errors + " " + half + " " + keys + " " + prefixes + " " + again + " " + list + " " + pairs + " " + three + " " + nbtThree;
        });
        p("serialization context lookup", () -> {
            RegistryOps<Tag> a = r.createSerializationContext(NbtOps.INSTANCE), b = r.createSerializationContext(NbtOps.INSTANCE);
            Object l = a.lookupProvider;
            return l.getClass().getName() + " " + (l == b.lookupProvider) + " " + l.equals(b.lookupProvider) + " " + (l.hashCode() == r.hashCode())
                    + " " + (((RegistryOps.HolderLookupAdapter) l).lookupProvider == r) + " " + l.equals(new RegistryOps.HolderLookupAdapter(r)) + " " + l.equals(null)
                    + " " + l.equals(r) + " " + l.toString().startsWith(l.getClass().getName() + "@");
        });
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
