package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/** A compound's own codec (CompoundTag.CODEC), and NbtOps' tags made again by other ops. */
final class CompoundCodecProbe {
    private CompoundCodecProbe() {}

    private static CompoundTag full() {
        CompoundTag c = new CompoundTag();
        c.putByte("b", (byte) -3);
        c.putShort("s", (short) 300);
        c.putInt("i", 70000);
        c.putLong("l", 1L << 40);
        c.putFloat("f", 2.5f);
        c.putDouble("d", -1e10);
        c.putString("t", "text \"quoted\"");
        c.putByteArray("ba", new byte[] {0, -1, 7});
        c.putIntArray("ia", new int[] {5, -6});
        c.putLongArray("la", new long[] {1L << 50});
        ListTag list = new ListTag();
        list.add(StringTag.valueOf("one"));
        list.add(StringTag.valueOf("two"));
        c.put("list", list);
        c.put("empty", new ListTag());
        CompoundTag inner = new CompoundTag();
        inner.putBoolean("yes", true);
        c.put("inner", inner);
        return c;
    }

    private static String shown(DataResult<?> r) {
        return r.result() + " " + r.error().map(DataResult.Error::message) + " " + r.lifecycle();
    }

    static void run() {
        DynamicOps<Tag> registry = GameProbe.registries().createSerializationContext(NbtOps.INSTANCE);
        for (DynamicOps<Tag> ops : List.of(NbtOps.INSTANCE, registry)) {
            String on = ops == NbtOps.INSTANCE ? "NbtOps" : "RegistryOps";
            p("compound codec " + on, () -> {
                CompoundTag c = full(), other = new CompoundTag();
                other.putString("already", "there");
                other.putInt("i", 1);
                DataResult<Tag> written = CompoundTag.CODEC.encodeStart(ops, c);
                var read = CompoundTag.CODEC.parse(ops, c);
                return shown(written) + (written.result().get() == c) + written.result().get().equals(c) + " | " + shown(CompoundTag.CODEC.encode(c, ops, other)) + other + " | "
                        + shown(CompoundTag.CODEC.encode(c, ops, StringTag.valueOf("x"))) + " | " + shown(read) + (read.result().get() == c) + read.result().get().equals(c) + " | " + shown(CompoundTag.CODEC.decode(ops, c))
                        + " | " + shown(CompoundTag.CODEC.parse(ops, StringTag.valueOf("x"))) + " | " + shown(CompoundTag.CODEC.parse(ops, new ListTag())) + " | " + shown(CompoundTag.CODEC.parse(ops, ops.empty())) + " | "
                        + shown(CompoundTag.CODEC.encodeStart(ops, new CompoundTag())) + " " + shown(CompoundTag.CODEC.fieldOf("in").codec().encodeStart(ops, c));
            });
            p("tags converted by " + on, () -> {
                CompoundTag c = full();
                StringBuilder b = new StringBuilder();
                for (String key : new java.util.TreeSet<>(c.getAllKeys())) {
                    Tag to = NbtOps.INSTANCE.convertTo(ops, c.get(key));
                    b.append(key).append(' ').append(to).append(' ').append(to.getClass().getSimpleName()).append(' ').append(to == c.get(key)).append(' ').append(to.equals(c.get(key))).append(", ");
                }
                return b.append(ops.convertTo(NbtOps.INSTANCE, c).equals(c)).append(ops.convertTo(NbtOps.INSTANCE, c) == c);
            });
        }
        p("compound codec text", () -> CompoundTag.CODEC.toString());
    }
}
