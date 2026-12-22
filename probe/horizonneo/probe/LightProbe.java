package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * A block state's light: from its block's properties (getLightEmission), and in the world as NeoForge asks it
 * (IBlockStateExtension.getLightEmission, IBlockExtension's), given a getter of the probe's that records what it is asked
 * and an auxiliary light manager of its own; what NeoForge's getters' defaults give for that manager.
 */
final class LightProbe {
    private LightProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    /** An auxiliary light manager of the probe's: a light of its own everywhere, and what it was asked. */
    static final class Aux implements AuxiliaryLightManager {
        final int light;
        final java.util.List<String> asked = new java.util.ArrayList<>();

        Aux(int light) {
            this.light = light;
        }

        @Override
        public void setLightAt(BlockPos pos, int light) {
            asked.add("set " + pos + " " + light);
        }

        @Override
        public int getLightAt(BlockPos pos) {
            asked.add("get " + pos);
            return light;
        }

        @Override
        public String toString() {
            return "aux" + light;
        }
    }

    /** A getter that holds nothing and records what it is asked; its auxiliary light manager its own when given one. */
    static final class Asked implements BlockGetter {
        final Aux aux;
        final boolean own;
        /** Its chunk's auxiliary light manager its own, its position's NeoForge's default. */
        final boolean chunkOnly;
        final java.util.List<String> asked = new java.util.ArrayList<>();

        /** A getter keeping NeoForge's own auxiliary light defaults. */
        Asked() {
            this(null, false, false);
        }

        /** A getter answering the auxiliary light manager it is given (null: none). */
        Asked(Aux aux) {
            this(aux, true, false);
        }

        private Asked(Aux aux, boolean own, boolean chunkOnly) {
            this.aux = aux;
            this.own = own;
            this.chunkOnly = chunkOnly;
        }

        /** A getter answering the manager it is given for a chunk, NeoForge's default for a position. */
        static Asked chunkOnly(Aux aux) {
            return new Asked(aux, true, true);
        }

        @Override
        public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(BlockPos pos) {
            asked.add("entity " + pos);
            return null;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            asked.add("state " + pos);
            return BlockItemProbe.WITH.get().defaultBlockState();
        }

        @Override
        public net.minecraft.world.level.material.FluidState getFluidState(BlockPos pos) {
            asked.add("fluid " + pos);
            return net.minecraft.world.level.material.Fluids.EMPTY.defaultFluidState();
        }

        @Override
        public int getHeight() {
            asked.add("height");
            return 384;
        }

        @Override
        public int getMinBuildHeight() {
            asked.add("min");
            return -64;
        }

        @Override
        public AuxiliaryLightManager getAuxLightManager(BlockPos pos) {
            if (!own || chunkOnly) return BlockGetter.super.getAuxLightManager(pos);
            asked.add("aux " + pos);
            return aux;
        }

        @Override
        public AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
            if (!own) return BlockGetter.super.getAuxLightManager(pos);
            asked.add("aux chunk " + pos);
            return aux;
        }

        @Override
        public String toString() {
            return own ? (chunkOnly ? "chunkgetter(" : "getter(") + aux + ")" : "getter";
        }
    }

    /** The properties a block was made with (a protected field). */
    static BlockBehaviour.Properties properties(Block block) {
        try {
            java.lang.reflect.Field f = BlockBehaviour.class.getDeclaredField("properties");
            f.setAccessible(true);
            return (BlockBehaviour.Properties) f.get(block);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static java.lang.reflect.Field field() {
        try {
            java.lang.reflect.Field f = BlockBehaviour.Properties.class.getDeclaredField("lightEmission");
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    static java.util.function.ToIntFunction<BlockState> light(java.lang.reflect.Field held, BlockBehaviour.Properties of) {
        try {
            return (java.util.function.ToIntFunction<BlockState>) held.get(of);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void run() {
        BlockPos at = new BlockPos(3, 70, -5);
        p("light aux defaults", () -> {
            Asked plain = new Asked();
            String a = t(() -> plain.getAuxLightManager(at)), b = t(() -> plain.getAuxLightManager(new ChunkPos(at)));
            return a + " " + b + " " + plain.asked;
        });
        p("light aux chunk", () -> {
            Aux six = new Aux(6);
            Asked g = Asked.chunkOnly(six), none = Asked.chunkOnly(null);
            String a = t(() -> g.getAuxLightManager(at)), b = t(() -> none.getAuxLightManager(at)), c = t(() -> g.getAuxLightManager(new ChunkPos(at)));
            return a + " " + g.asked + " " + six.asked + " " + b + " " + none.asked + " " + c;
        });
        p("light aux remove", () -> {
            Aux aux = new Aux(5);
            aux.removeLightAt(at);
            return aux.asked;
        });
        java.util.List<DeferredBlock<Block>> blocks = java.util.List.of(BlockItemProbe.WITH, BlockItemProbe.BRIGHT, BlockItemProbe.LAMP, BlockItemProbe.DYNAMIC);
        for (DeferredBlock<Block> block : blocks) {
            p("light " + block.getId(), () -> {
                BlockState s = block.get().defaultBlockState();
                BlockItemProbe.LIT.clear();
                StringBuilder b = new StringBuilder().append(s.getLightEmission()).append(' ').append(BlockItemProbe.LIT).append(' ');
                BlockItemProbe.LIT.clear();
                b.append(s.hasDynamicLightEmission()).append(' ').append(BlockItemProbe.LIT).append(' ');
                BlockItemProbe.LIT.clear();
                b.append(block.get().hasDynamicLightEmission(s)).append(' ').append(BlockItemProbe.LIT).append(' ');
                BlockItemProbe.LIT.clear();
                b.append(BlockItemProbe.LIT).append(' ');
                Asked[] getters = {new Asked(), new Asked(null), new Asked(new Aux(6)), new Asked(new Aux(12)), new Asked(new Aux(0)), Asked.chunkOnly(new Aux(7)), Asked.chunkOnly(null)};
                for (Asked g : getters) {
                    BlockItemProbe.LIT.clear();
                    b.append(g).append(": ").append(t(() -> s.getLightEmission(g, at))).append(' ').append(g.asked).append(' ')
                            .append(g.aux == null ? "-" : g.aux.asked).append(' ').append(BlockItemProbe.LIT).append(" | ");
                }
                BlockItemProbe.LIT.clear();
                b.append(t(() -> s.getLightEmission(null, at))).append(' ').append(BlockItemProbe.LIT).append(' ');
                Asked direct = new Asked(new Aux(6));
                BlockItemProbe.LIT.clear();
                b.append(t(() -> block.get().getLightEmission(s, direct, at))).append(' ').append(direct.asked).append(' ').append(BlockItemProbe.LIT);
                return b;
            });
        }
        // The function a block's properties hold, which NeoForge lets a mod read through its access transformer (Mekanism
        // adds its own light to it: BlockStateHelper): the one there is when none was given, asked of no state at all.
        p("light properties", () -> {
            java.lang.reflect.Field held = field();
            java.util.function.ToIntFunction<BlockState> mine = s -> 7;
            BlockBehaviour.Properties none = BlockBehaviour.Properties.of(), given = BlockBehaviour.Properties.of().lightLevel(mine);
            java.util.function.ToIntFunction<BlockState> a = light(held, none), b = light(held, BlockBehaviour.Properties.of());
            return a.applyAsInt(null) + " " + a.applyAsInt(blocks.get(0).get().defaultBlockState()) + " " + (a == b) + " " + (light(held, given) == mine) + " "
                    + (light(held, BlockBehaviour.Properties.ofLegacyCopy(BlockItemProbe.BRIGHT.get())) == light(held, properties(BlockItemProbe.BRIGHT.get()))) + " "
                    + light(held, given.lightLevel(null)) + " " + light(held, BlockBehaviour.Properties.ofLegacyCopy(blocks.get(0).get())).applyAsInt(null);
        });
        // A server's level, as Mekanism's fluid tank asks it of its own state (its block entity's checkLight).
        p("light level", () -> {
            net.minecraft.server.level.ServerLevel level = GameProbe.level();
            StringBuilder b = new StringBuilder();
            for (DeferredBlock<Block> block : blocks) {
                BlockItemProbe.LIT.clear();
                BlockState s = block.get().defaultBlockState();
                b.append(t(() -> s.getLightEmission(level, at))).append(' ').append(BlockItemProbe.LIT.size()).append(' ');
            }
            return b;
        });
        // Whether a state is a holder's block: what the holder is asked (Mekanism's teleporter asks its frame).
        for (DeferredBlock<Block> block : blocks) {
            BlockState s = block.get().defaultBlockState();
            p("state is holder " + block.getId(), () -> {
                StringBuilder b = new StringBuilder();
                for (Block value : new Block[] {block.get(), blocks.get(0).get(), null}) {
                    java.util.List<String> asked = new java.util.ArrayList<>();
                    @SuppressWarnings("unchecked") net.minecraft.core.Holder<Block> holder = (net.minecraft.core.Holder<Block>) java.lang.reflect.Proxy.newProxyInstance(LightProbe.class.getClassLoader(),
                            new Class<?>[] {net.minecraft.core.Holder.class}, (on, method, given) -> {
                                asked.add(method.getName());
                                return method.getName().equals("value") ? value : null;
                            });
                    b.append(s.is(holder)).append(asked).append(' ');
                }
                for (DeferredBlock<Block> other : blocks) b.append(s.is(other)).append(s.is(other.getKey())).append(' ');
                net.minecraft.core.Holder<Block> none = null;
                net.minecraft.resources.ResourceKey<Block> noKey = null;
                return b.append(s.is(s.getBlockHolder())).append(' ').append(t(() -> s.is(none))).append(' ').append(t(() -> s.is(noKey)));
            });
        }
        p("light air", () -> {
            BlockState air = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("air")).defaultBlockState();
            Asked g = new Asked(null);
            return air.getLightEmission() + " " + t(() -> air.getLightEmission(g, at)) + " " + g.asked + " " + air.hasDynamicLightEmission();
        });
    }
}
