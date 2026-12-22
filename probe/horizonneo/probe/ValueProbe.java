package horizonneo.probe;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import it.unimi.dsi.fastutil.bytes.ByteConsumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * The game's small value classes and enums, as GameProbe observes the rest: chunk positions (packed, hashed, written,
 * their bounds, regions and distances, on coordinates at random and at the ints' bounds), what an interaction came to,
 * a two-block block's halves and a bed's parts, and fastutil's consumer of booleans.
 */
final class ValueProbe {
    private ValueProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    /** What a chunk position says of itself, in one text. */
    static String chunk(ChunkPos c) {
        return c + " " + c.x + " " + c.z + " " + c.toLong() + " " + c.hashCode() + " " + ChunkPos.hash(c.x, c.z) + " " + c.getMinBlockX() + " " + c.getMinBlockZ() + " " + c.getMaxBlockX()
                + " " + c.getMaxBlockZ() + " " + c.getMiddleBlockX() + " " + c.getMiddleBlockZ() + " " + c.getBlockX(3) + " " + c.getBlockZ(-7) + " " + c.getRegionX() + " " + c.getRegionZ()
                + " " + c.getRegionLocalX() + " " + c.getRegionLocalZ() + " " + c.getWorldPosition() + " " + ChunkPos.getX(c.toLong()) + " " + ChunkPos.getZ(c.toLong());
    }

    /** BlockStateProperties' halves and parts (it needs the game's registries: in a server only). */
    static void properties() {
        p("block half properties", () -> new StringBuilder().append(BlockStateProperties.OPEN).append(' ').append(BlockStateProperties.DOUBLE_BLOCK_HALF).append(' ')
                .append(BlockStateProperties.BED_PART).append(' ').append(BlockStateProperties.DOUBLE_BLOCK_HALF.getPossibleValues()).append(BlockStateProperties.BED_PART.getValue("foot"))
                .append(BlockStateProperties.BED_PART.getValue("x")).append(BlockStateProperties.OPEN.getName()).append(BlockStateProperties.DOUBLE_BLOCK_HALF.getValueClass().getName())
                .append(' ').append(BlockStateProperties.DOUBLE_BLOCK_HALF == BlockStateProperties.DOUBLE_BLOCK_HALF));
    }

    static void run() {
        int[] edges = {0, 1, -1, 15, 16, -16, -17, 31, 32, -33, 1875066, -1875066, 134217727, -134217728, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (int x : edges) {
            p("chunk pos " + x, () -> {
                StringBuilder b = new StringBuilder();
                for (int z : edges) b.append(chunk(new ChunkPos(x, z))).append(" | ");
                return b;
            });
        }
        p("chunk pos random", () -> {
            java.util.Random r = new java.util.Random(11);
            long h = 1;
            for (int i = 0; i < 20000; i++) {
                ChunkPos c = new ChunkPos(r.nextInt(), r.nextInt());
                ChunkPos d = new ChunkPos(r.nextInt(2000) - 1000, r.nextInt(2000) - 1000);
                h = 31 * h + chunk(c).hashCode();
                h = 31 * h + chunk(d).hashCode();
                h = 31 * h + c.getChessboardDistance(d) + 7L * c.distanceSquared(d) + 13L * d.distanceSquared(c.toLong()) + 17L * d.getChessboardDistance(c.x, c.z);
            }
            return h;
        });
        p("chunk pos made", () -> {
            StringBuilder b = new StringBuilder();
            for (int v : new int[] {0, 15, 16, -1, -16, -17, 29999999, -29999999}) {
                BlockPos pos = new BlockPos(v, v / 3, -v);
                b.append(new ChunkPos(pos)).append(ChunkPos.asLong(pos)).append(' ').append(ChunkPos.asLong(v, -v)).append(' ').append(new ChunkPos(ChunkPos.asLong(v, -v))).append(' ');
            }
            ChunkPos a = new ChunkPos(3, -4);
            return b.append(ChunkPos.INVALID_CHUNK_POS).append(' ').append(ChunkPos.ZERO).append(' ').append(ChunkPos.REGION_SIZE).append(ChunkPos.REGION_MAX_INDEX).append(' ')
                    .append(a.equals(new ChunkPos(3, -4))).append(a.equals(new ChunkPos(-4, 3))).append(a.equals("[3, -4]")).append(a.equals(null)).append(' ')
                    .append(new ChunkPos(-1L)).append(new ChunkPos(Long.MIN_VALUE)).append(new ChunkPos(0x0000000100000002L));
        });
        p("tests on three", () -> {
            StringBuilder b = new StringBuilder();
            net.neoforged.neoforge.common.util.TriPredicate<Integer, String, Object> yes = (i, s, o) -> b.append('y').append(i) != null, no = (i, s, o) -> b.append('n').append(s) == null;
            for (var test : java.util.List.of(yes, no, yes.negate(), no.negate(), yes.and(no), no.and(yes), yes.or(no), no.or(yes), yes.and(yes), no.or(no), yes.and(no).negate().or(no))) {
                b.append('=').append(test.test(3, "s", null)).append(' ');
            }
            b.append(FastutilProbe.t(() -> yes.and(null))).append(' ').append(FastutilProbe.t(() -> no.and(null))).append(' ').append(FastutilProbe.t(() -> yes.or(null)));
            net.neoforged.neoforge.common.util.TriPredicate<Integer, String, Object> stops = (i, s, o) -> {
                throw new IllegalStateException("stops");
            };
            return b.append(' ').append(FastutilProbe.t(() -> yes.or(stops).test(1, "a", 2))).append(FastutilProbe.t(() -> no.and(stops).test(1, "a", 2))).append(FastutilProbe.t(() -> yes.and(stops).test(1, "a", 2)));
        });
        p("lazy", () -> {
            int[] runs = {0, 0};
            net.neoforged.neoforge.common.util.Lazy<String> lazy = net.neoforged.neoforge.common.util.Lazy.of(() -> "made" + ++runs[0]);
            net.neoforged.neoforge.common.util.Lazy<String> nothing = net.neoforged.neoforge.common.util.Lazy.of(() -> {
                runs[1]++;
                return null;
            });
            StringBuilder b = new StringBuilder().append(runs[0]).append(lazy.get()).append(lazy.get()).append(runs[0]).append(' ');
            lazy.invalidate();
            b.append(lazy.get()).append(runs[0]).append(' ');
            for (int i = 0; i < 2; i++) {
                try {
                    b.append(nothing.get());
                } catch (IllegalStateException e) {
                    // Its message ends with the supplier's text, a lambda's, which changes from run to run.
                    b.append(e.getMessage(), 0, e.getMessage().indexOf(':') + 1);
                }
            }
            b.append(runs[1]).append(' ').append(lazy instanceof java.util.function.Supplier);
            String ofNull;
            try {
                net.neoforged.neoforge.common.util.Lazy<String> broken = net.neoforged.neoforge.common.util.Lazy.of(null);
                try {
                    broken.get();
                    ofNull = "gets";
                } catch (NullPointerException e) {
                    ofNull = "npe on get";
                }
            } catch (NullPointerException e) {
                ofNull = "npe on of";
            }
            return b.append(' ').append(ofNull);
        });
        p("nbt ops", () -> net.minecraft.nbt.NbtOps.INSTANCE + " " + (net.minecraft.nbt.NbtOps.INSTANCE == net.minecraft.nbt.NbtOps.INSTANCE) + " "
                + (net.minecraft.nbt.NbtOps.INSTANCE instanceof com.mojang.serialization.DynamicOps) + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ATTACHMENT_TYPES);
        p("neoforge registry keys", () -> net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS + " "
                + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS
                + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES
                + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.HOLDER_SET_TYPES + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.INGREDIENT_TYPES
                + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.CONDITION_CODECS
                + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS + " " + net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.STRUCTURE_MODIFIERS);
        p("dispense behaviours", () -> net.minecraft.core.dispenser.DispenseItemBehavior.NOOP.dispense(null, null) + " "
                + (new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() instanceof net.minecraft.core.dispenser.DispenseItemBehavior));
        p("interaction results", () -> {
            StringBuilder b = new StringBuilder();
            for (InteractionResult r : InteractionResult.values()) b.append(r).append(r.ordinal()).append(r.consumesAction()).append(r.shouldSwing()).append(r.indicateItemUse()).append(' ');
            return b.append(InteractionResult.sidedSuccess(true)).append(InteractionResult.sidedSuccess(false)).append(InteractionResult.valueOf("PASS"));
        });
        p("block halves", () -> {
            StringBuilder b = new StringBuilder();
            for (DoubleBlockHalf h : DoubleBlockHalf.values()) b.append(h.name()).append(h).append(h.getSerializedName()).append(h.getDirectionToOther()).append(h.getOtherHalf()).append(' ');
            for (BedPart h : BedPart.values()) b.append(h.name()).append(h).append(h.getSerializedName()).append(' ');
            return b;
        });
        p("boolean consumer", () -> {
            StringBuilder b = new StringBuilder();
            BooleanConsumer c = v -> b.append(v ? 'T' : 'F');
            c.accept(true);
            c.accept(Boolean.FALSE);
            c.andThen((BooleanConsumer) v -> b.append(v ? 't' : 'f')).accept(true);
            c.andThen((java.util.function.Consumer<Boolean>) v -> b.append('<').append(v).append('>')).accept(false);
            String npe;
            try {
                c.accept((Boolean) null);
                npe = "no";
            } catch (NullPointerException e) {
                npe = "npe";
            }
            String after;
            try {
                c.andThen((BooleanConsumer) null);
                after = "no";
            } catch (NullPointerException e) {
                after = "npe";
            }
            return b + " " + npe + " " + after;
        });
        p("byte consumer", () -> {
            StringBuilder b = new StringBuilder();
            ByteConsumer c = v -> b.append(v).append(';');
            c.accept((byte) -7);
            c.accept(Byte.valueOf((byte) 99));
            for (int v : new int[] {-128, 0, 127, 128, -129, 255, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
                try {
                    c.accept(v);
                } catch (IllegalArgumentException e) {
                    b.append('[').append(e.getMessage()).append(']');
                }
            }
            java.util.function.IntConsumer ints = c;
            try {
                ints.accept(1000);
            } catch (IllegalArgumentException e) {
                b.append("{int ").append(e.getMessage()).append('}');
            }
            b.append(" | ");
            c.andThen((ByteConsumer) v -> b.append('b').append(v).append(' ')).accept((byte) -1);
            c.andThen((java.util.function.IntConsumer) v -> b.append('i').append(v).append(' ')).accept((byte) -2);
            c.andThen((java.util.function.IntConsumer) (ByteConsumer) v -> b.append('B').append(v).append(' ')).accept((byte) 3);
            c.andThen((java.util.function.Consumer<Byte>) v -> b.append('<').append(v).append('>')).accept(Byte.valueOf((byte) 4));
            Object back = ints.andThen(v -> b.append('j').append(v).append(' '));
            ((java.util.function.IntConsumer) back).accept(5);
            b.append(back instanceof ByteConsumer);
            String errors = "";
            for (Runnable r : new Runnable[] {
                () -> c.accept((Byte) null),
                () -> c.andThen((ByteConsumer) null),
                () -> c.andThen((java.util.function.IntConsumer) null),
                () -> ((java.util.function.IntConsumer) back).accept(-300),
            }) {
                try {
                    r.run();
                    errors += " none";
                } catch (NullPointerException e) {
                    errors += " npe";
                } catch (IllegalArgumentException e) {
                    errors += " " + e.getMessage();
                }
            }
            return b + errors;
        });
    }
}
