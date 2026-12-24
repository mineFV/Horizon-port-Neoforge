package horizonneo.probe;

import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/**
 * The network's codecs made of others: with which of them they write, in what order, what a buffer then gives read one value at a time, and what they give back. The stand-ins' buffers hold values, not
 * bytes: what is asked here is only what both say, a number, a text, a UUID.
 */
final class StreamCodecProbe {
    private StreamCodecProbe() {}

    record Four(int number, String text, Optional<Long> some, List<Boolean> all) {}

    enum Kind { LOW, MID, HIGH }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    private static FriendlyByteBuf buffer() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }

    /** One that says when it writes and when it reads. */
    private static StreamCodec<FriendlyByteBuf, String> said(String name, StringBuilder b) {
        return StreamCodec.of((buffer, value) -> {
            b.append(name).append("<").append(value).append(' ');
            ByteBufCodecs.STRING_UTF8.encode(buffer, value);
        }, buffer -> {
            String value = ByteBufCodecs.STRING_UTF8.decode(buffer);
            b.append(name).append(">").append(value).append(' ');
            return value;
        });
    }

    private static Object failing(Supplier<Object> call) {
        try {
            return call.get();
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    static void run() {
        StreamCodec<FriendlyByteBuf, Four> four = StreamCodec.composite(ByteBufCodecs.VAR_INT, Four::number, ByteBufCodecs.STRING_UTF8, Four::text, ByteBufCodecs.optional(ByteBufCodecs.VAR_LONG), Four::some,
                ByteBufCodecs.BOOL.apply(ByteBufCodecs.list()), Four::all, Four::new);
        for (Four one : List.of(new Four(300, "a\u00e9", Optional.of(-5L), List.of(true, false, true)), new Four(-1, "", Optional.empty(), List.of()))) {
            p("a codec of four " + one.number(), () -> {
                FriendlyByteBuf buffer = buffer();
                four.encode(buffer, one);
                Four back = four.decode(buffer);
                four.encode(buffer, one);
                StringBuilder b = new StringBuilder().append(back.equals(one)).append(back.all().getClass().getSimpleName()).append(' ');
                b.append(buffer.readVarInt()).append(' ').append(ByteBufCodecs.STRING_UTF8.decode(buffer)).append(' ');
                boolean some = buffer.readBoolean();
                b.append(some).append(some ? buffer.readVarLong() : 0).append(' ');
                int n = buffer.readVarInt();
                b.append(n);
                for (int i = 0; i < n; i++) b.append(buffer.readBoolean());
                return b;
            });
        }
        p("the order of a codec of six", () -> {
            StringBuilder b = new StringBuilder();
            StreamCodec<FriendlyByteBuf, List<String>> six = StreamCodec.composite(said("a", b), l -> l.get(0), said("b", b), l -> l.get(1), said("c", b), l -> l.get(2), said("d", b), l -> l.get(3),
                    said("e", b), l -> l.get(4), said("f", b), l -> l.get(5), (u, v, w, x, y, z) -> List.of(u, v, w, x, y, z));
            FriendlyByteBuf buffer = buffer();
            six.encode(buffer, List.of("1", "2", "3", "4", "5", "6"));
            return b.append(six.decode(buffer));
        });
        p("the order of a codec of seven", () -> {
            StringBuilder b = new StringBuilder();
            StreamCodec<FriendlyByteBuf, List<String>> seven = NeoForgeStreamCodecs.composite(said("a", b), l -> l.get(0), said("b", b), l -> l.get(1), said("c", b), l -> l.get(2), said("d", b), l -> l.get(3),
                    said("e", b), l -> l.get(4), said("f", b), l -> l.get(5), said("g", b), l -> l.get(6), (t, u, v, w, x, y, z) -> List.of(t, u, v, w, x, y, z));
            FriendlyByteBuf buffer = buffer();
            seven.encode(buffer, List.of("1", "2", "3", "4", "5", "6", "7"));
            return b.append(seven.decode(buffer));
        });
        p("codecs of one, two, three and five", () -> {
            StringBuilder b = new StringBuilder();
            FriendlyByteBuf buffer = buffer();
            StreamCodec<FriendlyByteBuf, String> one = StreamCodec.composite(said("a", b), s -> s + "!", s -> "[" + s + "]");
            StreamCodec<FriendlyByteBuf, String> two = StreamCodec.composite(said("a", b), s -> s + "!", said("b", b), s -> s + "?", (x, y) -> x + y);
            StreamCodec<FriendlyByteBuf, String> three = StreamCodec.composite(said("a", b), s -> s + "!", said("b", b), s -> s + "?", said("c", b), s -> s, (x, y, z) -> x + y + z);
            StreamCodec<FriendlyByteBuf, String> five = StreamCodec.composite(said("a", b), s -> s + "!", said("b", b), s -> s + "?", said("c", b), s -> s, said("d", b), s -> s, said("e", b), s -> s, (v, w, x, y, z) -> v + w + x + y + z);
            for (StreamCodec<FriendlyByteBuf, String> codec : List.of(one, two, three, five)) {
                codec.encode(buffer, "k");
                b.append(codec.decode(buffer)).append("; ");
            }
            return b;
        });
        p("codecs of a member, mapped, by kind, of one value", () -> {
            StringBuilder b = new StringBuilder();
            FriendlyByteBuf buffer = buffer();
            StreamCodec<FriendlyByteBuf, String> member = StreamCodec.ofMember((value, out) -> out.writeVarInt(value.length()), in -> "x".repeat(in.readVarInt()));
            member.encode(buffer, "abc");
            b.append(member.decode(buffer)).append(' ');
            StreamCodec<FriendlyByteBuf, Integer> mapped = said("m", b).map(Integer::parseInt, n -> "" + n);
            mapped.encode(buffer, 42);
            b.append(mapped.decode(buffer) + 1).append(' ');
            StreamCodec<FriendlyByteBuf, Object> kinds = said("k", b).dispatch(o -> o instanceof String ? "text" : "number", k -> k.equals("text") ? said("t", b) : mapped);
            kinds.encode(buffer, "word");
            kinds.encode(buffer, 7);
            b.append(kinds.decode(buffer)).append(' ').append(kinds.decode(buffer)).append(' ');
            StreamCodec<FriendlyByteBuf, String> unit = StreamCodec.unit("only");
            unit.encode(buffer, "only");
            b.append(unit.decode(buffer)).append(' ').append(failing(() -> {
                unit.encode(buffer, "other");
                return "taken";
            })).append(' ');
            boolean[] made = {false};
            StreamCodec<FriendlyByteBuf, String> lazy = NeoForgeStreamCodecs.lazy(() -> {
                made[0] = true;
                return said("l", b);
            });
            b.append(made[0]);
            lazy.encode(buffer, "late");
            return b.append(made[0]).append(lazy.decode(buffer));
        });
        p("codecs of many", () -> {
            StringBuilder b = new StringBuilder();
            FriendlyByteBuf buffer = buffer();
            StreamCodec<FriendlyByteBuf, ArrayList<Integer>> many = ByteBufCodecs.collection(n -> {
                b.append("room for ").append(n).append(' ');
                return new ArrayList<>();
            }, ByteBufCodecs.VAR_INT, 3);
            many.encode(buffer, new ArrayList<>(List.of(5, 6, 7)));
            b.append(many.decode(buffer)).append(' ').append(failing(() -> {
                many.encode(buffer, new ArrayList<>(List.of(1, 2, 3, 4)));
                return "taken";
            })).append(' ');
            FriendlyByteBuf other = buffer();
            other.writeVarInt(4);
            b.append(failing(() -> many.decode(other))).append(' ');
            StreamCodec<FriendlyByteBuf, LinkedHashMap<String, Integer>> map = ByteBufCodecs.map(n -> {
                b.append("room for ").append(n).append(' ');
                return new LinkedHashMap<>();
            }, said("key", b), ByteBufCodecs.VAR_INT);
            FriendlyByteBuf third = buffer();
            map.encode(third, new LinkedHashMap<>(Map.of("one", 1)));
            b.append(map.decode(third)).append(' ');
            third.writeCollection(List.of(8, 9), ByteBufCodecs.VAR_INT);
            b.append(third.readVarInt()).append(third.readVarInt()).append(third.readVarInt()).append(' ');
            third.writeCollection(List.of(8, 9), ByteBufCodecs.VAR_INT);
            b.append(third.readList(ByteBufCodecs.VAR_INT)).append(' ');
            third.writeNullable(null, ByteBufCodecs.VAR_INT);
            third.writeNullable(3, ByteBufCodecs.VAR_INT);
            b.append(third.readNullable(ByteBufCodecs.VAR_INT)).append(third.readBoolean()).append(third.readVarInt());
            return b;
        });
        p("numbers for values, places and names", () -> {
            StringBuilder b = new StringBuilder();
            FriendlyByteBuf buffer = buffer();
            StreamCodec<io.netty.buffer.ByteBuf, Kind> by = kinds();
            by.encode(buffer, Kind.HIGH);
            b.append(buffer.readVarInt());
            buffer.writeEnum(Kind.MID);
            b.append(buffer.readVarInt());
            StreamCodec<FriendlyByteBuf, Kind> kind = NeoForgeStreamCodecs.enumCodec(Kind.class);
            kind.encode(buffer, Kind.HIGH);
            b.append(buffer.readVarInt());
            buffer.writeVarInt(1);
            b.append(buffer.readEnum(Kind.class)).append(' ');
            buffer.writeUUID(new UUID(1, 2));
            b.append(UUIDUtil.STREAM_CODEC.decode(buffer)).append(' ');
            UUIDUtil.STREAM_CODEC.encode(buffer, new UUID(3, 4));
            b.append(buffer.readUUID()).append(' ');
            buffer.writeBlockPos(new BlockPos(1, -2, 3));
            BlockPos at = BlockPos.STREAM_CODEC.decode(buffer);
            b.append(at.getX()).append(at.getY()).append(at.getZ()).append(' ');
            buffer.writeResourceKey(net.minecraft.world.level.Level.NETHER);
            b.append(ResourceLocation.STREAM_CODEC.decode(buffer)).append(' ');
            ResourceLocation.STREAM_CODEC.encode(buffer, ResourceLocation.parse("a:b"));
            return b.append(dimension(buffer).location());
        });
        p("written to an array and read again", () -> {
            byte[] bytes = net.neoforged.neoforge.common.util.FriendlyByteBufUtil.writeCustomData(buffer -> {
                buffer.writeVarInt(12);
                buffer.writeBoolean(true);
                buffer.writeVarLong(1L << 40);
            }, null);
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
            return buffer.readVarInt() + " " + buffer.readBoolean() + " " + buffer.readVarLong();
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static net.minecraft.resources.ResourceKey<?> dimension(FriendlyByteBuf buffer) {
        return buffer.readResourceKey((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.DIMENSION);
    }

    private static StreamCodec<io.netty.buffer.ByteBuf, Kind> kinds() {
        @SuppressWarnings("unchecked")
        StreamCodec<io.netty.buffer.ByteBuf, Kind> by = (StreamCodec<io.netty.buffer.ByteBuf, Kind>) (StreamCodec<?, Kind>) ByteBufCodecs.<Kind>idMapper(n -> Kind.values()[n], Kind::ordinal);
        return by;
    }
}
