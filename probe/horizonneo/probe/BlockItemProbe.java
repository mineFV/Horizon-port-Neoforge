package horizonneo.probe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Blocks' items: a block of the probe's with a BlockItem, one without, and the game's (stone, a block's item; diamond,
 * not one), which the stand-ins are given as `dump` gives them (ItemProbe).
 */
final class BlockItemProbe {
    private BlockItemProbe() {}

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("horizonprobe");
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "horizonprobe");
    static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "horizonprobe");

    /** A block entity of the probe's, saving one number of its own: what its saves add to it. */
    static class Saved extends net.minecraft.world.level.block.entity.BlockEntity {
        Saved(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
            super(SAVED.get(), pos, state);
        }

        @Override
        protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
            tag.putInt("count", 7);
        }
    }

    /** A block entity of the probe's adding components of its own to those it holds (collectComponents). */
    static final class Collected extends net.minecraft.world.level.block.entity.BlockEntity {
        Collected(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
            super(SAVED.get(), pos, state);
        }

        @Override
        protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder components) {
            components.set(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 9);
            components.set(net.minecraft.core.component.DataComponents.REPAIR_COST, 3);
        }
    }

    /** What Applied's applyImplicitComponents asked of the components it was given, each time. */
    static final java.util.List<String> ASKED = new java.util.ArrayList<>();

    /** The custom name Applied was given each time (as Mekanism's block entities ask it). */
    static final java.util.List<String> NAMED = new java.util.ArrayList<>();

    /** A block entity of the probe's taking components from what it is given (applyImplicitComponents), as Mekanism's do. */
    static final class Applied extends net.minecraft.world.level.block.entity.BlockEntity {
        int level = -1;

        Applied(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
            super(SAVED.get(), pos, state);
        }

        @Override
        protected void applyImplicitComponents(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput input) {
            Integer l = input.get(ComponentProbe.LEVEL.get());
            ComponentProbe.Energy e = input.getOrDefault(ComponentProbe.ENERGY.get(), new ComponentProbe.Energy(java.util.List.of(-9L)));
            Integer max = input.getOrDefault(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 1);
            net.minecraft.core.Direction facing = input.get(ComponentProbe.FACING);
            java.util.Map<String, Integer> counts = input.getOrDefault(ComponentProbe.COUNTS, java.util.Map.of("none", 0));
            NAMED.add(String.valueOf(input.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME)));
            ASKED.add(l + " " + e + " " + max + " " + facing + " " + counts);
            level = l == null ? -1 : l;
        }

        @Override
        protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
            tag.putInt("level", level);
        }
    }

    static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<Saved>> SAVED = BLOCK_ENTITIES.register("saved",
            () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(Saved::new, BlockItemProbe.WITH.get()).build(null));

    /** Old ids for the items' registry (NeoForge's aliases): one, again to another, to itself, through another, to nothing. */
    static {
        ITEMS.addAlias(ResourceLocation.parse("horizonprobe:old_item"), ResourceLocation.parse("horizonprobe:with_item"));
        ITEMS.addAlias(ResourceLocation.parse("horizonprobe:old_item"), ResourceLocation.parse("horizonprobe:other_item"));
        ITEMS.addAlias(ResourceLocation.parse("horizonprobe:same_item"), ResourceLocation.parse("horizonprobe:same_item"));
        ITEMS.addAlias(ResourceLocation.parse("horizonprobe:older_item"), ResourceLocation.parse("horizonprobe:old_item"));
        ITEMS.addAlias(ResourceLocation.parse("horizonprobe:lost_item"), ResourceLocation.parse("horizonprobe:missing_item"));
    }
    static final DeferredBlock<Block> WITH = BLOCKS.register("with_item", () -> new Block(BlockBehaviour.Properties.of()) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
            super.appendHoverText(stack, context, tooltip, flag);
            tooltip.add(net.minecraft.network.chat.Component.literal("the block's " + tooltip.size() + flag.isAdvanced() + flag.isCreative()));
        }
    });
    /** One that sounds as glass (VirtualsProbe). */
    static final DeferredBlock<Block> SOUNDING = BLOCKS.register("sounding", () -> new Block(BlockBehaviour.Properties.of().sound(net.minecraft.world.level.block.SoundType.GLASS)));
    /** One that faces the six ways, as a dispenser does (CauldronProbe). */
    static final DeferredBlock<Block> FACED = BLOCKS.register("faced", () -> new Block(BlockBehaviour.Properties.of()) {
        @Override
        protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> builder) {
            builder.add(net.minecraft.world.level.block.DispenserBlock.FACING);
        }
    });
    static final DeferredBlock<Block> WITHOUT = BLOCKS.register("without_item", () -> new Block(BlockBehaviour.Properties.of()));
    /** A block lit by its properties (lightLevel), from its state (LightProbe). */
    static final DeferredBlock<Block> BRIGHT = BLOCKS.register("bright", () -> new Block(BlockBehaviour.Properties.of().lightLevel(s -> 9)));
    /** What LAMP's own getLightEmission in the world was given, each time it ran (LightProbe). */
    static final java.util.List<String> LIT = new java.util.ArrayList<>();
    /** A block answering its light in the world itself (NeoForge's IBlockExtension.getLightEmission), lit 3 by its properties. */
    static final DeferredBlock<Block> LAMP = BLOCKS.register("lamp", () -> new Block(BlockBehaviour.Properties.of().lightLevel(s -> 3)) {
        @Override
        public int getLightEmission(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            LIT.add((state == defaultBlockState()) + " " + level + " " + pos);
            return 11;
        }
    });
    /** A block whose light depends on where it is (hasDynamicLightEmission), what it was asked recorded in LIT. */
    static final DeferredBlock<Block> DYNAMIC = BLOCKS.register("dynamic", () -> new Block(BlockBehaviour.Properties.of().lightLevel(s -> 4)) {
        @Override
        public boolean hasDynamicLightEmission(net.minecraft.world.level.block.state.BlockState state) {
            LIT.add("dynamic " + (state == defaultBlockState()));
            return true;
        }
    });
    static final DeferredBlock<Block> AIRY = BLOCKS.register("airy", () -> new Block(BlockBehaviour.Properties.of().air()));
    static final DeferredBlock<Block> FLUID = BLOCKS.register("fluid", () -> new Block(BlockBehaviour.Properties.of().liquid()));
    static final DeferredBlock<Block> CLEAR = BLOCKS.register("clear", () -> new Block(BlockBehaviour.Properties.of().noOcclusion()));
    static final DeferredBlock<Block> GHOST = BLOCKS.register("ghost", () -> new Block(BlockBehaviour.Properties.of().noCollission()));
    static final DeferredBlock<Block> GRASSY = BLOCKS.register("grassy", () -> new Block(BlockBehaviour.Properties.of().replaceable()));
    static final DeferredBlock<Block> HARD = BLOCKS.register("hard", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 4)));
    static final DeferredBlock<Block> WET = BLOCKS.register("wet", () -> new Block(BlockBehaviour.Properties.of()) {
        @Override
        protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState state) {
            return net.minecraft.world.level.material.Fluids.WATER.getSource(false);
        }
    });
    /** What CLONE's own getCloneItemStack was given, each time it ran. */
    static final java.util.List<String> CLONED = new java.util.ArrayList<>();
    static final DeferredBlock<Block> CLONE = BLOCKS.register("clone", () -> new Block(BlockBehaviour.Properties.of()) {
        @Override
        public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
            CLONED.add(level + " " + pos + " " + (state == defaultBlockState()));
            return new net.minecraft.world.item.ItemStack(Items.DIAMOND, 3);
        }
    });
    /** What PROGRESS's own getDestroyProgress was given, each time it ran. */
    static final java.util.List<String> PROGRESSED = new java.util.ArrayList<>();
    static final DeferredBlock<Block> PROGRESS = BLOCKS.register("progress", () -> new Block(BlockBehaviour.Properties.of()) {
        @Override
        protected float getDestroyProgress(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.entity.player.Player player,
                net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            PROGRESSED.add(player + " " + level + " " + pos + " " + (state == defaultBlockState()));
            return 0.25F;
        }
    });
    /** Leaves of the mod's own, in no tag. */
    static final DeferredBlock<Block> LEAVES = BLOCKS.register("leaves", () -> new net.minecraft.world.level.block.LeavesBlock(BlockBehaviour.Properties.of()));

    /** What NEIGHBOR's own neighborChanged was given, each time it ran. */
    static final java.util.List<String> NEIGHBORED = new java.util.ArrayList<>();
    static final DeferredBlock<Block> NEIGHBOR = BLOCKS.register("neighbor", () -> new Block(BlockBehaviour.Properties.of()) {
        @Override
        protected void neighborChanged(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                Block neighborBlock, net.minecraft.core.BlockPos neighborPos, boolean movedByPiston) {
            NEIGHBORED.add(level + " " + pos + " " + (state == defaultBlockState()) + " " + neighborBlock + " " + neighborPos + " " + movedByPiston);
        }

        @Override
        protected boolean triggerEvent(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int id, int param) {
            NEIGHBORED.add("event " + level + " " + pos + " " + (state == defaultBlockState()) + " " + id + " " + param);
            return param > 3;
        }

        @Override
        public void onNeighborChange(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos,
                net.minecraft.core.BlockPos neighbor) {
            NEIGHBORED.add("change " + level + " " + pos + " " + (state == defaultBlockState()) + " " + neighbor);
        }

        @Override
        protected int getSignal(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
            NEIGHBORED.add("signal at " + pos + " " + direction);
            return 7 + direction.ordinal();
        }

        @Override
        protected boolean isSignalSource(net.minecraft.world.level.block.state.BlockState state) {
            return true;
        }

        @Override
        public boolean getWeakChanges(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos) {
            NEIGHBORED.add("weak " + level + " " + pos + " " + (state == defaultBlockState()));
            return pos != null;
        }
    });
    /** Blocks with a block entity, for their removal (RemovalProbe): one keeping the game's part, one noting what it is told. */
    static final DeferredBlock<Block> GOING = BLOCKS.register("going", () -> new RemovalProbe.Going(BlockBehaviour.Properties.of(), false));
    static final DeferredBlock<Block> TOLD_GONE = BLOCKS.register("told_gone", () -> new RemovalProbe.Going(BlockBehaviour.Properties.of(), true));
    static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<RemovalProbe.Gone>> GONE = BLOCK_ENTITIES.register("gone",
            () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(RemovalProbe.Gone::new, GOING.get(), TOLD_GONE.get()).build(null));
    /** Blocks made with a copy of another's properties (ofLegacyCopy): their states answer as the other's. */
    static final DeferredBlock<Block> LEGACY_HARD = BLOCKS.register("legacy_hard", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(HARD.get())));
    static final DeferredBlock<Block> LEGACY_CLEAR = BLOCKS.register("legacy_clear", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(CLEAR.get())));
    static final DeferredBlock<Block> LEGACY_GRASSY = BLOCKS.register("legacy_grassy", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(GRASSY.get())));
    static final DeferredBlock<Block> LEGACY_FLUID = BLOCKS.register("legacy_fluid", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(FLUID.get())));
    static final DeferredBlock<Block> LEGACY_AIRY = BLOCKS.register("legacy_airy", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(AIRY.get())));
    static final DeferredBlock<Block> LEGACY_GHOST = BLOCKS.register("legacy_ghost", () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(GHOST.get())
            .sound(net.minecraft.world.level.block.SoundType.SAND)));
    static final DeferredHolder<Item, Item> FLAMING = ITEMS.register("flaming", EnchantProbe.Flaming::new);
    static final DeferredHolder<Item, BlockItem> ITEM = ITEMS.register("with_item", () -> new BlockItem(WITH.get(), new Item.Properties()));

    static void run() {
        java.util.List<DeferredBlock<Block>> blocks = java.util.List.of(WITH, AIRY, FLUID, CLEAR, GHOST, GRASSY, HARD, WET, CapabilityProbe.BLOCK,
                LEGACY_HARD, LEGACY_CLEAR, LEGACY_GRASSY, LEGACY_FLUID, LEGACY_AIRY, LEGACY_GHOST);
        net.minecraft.world.level.material.Fluid[] fluids = {net.minecraft.world.level.material.Fluids.EMPTY, net.minecraft.world.level.material.Fluids.WATER, net.minecraft.world.level.material.Fluids.LAVA};
        for (net.minecraft.world.level.material.Fluid f : fluids) {
            p("fluid state " + f, () -> {
                net.minecraft.world.level.material.FluidState s = f.defaultFluidState();
                return s + " " + s.isEmpty() + " " + s.isSource() + " " + s.getAmount() + " " + s.getType() + " " + (s == f.defaultFluidState()) + " " + s.getValues().size()
                        + " " + s.is(f) + " " + s.is(net.minecraft.world.level.material.Fluids.WATER) + " " + f.isSame(net.minecraft.world.level.material.Fluids.WATER) + " " + f.getStateDefinition();
            });
        }
        p("fluid sources", () -> {
            net.minecraft.world.level.material.FlowingFluid w = net.minecraft.world.level.material.Fluids.WATER, l = net.minecraft.world.level.material.Fluids.FLOWING_LAVA;
            return w.getSource(false) + " " + w.getSource(true) + " " + (w.getSource(false) == w.defaultFluidState()) + " " + w.getSource(true).isSource() + " " + w.getSource(true).getAmount()
                    + " " + l.getSource(true) + " " + w.getSource() + " " + w.getFlowing() + " " + l.getSource() + " " + l.getFlowing()
                    + " " + net.minecraft.world.level.material.Fluids.FLOWING_WATER.getSource();
        });
        for (DeferredBlock<Block> b : blocks) {
            p("block state " + b.getId(), () -> {
                net.minecraft.world.level.block.state.BlockState s = b.get().defaultBlockState();
                return s.isAir() + " " + s.liquid() + " " + s.canOcclude() + " " + s.canBeReplaced() + " " + s.getDestroySpeed(null, null) + " " + s.hasBlockEntity()
                        + " " + s.getBlockHolder() + " " + (s.getBlockHolder() == b.get().builtInRegistryHolder()) + " " + s.getTags().map(Object::toString).sorted().toList()
                        + " " + s.getFluidState() + " " + (s.getFluidState() == s.getFluidState());
            });
        }
        for (String id : java.util.List.of("air", "cave_air", "void_air")) {
            p("block state game " + id, () -> {
                net.minecraft.world.level.block.state.BlockState s = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(id)).defaultBlockState();
                return s.isAir() + " " + s.liquid() + " " + s.canOcclude() + " " + s.canBeReplaced() + " " + s.getDestroySpeed(null, null) + " " + s.hasBlockEntity() + " " + s.getFluidState();
            });
        }
        clones();
        neighbours();
        weakly();
        joined();
        signals();
        events();
        progress();
        aliases();
        saves();
        components();
        applied();
        p("block item", () -> WITH.get().asItem() + " " + (WITH.get().asItem() == ITEM.get()) + " " + ITEM.get().getBlock() + " " + ITEM.get().getDescriptionId()
                + " " + ITEM.get().getDescription() + " " + WITH.asItem() + " " + WITHOUT.get().asItem() + " " + Item.byBlock(WITHOUT.get()) + " " + Block.byItem(ITEM.get())
                + " " + Block.byItem(Items.DIAMOND) + " " + Item.BY_BLOCK.get(WITH.get()) + " " + Item.BY_BLOCK.get(WITHOUT.get()));
        p("block item game", () -> {
            Block stone = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace("stone"));
            Block air = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace("air"));
            return (Items.STONE instanceof BlockItem) + " " + ((BlockItem) Items.STONE).getBlock() + " " + (((BlockItem) Items.STONE).getBlock() == stone) + " "
                    + Items.STONE.getDescriptionId() + " " + (Items.DIAMOND instanceof BlockItem) + " " + (Items.AIR instanceof BlockItem) + " " + stone.asItem()
                    + " " + (stone.asItem() == Items.STONE) + " " + air.asItem() + " " + (Block.byItem(Items.STONE) == stone) + " " + Block.byItem(Items.AIR) + " " + (Block.byItem(Items.AIR) == air);
        });
    }

    /** Looking items up by their old ids (aliases): what the registry finds, says it holds, and the keys it gives. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static void aliases() {
        net.minecraft.core.Registry items = BuiltInRegistries.ITEM;
        for (String old : new String[] {"old_item", "older_item", "same_item", "lost_item", "with_item"}) {
            ResourceLocation id = ResourceLocation.parse("horizonprobe:" + old);
            p("item alias " + old, () -> {
                Object found = items.get(id);
                return found + " " + (found == ITEM.get()) + " " + items.containsKey(id) + " " + items.getOptional(id).isPresent() + " "
                        + items.get(net.minecraft.resources.ResourceKey.create(Registries.ITEM, id)) + " " + items.containsKey(net.minecraft.resources.ResourceKey.create(Registries.ITEM, id))
                        + " " + items.getHolder(id).map(h -> ((net.minecraft.core.Holder.Reference) h).key()).orElse(null) + " " + items.getKey(found);
            });
        }
    }

    /** A block entity's saves: what it saves alone, with its type's id, with its position too. */
    static void saves() {
        p("block entity saves", () -> {
            Saved saved = new Saved(new net.minecraft.core.BlockPos(-3, 70, 12), WITH.get().defaultBlockState());
            return saved.saveWithoutMetadata(GameProbe.REGISTRIES) + " " + saved.saveWithId(GameProbe.REGISTRIES) + " " + saved.saveWithFullMetadata(GameProbe.REGISTRIES);
        });
    }

    /** A block entity's components: those it holds, those it adds (collectComponents), and what loading leaves of them. */
    static void components() {
        p("block entity components", () -> {
            net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3);
            Saved saved = new Saved(at, WITH.get().defaultBlockState());
            Collected collected = new Collected(at, WITH.get().defaultBlockState());
            net.minecraft.core.component.DataComponentMap empty = net.minecraft.core.component.DataComponentMap.EMPTY;
            net.minecraft.core.component.DataComponentMap held = net.minecraft.core.component.DataComponentMap.builder().set(net.minecraft.core.component.DataComponents.DAMAGE, 1)
                    .set(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 4).build();
            StringBuilder b = new StringBuilder();
            b.append(saved.components() == empty).append(' ').append(saved.collectComponents() == empty).append(' ').append(collected.collectComponents()).append(' ')
                    .append(collected.collectComponents().getClass().getName()).append(' ').append(collected.components() == empty).append(" | ");
            collected.setComponents(held);
            b.append(collected.components() == held).append(' ').append(collected.collectComponents()).append(' ').append(collected.collectComponents() == collected.collectComponents())
                    .append(' ').append(collected.collectComponents().equals(collected.collectComponents())).append(' ').append(held).append(" | ");
            saved.setComponents(held);
            b.append(saved.collectComponents() == held).append(' ').append(saved.collectComponents().equals(held)).append(' ').append(saved.collectComponents());
            return b;
        });
        p("block entity components loaded", () -> {
            Saved saved = new Saved(new net.minecraft.core.BlockPos(1, 2, 3), WITH.get().defaultBlockState());
            saved.setComponents(net.minecraft.core.component.DataComponentMap.builder().set(net.minecraft.core.component.DataComponents.DAMAGE, 1).build());
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putInt("count", 7);
            saved.loadWithComponents(tag, GameProbe.REGISTRIES);
            return (saved.components() == net.minecraft.core.component.DataComponentMap.EMPTY) + " " + tag;
        });
    }

    /**
     * A block entity given a stack's components (as BlockItem.place gives them: applyComponentsFromItemStack): what its
     * applyImplicitComponents is asked and gets, what it holds after, saved and loaded back.
     */
    static void applied() {
        net.minecraft.core.HolderLookup.Provider r = GameProbe.registries();
        net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3);
        p("block entity applied", () -> {
            ASKED.clear();
            Applied a = new Applied(at, WITH.get().defaultBlockState());
            net.minecraft.world.item.ItemStack s = new net.minecraft.world.item.ItemStack(ComponentProbe.PLAIN.get());
            s.set(ComponentProbe.LEVEL.get(), 4);
            s.set(ComponentProbe.FACING.get(), net.minecraft.core.Direction.UP);
            s.set(ComponentProbe.ENERGY.get(), new ComponentProbe.Energy(java.util.List.of(5L)));
            s.set(net.minecraft.core.component.DataComponents.REPAIR_COST, 2);
            a.applyComponentsFromItemStack(s);
            return ASKED + " " + NAMED + " | " + held(a) + " " + a.components().getClass().getName() + " | " + a.saveWithoutMetadata(r) + " | " + a.collectComponents();
        });
        p("block entity applied removed", () -> {
            ASKED.clear();
            Applied a = new Applied(at, WITH.get().defaultBlockState());
            net.minecraft.world.item.ItemStack s = new net.minecraft.world.item.ItemStack(ComponentProbe.PLAIN.get());
            s.remove(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE);
            s.set(ComponentProbe.LEVEL.get(), 2);
            a.applyComponentsFromItemStack(s);
            net.minecraft.world.item.ItemStack none = new net.minecraft.world.item.ItemStack(ComponentProbe.PLAIN.get());
            Applied b = new Applied(at, WITH.get().defaultBlockState());
            b.applyComponentsFromItemStack(none);
            return ASKED + " | " + held(a) + " | " + (b.components() == net.minecraft.core.component.DataComponentMap.EMPTY) + " " + held(b);
        });
        p("block entity applied map", () -> {
            ASKED.clear();
            Applied a = new Applied(at, WITH.get().defaultBlockState());
            net.minecraft.core.component.DataComponentMap prototype = net.minecraft.core.component.DataComponentMap.builder().set(ComponentProbe.LEVEL.get(), 7)
                    .set(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 5).build();
            net.minecraft.core.component.DataComponentPatch patch = net.minecraft.core.component.DataComponentPatch.builder().set(ComponentProbe.FACING.get(), net.minecraft.core.Direction.DOWN)
                    .remove(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE).build();
            a.applyComponents(prototype, patch);
            return ASKED + " | " + held(a);
        });
        p("block entity applied unsaved", () -> {
            Applied a = new Applied(at, WITH.get().defaultBlockState());
            net.minecraft.world.item.ItemStack s = new net.minecraft.world.item.ItemStack(ComponentProbe.PLAIN.get());
            s.set(ComponentProbe.UNSAVED.get(), 3);
            s.set(ComponentProbe.FACING.get(), net.minecraft.core.Direction.EAST);
            a.applyComponentsFromItemStack(s);
            return held(a) + " | " + a.saveWithoutMetadata(r);
        });
        p("block entity applied bad", () -> {
            Applied a = new Applied(at, WITH.get().defaultBlockState());
            a.setComponents(net.minecraft.core.component.DataComponentMap.builder().set(ComponentProbe.LEVEL.get(), 40)
                    .set(ComponentProbe.FACING.get(), net.minecraft.core.Direction.EAST).build());
            return a.saveWithoutMetadata(r);
        });
        p("block entity applied loaded", () -> {
            Applied a = new Applied(at, WITH.get().defaultBlockState());
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            net.minecraft.nbt.CompoundTag c = new net.minecraft.nbt.CompoundTag();
            c.putInt("horizonprobe:level", 3);
            c.putInt("horizonprobe:nope", 1);
            c.putString("horizonprobe:facing", "zz");
            c.put("horizonprobe:energy", ComponentProbe.containers(new net.minecraft.nbt.LongArrayTag(new long[] {6, -1})));
            tag.put("components", c);
            a.loadWithComponents(tag, r);
            net.minecraft.nbt.CompoundTag bad = new net.minecraft.nbt.CompoundTag();
            bad.putInt("components", 5);
            Applied b = new Applied(at, WITH.get().defaultBlockState());
            b.setComponents(net.minecraft.core.component.DataComponentMap.builder().set(ComponentProbe.LEVEL.get(), 1).build());
            b.loadWithComponents(bad, r);
            return held(a) + " | " + held(b) + " " + (b.components() == net.minecraft.core.component.DataComponentMap.EMPTY);
        });
    }

    /** What a block entity holds: EMPTY's text has an identity hash, which changes from run to run. */
    static String held(net.minecraft.world.level.block.entity.BlockEntity e) {
        return e.components() == net.minecraft.core.component.DataComponentMap.EMPTY ? "EMPTY" : String.valueOf(e.components());
    }

    /** A state's getDestroyProgress: its block's, a block's own (the game's needs a player in a world: not asked). */
    static void progress() {
        p("block destroy progress", () -> {
            PROGRESSED.clear();
            float f = PROGRESS.get().defaultBlockState().getDestroyProgress(null, null, new net.minecraft.core.BlockPos(4, 5, 6));
            return f + " " + PROGRESSED;
        });
    }

    /** A state's handleNeighborChanged: its block's neighborChanged, a block's own or the game's (which does nothing). */
    static void neighbours() {
        p("block neighbor changed", () -> {
            NEIGHBORED.clear();
            net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3), from = new net.minecraft.core.BlockPos(1, 3, 3);
            NEIGHBOR.get().defaultBlockState().handleNeighborChanged(null, at, WITH.get(), from, true);
            NEIGHBOR.get().defaultBlockState().handleNeighborChanged(null, from, NEIGHBOR.get(), at, false);
            WITH.get().defaultBlockState().handleNeighborChanged(null, at, NEIGHBOR.get(), from, false);
            NEIGHBOR.get().defaultBlockState().onNeighborChange(null, at, from);
            WITH.get().defaultBlockState().onNeighborChange(null, from, at);
            return NEIGHBORED;
        });
    }

    /**
     * What a fence never joins: leaves by their class, the mod's own too. The game's own were each asked by essais' explore Exceptions (its tags aren't known here); a pumpkin of the mod's own class for
     * one isn't among them (observed 2026-12-30).
     */
    static void joined() {
        p("block exceptions", () -> Block.isExceptionForConnection(LEAVES.get().defaultBlockState()));
        // How the mod's own burns: not at all, then by the odds it gave; the state and the level aren't looked at.
        p("block burns", () -> {
            var state = LEAVES.get().defaultBlockState();
            var fire = (net.minecraft.world.level.block.FireBlock) net.minecraft.world.level.block.Blocks.FIRE;
            net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3);
            net.minecraft.core.Direction up = net.minecraft.core.Direction.UP;
            String before = state.getFireSpreadSpeed(null, at, up) + " " + state.getFlammability(null, at, up) + " " + state.isFlammable(null, at, up);
            fire.setFlammable(LEAVES.get(), 7, 9);
            var wet = state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, true);
            String after = before + ", " + state.getFireSpreadSpeed(null, at, up) + " " + state.getFlammability(null, at, up) + " " + state.isFlammable(null, at, up) + ", wet " + wet.getFireSpreadSpeed(null, at, up) + " "
                    + wet.getFlammability(null, at, up) + " " + wet.isFlammable(null, at, up);
            try {
                fire.setFlammable(net.minecraft.world.level.block.Blocks.AIR, 1, 1);
                return after + " taken";
            } catch (IllegalArgumentException e) {
                return after + " " + e.getMessage();
            }
        });
    }

    /** Whether a change is heard through a solid block (NeoForge's getWeakChanges): a block of the mod's, its own, the game's, each asked with nothing around. */
    static void weakly() {
        p("block weak changes", () -> {
            NEIGHBORED.clear();
            net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3);
            java.util.List<String> yes = new java.util.ArrayList<>();
            for (String id : "stone air comparator repeater furnace crafting_table cobblestone".split(" ")) {
                net.minecraft.world.level.block.state.BlockState there = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(id)).defaultBlockState();
                if (there.getWeakChanges(null, at)) yes.add(id);
            }
            return yes + " " + WITH.get().getWeakChanges(WITH.get().defaultBlockState(), null, at) + " " + NEIGHBOR.get().defaultBlockState().getWeakChanges(null, at) + " " + NEIGHBOR.get().getWeakChanges(null, null, null) + " " + NEIGHBORED;
        });
    }

    /** The redstone a state gives each way, and whether it is a source: its block's, a block's own, the game's (none), air's. */
    static void signals() {
        p("block signals", () -> {
            NEIGHBORED.clear();
            net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3);
            java.util.List<Object> all = new java.util.ArrayList<>();
            for (Block block : java.util.List.of(WITH.get(), NEIGHBOR.get(), BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace("air")))) {
                all.add(block.defaultBlockState().isSignalSource());
                for (net.minecraft.core.Direction way : net.minecraft.core.Direction.values()) all.add(block.defaultBlockState().getSignal(null, at, way));
            }
            return all + " " + NEIGHBORED;
        });
    }

    /** A state's triggerEvent: its block's, a block's own or the game's (not taken). */
    static void events() {
        p("block event", () -> {
            NEIGHBORED.clear();
            net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3);
            var own = NEIGHBOR.get().defaultBlockState();
            return own.triggerEvent(null, at, 1, 4) + " " + own.triggerEvent(null, at, 2, 3) + " " + WITH.get().defaultBlockState().triggerEvent(null, at, 1, 4) + " " + NEIGHBORED;
        });
    }

    /** A block's stack for a player's pick: its own (3 arguments), and NeoForge's (5), which runs a block's own. */
    static void clones() {
        net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(1, 2, 3);
        for (DeferredBlock<Block> b : java.util.List.of(WITH, WITHOUT, CLONE)) {
            p("block clone " + b.getId(), () -> {
                CLONED.clear();
                net.minecraft.world.item.ItemStack s = b.get().getCloneItemStack(null, at, b.get().defaultBlockState());
                net.minecraft.world.item.ItemStack t = b.get().getCloneItemStack(b.get().defaultBlockState(), null, null, at, null);
                return s.getItem() + " " + s.getCount() + " " + s.isEmpty() + " " + (s == net.minecraft.world.item.ItemStack.EMPTY) + " "
                        + t.getItem() + " " + t.getCount() + " " + t.isEmpty() + " " + (t == net.minecraft.world.item.ItemStack.EMPTY) + " " + CLONED;
            });
        }
        p("block clone by its state", () -> {
            CLONED.clear();
            net.minecraft.world.item.ItemStack s = CLONE.get().defaultBlockState().getCloneItemStack(null, null, at, null), t = WITH.get().defaultBlockState().getCloneItemStack(null, null, at, null);
            return s.getItem() + " " + s.getCount() + " " + t.getItem() + " " + t.getCount() + " " + CLONED;
        });
        p("block clone other state", () -> {
            CLONED.clear();
            net.minecraft.world.item.ItemStack s = WITH.get().getCloneItemStack(CLONE.get().defaultBlockState(), null, null, at, null);
            net.minecraft.world.item.ItemStack t = CLONE.get().getCloneItemStack(WITH.get().defaultBlockState(), null, null, at, null);
            return s.getItem() + " " + s.getCount() + " " + t.getItem() + " " + t.getCount() + " " + CLONED;
        });
        p("block clone game", () -> {
            Block stone = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace("stone"));
            Block air = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace("air"));
            net.minecraft.world.item.ItemStack s = stone.getCloneItemStack(null, at, stone.defaultBlockState());
            net.minecraft.world.item.ItemStack a = air.getCloneItemStack(air.defaultBlockState(), null, null, at, null);
            return s.getItem() + " " + s.getCount() + " " + a.getItem() + " " + a.isEmpty() + " " + (a == net.minecraft.world.item.ItemStack.EMPTY);
        });
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
