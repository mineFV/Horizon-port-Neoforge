package net.minecraft.world.level.block.state;

import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.level.block.Block;

/**
 * The stand-in for the game's BlockBehaviour: a block's properties, kept as given. What they mean in the world is
 * Horizon's, from the facts `dump` read in NeoForge (the content mod), not from these.
 */
public abstract class BlockBehaviour implements FeatureElement {
    protected final Properties properties;

    @Override
    public net.minecraft.world.flag.FeatureFlagSet requiredFeatures() {
        return properties.requiredFeatures;
    }

    /** How it sounds: as a mod's own properties say, else as Horizon has it (the game's own; a mod's that says nothing: stone's). */
    protected net.minecraft.world.level.block.SoundType getSoundType(BlockState state) {
        return properties != null && properties.soundType != null ? properties.soundType : net.minecraft.world.level.block.HorizonGameBlocks.sound(state);
    }

    /** Not the game's: getSoundType, for the extension of NeoForge's. */
    public net.minecraft.world.level.block.SoundType horizonSound(BlockState state) {
        return getSoundType(state);
    }

    /** Of what its properties say, for its own class to read: those of a block that copies one of the game's are that one's, asked of Horizon where they are looked at. */
    protected final boolean hasCollision;
    protected final float explosionResistance;
    protected final boolean isRandomlyTicking;
    protected final net.minecraft.world.level.block.SoundType soundType;
    protected final float friction;
    protected final float speedFactor;
    protected final float jumpFactor;
    protected final boolean dynamicShape;

    protected BlockBehaviour(Properties properties) {
        this.properties = properties;
        this.hasCollision = !properties.noCollission;
        this.explosionResistance = properties.explosionResistance;
        this.isRandomlyTicking = properties.randomTicks;
        this.soundType = properties.soundType;
        this.friction = properties.friction;
        this.speedFactor = properties.speedFactor;
        this.jumpFactor = properties.jumpFactor;
        this.dynamicShape = properties.dynamicShape;
    }

    /**
     * What a block does when a neighbour changes: nothing, unless the block says otherwise (observed,
     * probe/BlockItemProbe.java, neighbours: a state's handleNeighborChanged runs it and returns, given no level).
     */
    protected void neighborChanged(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block neighborBlock, net.minecraft.core.BlockPos neighborPos, boolean movedByPiston) {
        // One of the game's own, whatever its class.
        if (this instanceof net.minecraft.world.level.block.Block block && block.horizonOther()) net.minecraft.world.level.block.HorizonGameBlocks.told(block, state, level, pos, neighborBlock, movedByPiston);
    }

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
    protected void onPlace(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState oldState, boolean movedByPiston) {}

    protected void onRemove(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.hasBlockEntity() && !state.is(newState.getBlock())) level.removeBlockEntity(pos);
    }

    /** The redstone power a block gives that way: none, unless the block says otherwise (observed: probe/BlockItemProbe.java, signals). */
    protected int getSignal(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return 0;
    }

    /** The power it gives a block it touches, through it: none (observed: SaysProbe), but what it says itself. */
    protected int getDirectSignal(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return 0;
    }

    /** Someone begins to break it: nothing (observed: SaysProbe). */
    protected void attack(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {}

    /** Whether comparators read it: no (observed: SaysProbe). */
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return false;
    }

    protected int getAnalogOutputSignal(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        return 0;
    }

    /** Turned: as it is (observed: SaysProbe). */
    protected BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        return state;
    }

    protected BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
        return state;
    }

    /** Whether its face there isn't drawn beside another: drawn (observed: SaysProbe). */
    protected boolean skipRendering(BlockState state, BlockState adjacentState, net.minecraft.core.Direction direction) {
        return false;
    }

    protected boolean isSignalSource(BlockState state) {
        return false;
    }

    /**
     * How far one hit of a player takes the block's breaking: a player's mining is Horizon's (its tools, effects and the
     * block's hardness in the world), so the game's own answer refuses, but 1, the whole of Horizon's, when Horizon asks how much of it the
     * mod leaves (HorizonBridge.breaking); a block's own override runs.
     */
    protected float getDestroyProgress(BlockState state, net.minecraft.world.entity.player.Player player, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        if (net.minecraft.world.item.HorizonItems.plays(0)) return 1.0F;
        throw new UnsupportedOperationException("a player's mining of a block (its destroy progress) isn't modelled (horizon-port-neoforge)");
    }

    /** Its states' fluid: none, unless the block says otherwise (observed). */
    protected net.minecraft.world.level.material.FluidState getFluidState(BlockState state) {
        return net.minecraft.world.level.material.Fluids.EMPTY.defaultFluidState();
    }

    /** What it becomes as one beside it changed: the same, when it says nothing of its own (observed: probe/PlacingProbe). */
    protected BlockState updateShape(BlockState state, net.minecraft.core.Direction direction, BlockState neighborState, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos neighborPos) {
        return state;
    }

    /** A tick it asked for: nothing. */
    protected void tick(BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {}

    /** Now and then, where its state ticks so (isRandomlyTicking): as Horizon's level says (says.rs). */
    protected void randomTick(BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {}

    protected boolean isRandomlyTicking(BlockState state) {
        return isRandomlyTicking;
    }

    /** Whether the sky's light goes down through it undimmed: not through a whole block, nor a fluid. */
    protected boolean propagatesSkylightDown(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return !net.minecraft.world.level.block.Block.isShapeFullBlock(state.getShape(level, pos)) && state.getFluidState().isEmpty();
    }

    /** Once broken, besides its drops: nothing; the game's own blocks', Horizon's (BlockStateBase). */
    protected void spawnAfterBreak(BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.item.ItemStack stack, boolean dropExperience) {}

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.Block> codec();

    /** Something is in it, each tick: nothing, unless its class says. */
    protected void entityInside(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {}

    /** What it opens: nothing, unless its class says. */
    protected net.minecraft.world.MenuProvider getMenuProvider(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        return null;
    }

    /** The codec of a block that is made of its properties alone: its kind's, which only the game's own data generators read. */
    public static <B extends net.minecraft.world.level.block.Block> com.mojang.serialization.MapCodec<B> simpleCodec(java.util.function.Function<Properties, B> factory) {
        return com.mojang.serialization.HorizonCodecs.gameMap("BlockBehaviour.simpleCodec");
    }

    public static <B extends net.minecraft.world.level.block.Block> com.mojang.serialization.codecs.RecordCodecBuilder<B, Properties> propertiesCodec() {
        return com.mojang.serialization.HorizonCodecs.<Properties>gameMap("BlockBehaviour.propertiesCodec").forGetter(block -> ((BlockBehaviour) block).properties);
    }

    /** Whether it may stay there: yes. */
    protected boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos) {
        return true;
    }

    /** Whether what is placed there takes its place: when it is replaceable, and it isn't its own item that is placed (observed). */
    protected boolean canBeReplaced(BlockState state, net.minecraft.world.item.context.BlockPlaceContext useContext) {
        return state.canBeReplaced() && (useContext.getItemInHand().isEmpty() || !useContext.getItemInHand().is(((net.minecraft.world.level.block.Block) this).asItem()));
    }

    /** How it is drawn: by its model, unless its class says. */
    protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return net.minecraft.world.level.block.RenderShape.MODEL;
    }

    /** Whether one that finds its way goes through it: on land or in the air, when it doesn't fill its place; in water, when water is there (observed: probe/ShownProbe). */
    protected boolean isPathfindable(BlockState state, net.minecraft.world.level.pathfinder.PathComputationType pathComputationType) {
        if (pathComputationType == net.minecraft.world.level.pathfinder.PathComputationType.WATER) return state.getFluidState().is(net.minecraft.tags.FluidTags.WATER);
        return !state.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
    }

    /** A projectile hits it (observed for one that is of no kind: nothing). Not modelled: what a target, a bell or a pot of the game's does of one of the mod's. */
    protected void onProjectileHit(net.minecraft.world.level.Level level, BlockState state, net.minecraft.world.phys.BlockHitResult hit, net.minecraft.world.entity.projectile.Projectile projectile) {}

    /** Blown up: what it drops, and what it becomes, as Horizon's explosions have it, which drops it there itself. */
    protected void onExplosionHit(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion, java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, net.minecraft.core.BlockPos> dropConsumer) {
        if (!state.isAir() && explosion.getBlockInteraction() != net.minecraft.world.level.Explosion.BlockInteraction.TRIGGER_BLOCK) net.minecraft.world.level.HorizonWorld.explodeBlock(level, pos, explosion);
    }

    // ---- shapes, when it says nothing of its own (observed: probe/PlacingProbe)

    /** A whole block. */
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    /** What it looks like, unless nothing meets it (Properties.noCollission). */
    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return properties.noCollission ? net.minecraft.world.phys.shapes.Shapes.empty() : state.getShape(level, pos);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return state.getShape(level, pos);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return getCollisionShape(state, level, pos, net.minecraft.world.phys.shapes.CollisionContext.empty());
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getVisualShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return getCollisionShape(state, level, pos, context);
    }

    /** Not the game's: whether its properties copy those of a block of the game's, which Horizon answers for. */
    protected final boolean horizonCopies() {
        return properties != null && properties.horizonFrom != null;
    }

    /** Not the game's: its properties' resistance to explosions. */
    protected final float horizonResistance() {
        return properties.explosionResistance;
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
        net.minecraft.world.flag.FeatureFlagSet requiredFeatures = net.minecraft.world.flag.FeatureFlags.VANILLA_SET;
        boolean noCollission, noOcclusion, noLootTable, liquid, replaceable, dynamicShape, requiresCorrectToolForDrops, isAir;
        net.minecraft.world.level.block.SoundType soundType;
        /**
         * The block of the game's whose properties these copy (its own aren't known here): what a block made of them says of itself is what Horizon says of that very block, which the package declares as NeoForge
         * had it (`dump`), what the mod set since the copy among it.
         */
        net.minecraft.world.level.block.Block horizonFrom;
        /** Whether the mod has said since what a piston does. */
        boolean horizonPushed;

        public Properties sound(net.minecraft.world.level.block.SoundType soundType) {
            this.soundType = soundType;
            return this;
        }

        /**
         * Observed (probe/BlockItemProbe.java, legacy): a copy of a block's properties, which its states answer as the
         * block's do. Those of a block of the game's (but air) are Horizon's to say (horizonFrom).
         */
        public static Properties ofLegacyCopy(BlockBehaviour block) {
            Properties from = block.properties;
            if (block instanceof net.minecraft.world.level.block.Block b && b.horizonOther()) {
                if (!BlockStateBase.AIR.contains(String.valueOf(b.horizonId()))) {
                    Properties theirs = new Properties();
                    theirs.horizonFrom = b;
                    return theirs;
                }
                from = BlockStateBase.AIR_PROPERTIES;
            }
            Properties copy = new Properties();
            copy.destroyTime = from.destroyTime;
            copy.explosionResistance = from.explosionResistance;
            copy.mapColor = from.mapColor;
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
            copy.requiredFeatures = from.requiredFeatures;
            copy.soundType = from.soundType;
            copy.horizonFrom = from.horizonFrom;
            copy.horizonPushed = from.horizonPushed;
            copy.randomTicks = from.randomTicks;
            copy.friction = from.friction;
            copy.speedFactor = from.speedFactor;
            copy.ignitedByLava = from.ignitedByLava;
            copy.forceSolidOff = from.forceSolidOff;
            copy.forceSolidOn = from.forceSolidOn;
            copy.offsetType = from.offsetType;
            copy.noTerrainParticles = from.noTerrainParticles;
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
            horizonPushed = true;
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

        boolean randomTicks, ignitedByLava, forceSolidOff, forceSolidOn, noTerrainParticles;
        float friction = 0.6F, speedFactor = 1.0F, jumpFactor = 1.0F;
        OffsetType offsetType = OffsetType.NONE;
        StatePredicate isRedstoneConductor, hasPostProcess, emissiveRendering;

        public Properties requiredFeatures(net.minecraft.world.flag.FeatureFlag... requiredFeatures) {
            this.requiredFeatures = net.minecraft.world.flag.FeatureFlags.REGISTRY.subset(requiredFeatures);
            return this;
        }

        /** Observed (essais' explore Particles2): as ofLegacyCopy, and what that one leaves out. */
        public static Properties ofFullCopy(BlockBehaviour block) {
            Properties copy = ofLegacyCopy(block), from = block.properties;
            copy.jumpFactor = from.jumpFactor;
            copy.isValidSpawn = from.isValidSpawn;
            copy.isSuffocating = from.isSuffocating;
            copy.isViewBlocking = from.isViewBlocking;
            copy.isRedstoneConductor = from.isRedstoneConductor;
            copy.hasPostProcess = from.hasPostProcess;
            copy.emissiveRendering = from.emissiveRendering;
            return copy;
        }

        public Properties destroyTime(float destroyTime) {
            this.destroyTime = destroyTime;
            return this;
        }

        public Properties explosionResistance(float explosionResistance) {
            this.explosionResistance = Math.max(0.0F, explosionResistance);
            return this;
        }

        public Properties instabreak() {
            return strength(0.0F);
        }

        /** Not the game's: what these say of one who walks on it. */
        public float horizonFriction() {
            return friction;
        }

        public float horizonSpeedFactor() {
            return speedFactor;
        }

        public float horizonJumpFactor() {
            return jumpFactor;
        }

        public Properties friction(float friction) {
            this.friction = friction;
            return this;
        }

        public Properties speedFactor(float speedFactor) {
            this.speedFactor = speedFactor;
            return this;
        }

        public Properties jumpFactor(float jumpFactor) {
            this.jumpFactor = jumpFactor;
            return this;
        }

        public Properties randomTicks() {
            randomTicks = true;
            return this;
        }

        public Properties ignitedByLava() {
            ignitedByLava = true;
            return this;
        }

        @Deprecated
        public Properties forceSolidOff() {
            forceSolidOff = true;
            return this;
        }

        public Properties forceSolidOn() {
            forceSolidOn = true;
            return this;
        }

        public Properties noTerrainParticles() {
            noTerrainParticles = true;
            return this;
        }

        public Properties offsetType(OffsetType offsetType) {
            this.offsetType = offsetType;
            return this;
        }

        public Properties isRedstoneConductor(StatePredicate isRedstoneConductor) {
            this.isRedstoneConductor = isRedstoneConductor;
            return this;
        }

        public Properties hasPostProcess(StatePredicate hasPostProcess) {
            this.hasPostProcess = hasPostProcess;
            return this;
        }

        public Properties emissiveRendering(StatePredicate emissiveRendering) {
            this.emissiveRendering = emissiveRendering;
            return this;
        }

        /** Its drops are the content's, from `dump`'s facts. */
        @Deprecated
        public Properties dropsLike(net.minecraft.world.level.block.Block block) {
            return this;
        }

        public Properties lootFrom(java.util.function.Supplier<? extends net.minecraft.world.level.block.Block> block) {
            return this;
        }
    }

    /** The stand-in for BlockBehaviour.OffsetType: whether each of a block's is drawn a little aside. */
    public enum OffsetType {
        NONE,
        XZ,
        XYZ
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

        public net.minecraft.world.level.block.SoundType getSoundType() {
            return owner.getSoundType((BlockState) this);
        }

        /** What a map shows of it: as its own block says of what its properties do, the game's as Horizon has it. */
        public net.minecraft.world.level.material.MapColor getMapColor(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            net.minecraft.world.level.material.MapColor plain;
            if (net.minecraft.world.level.block.HorizonGameBlocks.theirs(owner)) plain = net.minecraft.world.level.block.HorizonGameBlocks.mapColor((BlockState) this);
            else plain = owner.properties == null || owner.properties.mapColor == null ? net.minecraft.world.level.material.MapColor.NONE : owner.properties.mapColor.apply((BlockState) this);
            return owner.getMapColor((BlockState) this, level, pos, plain);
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
        public void onPlace(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState oldState, boolean movedByPiston) {
            owner.onPlace((BlockState) this, level, pos, oldState, movedByPiston);
        }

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
            return owner.properties;
        }

        static final java.util.Set<String> AIR = java.util.Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air");
        static final Properties AIR_PROPERTIES = Properties.of().noCollission().noLootTable().air().replaceable();

        /** Whether it is of a block of the game's or of another mod's (but air), which Horizon answers for (HorizonGameBlocks). */
        private boolean others() {
            return owner.horizonOther() && !AIR.contains(String.valueOf(owner.horizonId()));
        }

        /** One of the game's airs, with nothing in its place. Its own class isn't in every translation (Library.kinds): a plain block's shape would fill it, and what stands there would jump to get out. */
        private boolean nothing() {
            return owner.horizonOther() && !others();
        }

        /** Whether Horizon is asked how hard it is, its light and whether it is replaced: others(), and a block of the mod's whose properties copy a block's of the game's. */
        private boolean asked() {
            return others() || !owner.horizonOther() && owner.properties.horizonFrom != null;
        }

        /** What Horizon's world says of it ("stateinfo"), at a place; refused when no world answers. */
        private String said(int at, String what) {
            String[] said = net.minecraft.world.level.block.HorizonGameBlocks.said((BlockState) this);
            if (said == null) throw new UnsupportedOperationException(what + " of " + owner + " isn't known where no world answers: it is Horizon's to say (horizon-port-neoforge)");
            return said[at];
        }

        /** Observed: its block's say; a block of the game's by the rules its states follow (HorizonGameBlocks.fluid). */
        public net.minecraft.world.level.material.FluidState getFluidState() {
            if (others()) return net.minecraft.world.level.block.HorizonGameBlocks.fluid((BlockState) this);
            return owner.getFluidState((BlockState) this);
        }

        /** Observed (`standins --horizon-src`): Properties.air(); of the game's blocks, the three airs alone (essais' explore BlockFluids). */
        public boolean isAir() {
            if (others()) return false;
            // Whatever its properties copy, it isn't air: a copy of the game's own is of a block that is there.
            return owner.horizonOther() || owner.properties.isAir;
        }

        /**
         * Observed: whether its block makes block entities. A block of the game's or of another mod's (but air) has one
         * as Horizon's world says (Block.horizonHasBlockEntity): what NeoForge's capability lookup asks of a machine's
         * every neighbour (BlockCapability.getCapability).
         */
        public boolean hasBlockEntity() {
            if (owner.horizonOther() && !AIR.contains(String.valueOf(owner.horizonId()))) return owner.horizonHasBlockEntity();
            return owner instanceof net.minecraft.world.level.block.EntityBlock;
        }

        /** What its block says of the next six, given this state and the rest as they come (observed: SaysProbe); of a block of the game's, not modelled. */
        private void ownBlock(String what) {
            if (others()) throw world(what);
        }

        public int getDirectSignal(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
            ownBlock("the power it gives through a block");
            return owner.getDirectSignal((BlockState) this, level, pos, direction);
        }

        public void attack(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
            ownBlock("what breaking it begins");
            owner.attack((BlockState) this, level, pos, player);
        }

        public boolean hasAnalogOutputSignal() {
            ownBlock("whether comparators read it");
            return owner.hasAnalogOutputSignal((BlockState) this);
        }

        public int getAnalogOutputSignal(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
            ownBlock("what a comparator reads");
            return owner.getAnalogOutputSignal((BlockState) this, level, pos);
        }

        public BlockState rotate(net.minecraft.world.level.block.Rotation rotation) {
            ownBlock("how it is turned");
            return owner.rotate((BlockState) this, rotation);
        }

        public BlockState mirror(net.minecraft.world.level.block.Mirror mirror) {
            ownBlock("how it is mirrored");
            return owner.mirror((BlockState) this, mirror);
        }

        public boolean skipRendering(BlockState adjacentState, net.minecraft.core.Direction direction) {
            ownBlock("which of its faces are drawn");
            return owner.skipRendering((BlockState) this, adjacentState, direction);
        }

        /** Observed: whether the set holds its block's holder. */
        public boolean is(net.minecraft.core.HolderSet<net.minecraft.world.level.block.Block> blocks) {
            return blocks.contains(getBlockHolder());
        }

        /** Observed: its block's destroy time, wherever it is; Horizon's for a block of its game's. */
        public float getDestroySpeed(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            if (asked()) return Float.intBitsToFloat(Integer.parseInt(said(1, "its destroy speed")));
            return own("its destroy speed").destroyTime;
        }

        /** The field Mekanism's tools read (its access transformer opens it): as getDestroySpeed. */
        public final float horizonField_destroySpeed() {
            return getDestroySpeed(null, null);
        }

        /** Observed: Properties.liquid(); of the game's blocks, water, lava and a bubble column alone. */
        public boolean liquid() {
            if (others()) return net.minecraft.world.level.block.HorizonGameBlocks.liquid((BlockState) this);
            Properties p = own("whether it is a liquid");
            return p.liquid || p.horizonFrom != null && p.horizonFrom.defaultBlockState().liquid();
        }

        /** Observed: unless Properties.noOcclusion() or noCollission(); of the game's blocks, by HorizonGameBlocks.occludes. */
        public boolean canOcclude() {
            if (others()) return net.minecraft.world.level.block.HorizonGameBlocks.occludes((BlockState) this);
            Properties p = own("whether it occludes");
            return !p.noOcclusion && !p.noCollission && (p.horizonFrom == null || p.horizonFrom.defaultBlockState().canOcclude());
        }

        /** Observed: Properties.replaceable(); Horizon's for a block of its game's. */
        public boolean canBeReplaced() {
            if (asked()) return said(0, "whether it can be replaced").equals("true");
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
            if (asked()) return Integer.parseInt(said(2, "its light"));
            Properties p = own("its light");
            return p.lightEmission.applyAsInt((BlockState) this);
        }

        /** NeoForge's: by where it is, for a block whose class says so. */
        public int getLightEmission(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return others() ? getLightEmission() : getBlock().getLightEmission((BlockState) this, level, pos);
        }

        /** NeoForge's: by who walks on it, for a block whose class says so. */
        public float getFriction(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {
            return getBlock().getFriction((BlockState) this, level, pos, entity);
        }

        /** What depends on the world around it is Horizon's: asking the stand-in says so. */
        private static UnsupportedOperationException world(String what) {
            return new UnsupportedOperationException(what + " in the world isn't modelled (horizon-port-neoforge)");
        }

        public boolean isSolidRender(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return net.minecraft.world.level.HorizonWorld.solidRender(net.minecraft.world.level.block.HorizonGameBlocks.text((BlockState) this));
        }

        private Boolean solid;

        /** Whether it is met as something solid, by its shape or as its block says (HorizonSolids; observed: essais' explore Solids). */
        public boolean isSolid() {
            if (solid != null) return solid;
            Boolean said = others() ? net.minecraft.world.level.block.HorizonSolids.of((BlockState) this) : null;
            if (said == null && !others()) {
                Properties p = own("whether it is solid");
                if (p.forceSolidOn) said = true;
                else if (p.forceSolidOff) said = false;
            }
            if (said == null) {
                net.minecraft.world.phys.shapes.VoxelShape shape = isAir() ? net.minecraft.world.phys.shapes.Shapes.empty() : getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
                said = !shape.isEmpty() && (shape.bounds().getSize() >= 0.7291666666666666 || shape.bounds().getYsize() >= 1.0);
            }
            return solid = said;
        }

        public boolean blocksMotion() {
            return isSolid() && getBlock() != net.minecraft.world.level.block.Blocks.COBWEB && getBlock() != net.minecraft.world.level.block.Blocks.BAMBOO_SAPLING;
        }

        /** Whether what is met of it fills the top of its place. */
        public boolean entityCanStandOn(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {
            return entityCanStandOnFace(level, pos, entity, net.minecraft.core.Direction.UP);
        }

        public boolean entityCanStandOnFace(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity, net.minecraft.core.Direction face) {
            return net.minecraft.world.level.block.Block.isFaceFull(getCollisionShape(level, pos, net.minecraft.world.phys.shapes.CollisionContext.of(entity)), face);
        }

        /** Whether one of that type may come there: as Horizon says of its own; a mod's own by its top and its light. */
        public boolean isValidSpawn(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.EntityType<?> entityType) {
            if (others()) return "true".equals(net.minecraft.world.level.HorizonAsk.ask("validspawn " + net.minecraft.world.level.block.HorizonGameBlocks.text((BlockState) this) + " " + net.minecraft.world.entity.EntityType.getKey(entityType)));
            return isFaceSturdy(level, pos, net.minecraft.core.Direction.UP) && getLightEmission(level, pos) < 14;
        }

        public boolean isRedstoneConductor(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            // Horizon answers for the block that is at a place, by its state alone: where it isn't there, for the same state beside (Mekanism asks
            // whether its neighbour's passes power on at its own place).
            if (level instanceof net.minecraft.world.level.Level) {
                if (level.getBlockState(pos) == (Object) this) return net.minecraft.world.level.HorizonWorld.conducts(level, pos);
                for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
                    if (level.getBlockState(pos.relative(side)) == (Object) this) return net.minecraft.world.level.HorizonWorld.conducts(level, pos.relative(side));
                }
            }
            throw world("whether a block state that isn't there conducts redstone");
        }

        /** As Horizon has it, of the block that is there. */
        public boolean isFaceSturdy(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) {
            if (isAir()) return false;
            if (level instanceof net.minecraft.world.level.Level && level.getBlockState(pos) == (Object) this) return net.minecraft.world.level.HorizonWorld.sturdy(level, pos, face);
            throw world("whether a block state's face is sturdy, where it isn't,");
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

        /** Its block's say; one of the game's, Horizon's isn't asked. */
        public boolean canSurvive(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos) {
            if (!owner.horizonOther()) return owner.canSurvive((BlockState) this, level, pos);
            if (!others()) return true;
            throw world("whether a block state survives");
        }

        /** Its block's updateShape, given this state and the rest as they come; the game's own are Horizon's. */
        public BlockState updateShape(net.minecraft.core.Direction direction, BlockState neighborState, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos neighborPos) {
            if (others()) throw world("what a block state becomes beside another");
            return owner.updateShape((BlockState) this, direction, neighborState, level, pos, neighborPos);
        }

        /** Its block's tick. */
        public void randomTick(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
            if (others()) throw world("the random tick of a block of the game's");
            owner.randomTick((BlockState) this, level, pos, random);
        }

        public boolean isRandomlyTicking() {
            if (others()) throw world("whether a block of the game's ticks at random");
            return owner.isRandomlyTicking((BlockState) this);
        }

        public boolean propagatesSkylightDown(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return owner.propagatesSkylightDown((BlockState) this, level, pos);
        }

        public void tick(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
            if (others()) throw world("the tick of a block of the game's");
            owner.tick((BlockState) this, level, pos, random);
        }

        /** Its block's; one of the game's: Horizon's own (observed: what hides a silverfish lets it out). */
        public void spawnAfterBreak(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.item.ItemStack stack, boolean dropExperience) {
            if (others()) net.minecraft.world.level.HorizonWorld.afterBreak((BlockState) this, pos, stack);
            else owner.spawnAfterBreak((BlockState) this, level, pos, stack, dropExperience);
        }

        /** Whether what is placed there takes its place: its block's say. */
        public boolean canBeReplaced(net.minecraft.world.item.context.BlockPlaceContext useContext) {
            return others() ? net.minecraft.world.level.block.HorizonGameBlocks.replaced((BlockState) this, useContext.getItemInHand()) : owner.canBeReplaced((BlockState) this, useContext);
        }

        /** What a piston does to it: its block's say, else its properties'; one of the game's by HorizonGameBlocks.pushed. */
        public net.minecraft.world.level.material.PushReaction getPistonPushReaction() {
            net.minecraft.world.level.material.PushReaction says = getBlock().getPistonPushReaction((BlockState) this);
            if (says != null) return says;
            if (others()) return net.minecraft.world.level.block.HorizonGameBlocks.pushed(owner);
            Properties p = own("what a piston does to it");
            if (p.horizonFrom != null && !p.horizonPushed) return net.minecraft.world.level.block.HorizonGameBlocks.pushed(p.horizonFrom);
            net.minecraft.world.level.material.PushReaction set = p.pushReaction;
            return set == null ? net.minecraft.world.level.material.PushReaction.NORMAL : set;
        }

        public net.minecraft.world.level.block.RenderShape getRenderShape() {
            return owner.getRenderShape((BlockState) this);
        }

        /** Its block's say. */
        public net.minecraft.world.MenuProvider getMenuProvider(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
            return owner.getMenuProvider((BlockState) this, level, pos);
        }

        public boolean isPathfindable(net.minecraft.world.level.pathfinder.PathComputationType type) {
            return owner.isPathfindable((BlockState) this, type);
        }

        /** Its block's entityInside. */
        public void entityInside(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {
            owner.entityInside((BlockState) this, level, pos, entity);
        }

        /** Its block's onProjectileHit. */
        public void onProjectileHit(net.minecraft.world.level.Level level, BlockState state, net.minecraft.world.phys.BlockHitResult hit, net.minecraft.world.entity.projectile.Projectile projectile) {
            owner.onProjectileHit(level, state, hit, projectile);
        }

        /** Its block's onExplosionHit. */
        public void onExplosionHit(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion, java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, net.minecraft.core.BlockPos> dropConsumer) {
            owner.onExplosionHit((BlockState) this, level, pos, explosion, dropConsumer);
        }

        /**
         * Its block's own (observed: probe/PlacingProbe): the mod's says; one of the game's is as Horizon has it there. Where Horizon can't
         * tell (a client's side, a mod's block's shape asked by another), it says so.
         */
        public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            if (nothing()) return net.minecraft.world.phys.shapes.Shapes.empty();
            return others() ? there(level, pos, false) : owner.getShape((BlockState) this, level, pos, context);
        }

        public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return getShape(level, pos, net.minecraft.world.phys.shapes.CollisionContext.empty());
        }

        /** Whether it stops one everywhere in its place (observed: probe/ShownProbe). */
        public boolean isCollisionShapeFullBlock(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return !net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(net.minecraft.world.phys.shapes.Shapes.block(), getCollisionShape(level, pos), net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME);
        }

        public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            if (nothing()) return net.minecraft.world.phys.shapes.Shapes.empty();
            // Powder snow's is by who meets it.
            return others() && !(owner instanceof net.minecraft.world.level.block.PowderSnowBlock) ? there(level, pos, true) : owner.getCollisionShape((BlockState) this, level, pos, context);
        }

        public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return getCollisionShape(level, pos, net.minecraft.world.phys.shapes.CollisionContext.empty());
        }

        public net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            if (nothing()) return net.minecraft.world.phys.shapes.Shapes.empty();
            if (others()) throw shapes();
            return owner.getOcclusionShape((BlockState) this, level, pos);
        }

        /** Of a block of the game's, as far as Horizon says what each of its faces there holds up (HorizonWorld.support). */
        public net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            if (nothing()) return net.minecraft.world.phys.shapes.Shapes.empty();
            if (others()) return level.getBlockState(pos) == (Object) this ? net.minecraft.world.level.HorizonWorld.support(level, pos) : refusedShape();
            return owner.getBlockSupportShape((BlockState) this, level, pos);
        }

        public net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            if (nothing()) return net.minecraft.world.phys.shapes.Shapes.empty();
            if (others()) return net.minecraft.world.level.block.HorizonTurns.inside((BlockState) this);
            return owner.getInteractionShape((BlockState) this, level, pos);
        }

        public net.minecraft.world.phys.shapes.VoxelShape getVisualShape(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            if (nothing()) return net.minecraft.world.phys.shapes.Shapes.empty();
            if (others()) return there(level, pos, "visual");
            return owner.getVisualShape((BlockState) this, level, pos, context);
        }

        private net.minecraft.world.phys.shapes.VoxelShape there(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, boolean collision) {
            return there(level, pos, collision ? "collision" : "outline");
        }

        private net.minecraft.world.phys.shapes.VoxelShape there(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, String which) {
            net.minecraft.world.phys.shapes.VoxelShape said = net.minecraft.world.level.HorizonWorld.shape(level, (BlockState) this, pos, which);
            if (said == null) throw shapes();
            return said;
        }

        private static net.minecraft.world.phys.shapes.VoxelShape refusedShape() {
            throw shapes();
        }

        private static UnsupportedOperationException shapes() {
            return new UnsupportedOperationException("that shape of a block of the game's isn't modelled (horizon-port-neoforge)");
        }
    }
}
