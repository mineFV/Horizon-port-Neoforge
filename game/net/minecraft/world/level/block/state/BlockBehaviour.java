package net.minecraft.world.level.block.state;

import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.level.block.Block;

/**
 * The stand-in for the game's BlockBehaviour: a block's properties, kept as given. What they mean in the world is
 * Horizon's, from the facts `dump` read in NeoForge (the content mod), not from these.
 */
public abstract class BlockBehaviour implements FeatureElement {
    protected final Properties properties;

    protected BlockBehaviour(Properties properties) {
        this.properties = properties;
    }

    /**
     * What a block does when a neighbour changes: nothing, unless the block says otherwise (observed,
     * probe/BlockItemProbe.java, neighbours: a state's handleNeighborChanged runs it and returns, given no level).
     */
    protected void neighborChanged(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block neighborBlock, net.minecraft.core.BlockPos neighborPos, boolean movedByPiston) {}

    /** An event of its own (Level.blockEvent: a chest's lid, a bell) reaches it: not taken, unless the block says otherwise (observed: BlockItemProbe). */
    protected boolean triggerEvent(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int id, int param) {
        return false;
    }

    /** Observed (probe/InventoryProbe.java): a block does nothing with an item, and is then used without one. */
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
        return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** A player uses it with nothing in hand that takes the use: nothing (observed: MenuProbe). */
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.phys.BlockHitResult hitResult) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /**
     * What a block does once another state stands in its place, the level already holding it: its block entity goes when
     * the new state's block is another one (Level.removeBlockEntity), nothing for another state of its own, nor for a
     * state without a block entity (observed in a server with a recording block, probe/RemovalProbe.java). A block's own
     * override runs in its place, and calls this.
     */
    protected void onRemove(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.hasBlockEntity() && !state.is(newState.getBlock())) level.removeBlockEntity(pos);
    }

    /** The redstone power a block gives that way: none, unless the block says otherwise (observed: probe/BlockItemProbe.java, signals). */
    protected int getSignal(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return 0;
    }

    protected boolean isSignalSource(BlockState state) {
        return false;
    }

    /**
     * How far one hit of a player takes the block's breaking: a player's mining is Horizon's (its tools, effects and the
     * block's hardness in the world), so the game's own answer refuses; a block's own override runs.
     */
    protected float getDestroyProgress(BlockState state, net.minecraft.world.entity.player.Player player, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        throw new UnsupportedOperationException("a player's mining of a block (its destroy progress) isn't modelled (horizon-port-neoforge)");
    }

    /** Its states' fluid: none, unless the block says otherwise (observed). */
    protected net.minecraft.world.level.material.FluidState getFluidState(BlockState state) {
        return net.minecraft.world.level.material.Fluids.EMPTY.defaultFluidState();
    }

    /**
     * The stand-in for BlockBehaviour.Properties: a builder; each setter gives it back (observed). What they set is kept,
     * not read: what a block does in the world is Horizon's, from `dump`'s facts.
     */
    public static class Properties {
        float destroyTime;
        float explosionResistance;
        java.util.function.Function<BlockState, net.minecraft.world.level.material.MapColor> mapColor;

        Properties() {}

        public Properties mapColor(net.minecraft.world.level.material.MapColor color) {
            mapColor = state -> color;
            return this;
        }

        public Properties mapColor(net.minecraft.world.item.DyeColor color) {
            return mapColor(color.getMapColor());
        }

        StateArgumentPredicate<net.minecraft.world.entity.EntityType<?>> isValidSpawn;
        StatePredicate isSuffocating;
        StatePredicate isViewBlocking;
        /** What lightLevel gave, or no light from any state, not even one looked at (observed: probe/LightProbe.java). */
        java.util.function.ToIntFunction<BlockState> lightEmission = state -> 0;
        net.minecraft.world.level.block.state.properties.NoteBlockInstrument instrument;
        net.minecraft.world.level.material.PushReaction pushReaction;
        boolean noCollission, noOcclusion, noLootTable, liquid, replaceable, dynamicShape, requiresCorrectToolForDrops, isAir;
        net.minecraft.world.level.block.SoundType soundType;
        /** The block of the game's whose properties these copy, which aren't known: its states refuse what they'd tell. */
        String horizonUnknown;

        public Properties sound(net.minecraft.world.level.block.SoundType soundType) {
            this.soundType = soundType;
            return this;
        }

        /**
         * Observed (probe/BlockItemProbe.java, legacy): a copy of a block's properties, which its states answer as the
         * block's do. A block of the game's (but air) has properties that aren't known: so has the copy.
         */
        public static Properties ofLegacyCopy(BlockBehaviour block) {
            Properties from = block.properties;
            if (block instanceof net.minecraft.world.level.block.Block b && b.horizonOther()) {
                if (!BlockStateBase.AIR.contains(String.valueOf(b.horizonId()))) {
                    Properties unknown = new Properties();
                    unknown.horizonUnknown = String.valueOf(b);
                    return unknown;
                }
                from = BlockStateBase.AIR_PROPERTIES;
            }
            Properties copy = new Properties();
            copy.destroyTime = from.destroyTime;
            copy.explosionResistance = from.explosionResistance;
            copy.mapColor = from.mapColor;
            copy.isValidSpawn = from.isValidSpawn;
            copy.isSuffocating = from.isSuffocating;
            copy.isViewBlocking = from.isViewBlocking;
            copy.lightEmission = from.lightEmission;
            copy.instrument = from.instrument;
            copy.pushReaction = from.pushReaction;
            copy.noCollission = from.noCollission;
            copy.noOcclusion = from.noOcclusion;
            copy.noLootTable = from.noLootTable;
            copy.liquid = from.liquid;
            copy.replaceable = from.replaceable;
            copy.dynamicShape = from.dynamicShape;
            copy.requiresCorrectToolForDrops = from.requiresCorrectToolForDrops;
            copy.isAir = from.isAir;
            copy.soundType = from.soundType;
            copy.horizonUnknown = from.horizonUnknown;
            return copy;
        }

        public Properties air() {
            isAir = true;
            return this;
        }

        public Properties isSuffocating(StatePredicate predicate) {
            isSuffocating = predicate;
            return this;
        }

        public Properties isViewBlocking(StatePredicate predicate) {
            isViewBlocking = predicate;
            return this;
        }

        public Properties lightLevel(java.util.function.ToIntFunction<BlockState> light) {
            lightEmission = light;
            return this;
        }

        public Properties instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument instrument) {
            this.instrument = instrument;
            return this;
        }

        public Properties pushReaction(net.minecraft.world.level.material.PushReaction reaction) {
            pushReaction = reaction;
            return this;
        }

        public Properties noCollission() {
            noCollission = true;
            return this;
        }

        public Properties noOcclusion() {
            noOcclusion = true;
            return this;
        }

        public Properties noLootTable() {
            noLootTable = true;
            return this;
        }

        public Properties liquid() {
            liquid = true;
            return this;
        }

        public Properties replaceable() {
            replaceable = true;
            return this;
        }

        public Properties dynamicShape() {
            dynamicShape = true;
            return this;
        }

        public Properties requiresCorrectToolForDrops() {
            requiresCorrectToolForDrops = true;
            return this;
        }

        /** Kept, not asked (spawning is Horizon's). */
        public Properties isValidSpawn(StateArgumentPredicate<net.minecraft.world.entity.EntityType<?>> predicate) {
            isValidSpawn = predicate;
            return this;
        }

        public Properties mapColor(java.util.function.Function<BlockState, net.minecraft.world.level.material.MapColor> color) {
            mapColor = color;
            return this;
        }

        public static Properties of() {
            return new Properties();
        }

        public Properties strength(float destroyTime, float explosionResistance) {
            this.destroyTime = destroyTime;
            this.explosionResistance = Math.max(0.0F, explosionResistance);
            return this;
        }

        public Properties strength(float strength) {
            return strength(strength, strength);
        }
    }

    /** The stand-in for BlockBehaviour.StatePredicate: a test of a state where it is. */
    @FunctionalInterface
    public interface StatePredicate {
        boolean test(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos);
    }

    /** The stand-in for BlockBehaviour.StateArgumentPredicate: a test of a state where it is, with an argument. */
    @FunctionalInterface
    public interface StateArgumentPredicate<A> {
        boolean test(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, A argument);
    }

    /** The stand-in for BlockBehaviour.BlockStateBase: a state of a block. */
    public abstract static class BlockStateBase extends StateHolder<Block, BlockState> {
        protected BlockStateBase(Block owner, java.util.Map<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> values) {
            super(owner, values);
        }

        public Block getBlock() {
            return owner;
        }

        public boolean is(net.minecraft.tags.TagKey<Block> tag) {
            return getBlock().builtInRegistryHolder().is(tag);
        }

        public boolean is(Block block) {
            return owner == block;
        }

        /** Observed (probe/LightProbe.java): whether the holder's value is its block; the holder is asked nothing else. */
        public boolean is(net.minecraft.core.Holder<Block> holder) {
            return owner == holder.value();
        }

        /** Observed (probe/LightProbe.java): whether the key is its block's in the blocks' registry. */
        public boolean is(net.minecraft.resources.ResourceKey<Block> key) {
            return owner.builtInRegistryHolder().is(key);
        }

        /** Observed (probe/BlockItemProbe.java, progress): its block's getDestroyProgress, given this state and the rest as they come. */
        public float getDestroyProgress(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return getBlock().getDestroyProgress((BlockState) this, player, level, pos);
        }

        /** Observed (probe/RemovalProbe.java): its block's onRemove, given this state and the rest as they come. */
        public void onRemove(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState newState, boolean movedByPiston) {
            getBlock().onRemove((BlockState) this, level, pos, newState, movedByPiston);
        }

        /** Observed (probe/BlockItemProbe.java): its block's triggerEvent, given this state and the rest as they come. */
        public boolean triggerEvent(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int id, int param) {
            return getBlock().triggerEvent((BlockState) this, level, pos, id, param);
        }

        /** Its block's useItemOn, given this state, where the player's hand is and the rest as they come (observed: probe/InventoryProbe.java). */
        public net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player,
                net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
            return getBlock().useItemOn(stack, (BlockState) this, level, hitResult.getBlockPos(), player, hand, hitResult);
        }

        /** Its block's useWithoutItem, given this state, where the player's hand is and the rest as they come (observed: MenuProbe). */
        public net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hitResult) {
            return getBlock().useWithoutItem((BlockState) this, level, hitResult.getBlockPos(), player, hitResult);
        }

        /** Observed (probe/BlockItemProbe.java, neighbours): its block's neighborChanged, given this state and the rest as they come. */
        public void handleNeighborChanged(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, Block neighborBlock, net.minecraft.core.BlockPos neighborPos, boolean movedByPiston) {
            getBlock().neighborChanged((BlockState) this, level, pos, neighborBlock, neighborPos, movedByPiston);
        }

        public net.minecraft.core.Holder<Block> getBlockHolder() {
            return owner.builtInRegistryHolder();
        }

        public java.util.stream.Stream<net.minecraft.tags.TagKey<Block>> getTags() {
            return owner.builtInRegistryHolder().tags();
        }

        /**
         * Its block's properties: the mod's own blocks' as it set them; of the game's blocks only air's are known (the
         * game's air blocks, observed in a server: air, cave_air, void_air), the others' refused.
         */
        private Properties own(String what) {
            if (owner.horizonOther()) {
                if (AIR.contains(String.valueOf(owner.horizonId()))) return AIR_PROPERTIES;
                throw new UnsupportedOperationException(what + " of " + owner + " isn't known: a block of the game's or of another mod's (horizon-port-neoforge)");
            }
            if (owner.properties.horizonUnknown != null) {
                throw new UnsupportedOperationException(what + " of " + owner + " isn't known: its properties copy those of " + owner.properties.horizonUnknown
                        + ", a block of the game's (horizon-port-neoforge)");
            }
            return owner.properties;
        }

        static final java.util.Set<String> AIR = java.util.Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air");
        static final Properties AIR_PROPERTIES = Properties.of().noCollission().noLootTable().air().replaceable();

        /** Whether it is of a block of the game's or of another mod's (but air), which Horizon answers for (HorizonGameBlocks). */
        private boolean others() {
            return owner.horizonOther() && !AIR.contains(String.valueOf(owner.horizonId()));
        }

        /** What Horizon's world says of it ("stateinfo"), at a place; refused when no world answers. */
        private String said(int at, String what) {
            String[] said = net.minecraft.world.level.block.HorizonGameBlocks.said((BlockState) this);
            if (said == null) own(what);
            return said[at];
        }

        /** Observed: its block's say; a block of the game's by the rules its states follow (HorizonGameBlocks.fluid). */
        public net.minecraft.world.level.material.FluidState getFluidState() {
            if (others()) return net.minecraft.world.level.block.HorizonGameBlocks.fluid((BlockState) this);
            own("its fluid");
            return owner.getFluidState((BlockState) this);
        }

        /** Observed (`standins --horizon-src`): Properties.air(); of the game's blocks, the three airs alone (essais' explore BlockFluids). */
        public boolean isAir() {
            if (others()) return false;
            return own("whether it is air").isAir;
        }

        /**
         * Observed: whether its block makes block entities. A block of the game's or of another mod's (but air) has one
         * as Horizon's world says (Block.horizonHasBlockEntity): what NeoForge's capability lookup asks of a machine's
         * every neighbour (BlockCapability.getCapability).
         */
        public boolean hasBlockEntity() {
            if (owner.horizonOther() && !AIR.contains(String.valueOf(owner.horizonId()))) return owner.horizonHasBlockEntity();
            own("whether it has a block entity");
            return owner instanceof net.minecraft.world.level.block.EntityBlock;
        }

        /** Observed: its block's destroy time, wherever it is; Horizon's for a block of its game's. */
        public float getDestroySpeed(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            if (others()) return Float.intBitsToFloat(Integer.parseInt(said(1, "its destroy speed")));
            return own("its destroy speed").destroyTime;
        }

        /** Observed: Properties.liquid(); of the game's blocks, water, lava and a bubble column alone. */
        public boolean liquid() {
            if (others()) return net.minecraft.world.level.block.HorizonGameBlocks.liquid((BlockState) this);
            return own("whether it is a liquid").liquid;
        }

        /** Observed: unless Properties.noOcclusion() or noCollission(). */
        public boolean canOcclude() {
            Properties p = own("whether it occludes");
            return !p.noOcclusion && !p.noCollission;
        }

        /** Observed: Properties.replaceable(); Horizon's for a block of its game's. */
        public boolean canBeReplaced() {
            if (others()) return said(0, "whether it can be replaced").equals("true");
            return own("whether it can be replaced").replaceable;
        }

        /** Whether a fluid takes its place, any fluid: observed on each of the game's states (HorizonGameBlocks.fluidReplaces); a mod's own block's, by how solid it is, isn't modelled. */
        public boolean canBeReplaced(net.minecraft.world.level.material.Fluid fluid) {
            if (canBeReplaced()) return true;
            if (!others()) return isAirBlock();
            return net.minecraft.world.level.block.HorizonGameBlocks.fluidReplaces(getBlock());
        }

        /** Air is there to be replaced; another of the mod's own isn't known. */
        private boolean isAirBlock() {
            if (isAir()) return true;
            throw world("whether a fluid takes the place of a mod's block state");
        }

        /** Observed (probe/LightProbe.java): its properties' light (lightLevel), none when none was given; not its block's own in the world. */
        public int getLightEmission() {
            if (others()) return Integer.parseInt(said(2, "its light"));
            Properties p = own("its light");
            return p.lightEmission.applyAsInt((BlockState) this);
        }

        /** What depends on the world around it is Horizon's: asking the stand-in says so. */
        private static UnsupportedOperationException world(String what) {
            return new UnsupportedOperationException(what + " in the world isn't modelled (horizon-port-neoforge)");
        }

        public boolean isSolidRender(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            throw world("whether a block state renders solid");
        }

        public boolean isRedstoneConductor(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            // Horizon answers for the block that is at a place, by its state alone: where it isn't there, for the same state beside (Mekanism asks
            // whether its neighbour's passes power on at its own place).
            if (level instanceof net.minecraft.world.level.Level) {
                if (level.getBlockState(pos) == (Object) this) return net.minecraft.world.level.HorizonWorld.conducts(pos);
                for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
                    if (level.getBlockState(pos.relative(side)) == (Object) this) return net.minecraft.world.level.HorizonWorld.conducts(pos.relative(side));
                }
            }
            throw world("whether a block state that isn't there conducts redstone");
        }

        public boolean isFaceSturdy(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) {
            throw world("whether a block state's face is sturdy");
        }

        /**
         * What it gives that way of itself: a mod's block says so; one of the game's as Horizon has it, where it is there and conducts no
         * redstone (what the level gives there is then the block's own).
         */
        public int getSignal(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
            if (!owner.horizonOther()) return owner.getSignal((BlockState) this, level, pos, direction);
            if (!others()) return 0;
            if (!(level instanceof net.minecraft.world.level.Level l) || isRedstoneConductor(level, pos)) throw world("the signal of a block that conducts redstone, or isn't the one there,");
            return l.getSignal(pos, direction);
        }

        public boolean isSignalSource() {
            if (!owner.horizonOther()) return owner.isSignalSource((BlockState) this);
            if (!others()) return false;
            throw world("whether a block gives a signal");
        }

        public boolean canSurvive(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos) {
            throw world("whether a block state survives");
        }

        /** Shapes are a block's in the world, Horizon's (from `dump`'s facts): asking the stand-in says so. */
        private static UnsupportedOperationException shapes() {
            return new UnsupportedOperationException("a block state's shapes aren't modelled (horizon-port-neoforge)");
        }

        public net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            throw shapes();
        }

        public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            throw shapes();
        }

        public net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            throw shapes();
        }

        public net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            throw shapes();
        }

        public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            throw shapes();
        }

        public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos,
                net.minecraft.world.phys.shapes.CollisionContext context) {
            throw shapes();
        }

        public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos,
                net.minecraft.world.phys.shapes.CollisionContext context) {
            throw shapes();
        }

        public net.minecraft.world.phys.shapes.VoxelShape getVisualShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos,
                net.minecraft.world.phys.shapes.CollisionContext context) {
            throw shapes();
        }

    }
}
