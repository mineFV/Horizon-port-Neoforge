package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * What a block entity shows the clients, how a block is drawn, walked through and placed, what is in its way, where a player looks, and small
 * things of the world's making. Called by GameBlocksProbe, a world open.
 */
final class ShownProbe {
    private ShownProbe() {}

    static final DeferredBlock<Block> PILLAR = BlockItemProbe.BLOCKS.register("pillar", () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()));
    static final DeferredBlock<Block> SHOWN = BlockItemProbe.BLOCKS.register("shown", Shown::new);
    static final DeferredHolder<Item, Placer> PLACER = BlockItemProbe.ITEMS.register("placer", () -> new Placer(PILLAR.get()));

    /** One that says nothing of how it is drawn. */
    static final class Shown extends BaseEntityBlock {
        Shown() {
            super(BlockBehaviour.Properties.of());
        }

        // The game's own declares it; its stand-in doesn't.
        protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
            return null;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }

    static final class Placer extends BlockItem {
        Placer(Block block) {
            super(block, new Item.Properties());
        }

        boolean may(BlockPlaceContext context, BlockState state) {
            return canPlace(context, state);
        }

        boolean puts(BlockPlaceContext context, BlockState state) {
            return placeBlock(context, state);
        }

        static BlockHitResult looks(Level level, Player player, ClipContext.Fluid fluid) {
            return getPlayerPOVHitResult(level, player, fluid);
        }
    }

    private static Block block(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(name));
    }

    static void run(ServerLevel level) {
        shown(level);
        drawn();
        placed(level);
        walked(level);
        made();
    }

    private static void shown(ServerLevel level) {
        p("shown components", () -> {
            var ops = GameProbe.registries().createSerializationContext(NbtOps.INSTANCE);
            StringBuilder b = new StringBuilder();
            DataComponentMap some = DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 7).set(ComponentProbe.LEVEL.get(), 3).build();
            Tag written = DataComponentMap.CODEC.encodeStart(ops, some).getOrThrow();
            b.append(written).append(DataComponentMap.CODEC.encodeStart(ops, DataComponentMap.EMPTY).getOrThrow());
            DataComponentMap read = DataComponentMap.CODEC.parse(ops, written).getOrThrow();
            b.append(read.size()).append(read.get(DataComponents.MAX_STACK_SIZE)).append(read.get(ComponentProbe.LEVEL.get())).append(read.equals(some));
            net.minecraft.nbt.CompoundTag wrong = new net.minecraft.nbt.CompoundTag();
            wrong.putInt("minecraft:max_stack_size", 1000);
            wrong.putInt("minecraft:nothing_such", 1);
            wrong.putInt("horizonprobe:level", 4);
            var result = DataComponentMap.CODEC.parse(ops, wrong);
            return b.append(result.isError()).append(result.resultOrPartial().map(m -> m.size() + "").orElse("none"));
        });
        p("shown block entity", () -> {
            BlockPos at = new BlockPos(7, 91, 7);
            BlockItemProbe.Saved it = new BlockItemProbe.Saved(at, BlockItemProbe.WITH.get().defaultBlockState());
            it.setLevel(level);
            ClientboundBlockEntityDataPacket packet = ClientboundBlockEntityDataPacket.create(it), other = ClientboundBlockEntityDataPacket.create(it, (e, r) -> {
                net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                tag.putBoolean("mine", e == it && r == level.registryAccess());
                return tag;
            });
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putInt("kept", 1);
            it.removeComponentsFromTag(tag);
            return it.getUpdateTag(level.registryAccess()) + " " + it.getUpdatePacket() + packet.getTag() + packet.getPos() + (packet.getType() == it.getType()) + other.getTag() + tag + it.getModelData().getProperties().size();
        });
        p("shown neighbour told", () -> {
            BlockPos at = new BlockPos(9, 91, 9), from = at.above();
            BlockState was = level.getBlockState(at);
            level.setBlock(at, BlockItemProbe.NEIGHBOR.get().defaultBlockState(), 2);
            BlockItemProbe.NEIGHBORED.clear();
            level.neighborChanged(at, BlockItemProbe.WITH.get(), from);
            level.neighborChanged(BlockItemProbe.NEIGHBOR.get().defaultBlockState(), at, BlockItemProbe.WITH.get(), from, true);
            // By the state given, whatever stands there; nothing for air.
            level.neighborChanged(BlockItemProbe.NEIGHBOR.get().defaultBlockState(), from, BlockItemProbe.WITH.get(), at, false);
            level.neighborChanged(from, BlockItemProbe.NEIGHBOR.get(), at);
            String told = BlockItemProbe.NEIGHBORED.toString();
            level.setBlock(at, was, 2);
            return told;
        });
        p("shown data packet", () -> {
            StringBuilder told = new StringBuilder();
            BlockItemProbe.Saved it = new BlockItemProbe.Saved(new BlockPos(7, 91, 7), BlockItemProbe.WITH.get().defaultBlockState()) {
                @Override
                protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
                    super.loadAdditional(tag, registries);
                    told.append("loaded ").append(tag).append(registries == level.registryAccess()).append(' ');
                }

                @Override
                public void handleUpdateTag(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
                    told.append("handled ").append(tag).append(' ');
                }
            };
            it.setLevel(level);
            for (int n = 0; n < 3; n++) {
                net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                if (n > 0) tag.putInt("count", n);
                if (n > 1) tag.put("components", new net.minecraft.nbt.CompoundTag());
                it.onDataPacket(null, ClientboundBlockEntityDataPacket.create(it, (e, r) -> tag), level.registryAccess());
                told.append(';');
            }
            return told;
        });
        p("shown model data", () -> {
            var a = new net.neoforged.neoforge.client.model.data.ModelProperty<String>();
            var c = new net.neoforged.neoforge.client.model.data.ModelProperty<Integer>();
            var one = net.neoforged.neoforge.client.model.data.ModelData.of(a, "x");
            var two = one.derive().with(c, 4).with(a, "y").build();
            return one.has(a) + "" + one.has(c) + one.get(a) + one.get(c) + one.getProperties().size() + two.get(a) + two.get(c) + two.getProperties().size() + net.neoforged.neoforge.client.model.data.ModelData.EMPTY.has(a)
                    + net.neoforged.neoforge.client.model.data.ModelData.builder().build().getProperties().isEmpty();
        });
        p("shown events", () -> {
            // To its block entity, where there is one: none here.
            return SHOWN.get().defaultBlockState().triggerEvent(level, new BlockPos(7, 93, 7), 1, 2);
        });
        p("shown packets", () -> {
            OwnEntityProbe.Dart d = OwnEntityProbe.DART.get().create(level);
            d.moveTo(1, 2, 3, 40, 50);
            ClientboundSetPassengersPacket riders = new ClientboundSetPassengersPacket(d);
            ClientboundMoveVehiclePacket moved = new ClientboundMoveVehiclePacket(d);
            ClientboundUpdateMobEffectPacket effect = new ClientboundUpdateMobEffectPacket(5, new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 77, 2), true);
            return (riders.getVehicle() == d.getId()) + " " + riders.getPassengers().length + " " + moved.getX() + " " + moved.getY() + " " + moved.getZ() + " " + moved.getYRot() + " " + moved.getXRot() + " " + effect.getEntityId()
                    + effect.getEffect().getRegisteredName() + effect.getEffectAmplifier() + effect.getEffectDurationTicks() + effect.shouldBlend();
        });
    }

    private static void drawn() {
        p("shown drawn", () -> {
            StringBuilder b = new StringBuilder();
            for (Block x : List.of(BlockItemProbe.WITH.get(), BlockItemProbe.CLEAR.get(), BlockItemProbe.GHOST.get(), BlockItemProbe.AIRY.get(), SHOWN.get(), PILLAR.get(), BlockItemProbe.GOING.get())) {
                BlockState s = x.defaultBlockState();
                b.append(s.getRenderShape()).append(s.isPathfindable(PathComputationType.LAND)).append(s.isPathfindable(PathComputationType.WATER)).append(s.isPathfindable(PathComputationType.AIR))
                        .append(s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)).append(x.getBlockPathType(s, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, null))
                        .append(x.canConnectRedstone(s, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP)).append(x.canConnectRedstone(s, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, null)).append(' ');
            }
            return b.append(EmptyBlockGetter.INSTANCE.getBlockState(BlockPos.ZERO)).append(EmptyBlockGetter.INSTANCE.getFluidState(BlockPos.ZERO).isEmpty()).append(EmptyBlockGetter.INSTANCE.getHeight())
                    .append(EmptyBlockGetter.INSTANCE.getMinBuildHeight()).append(EmptyBlockGetter.INSTANCE.getBlockEntity(BlockPos.ZERO)).append(EmptyBlockGetter.values().length);
        });
        p("shown fluids tagged", () -> {
            StringBuilder b = new StringBuilder();
            for (String name : List.of("water", "lava", "stone")) {
                var s = block(name).defaultBlockState().getFluidState();
                b.append(s.is(net.minecraft.tags.FluidTags.WATER)).append(s.is(net.minecraft.tags.FluidTags.LAVA)).append(' ');
            }
            return b;
        });
    }

    private static void placed(ServerLevel level) {
        FakePlayer player = new FakePlayer(level, new com.mojang.authlib.GameProfile(new java.util.UUID(3, 10), "[shower]"));
        BlockPos at = new BlockPos(4, 96, 4);
        OwnEntityProbe.Pet pet = OwnEntityProbe.PET.get().create(level);
        for (Direction face : Direction.values()) {
            p("shown placed " + face, () -> {
                level.setBlock(at, block("stone").defaultBlockState(), 2);
                level.setBlock(at.relative(face), block("air").defaultBlockState(), 2);
                BlockPlaceContext c = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, new ItemStack(PLACER.get()), new BlockHitResult(Vec3.atCenterOf(at), face, at, false));
                BlockState state = PILLAR.get().getStateForPlacement(c);
                StringBuilder b = new StringBuilder().append(state).append(PILLAR.get().defaultBlockState()).append(PLACER.get().may(c, state)).append(PLACER.get().puts(c, state)).append(level.getBlockState(at.relative(face)))
                        .append(PLACER.get().puts(c, state));
                level.setBlock(at.relative(face), block("air").defaultBlockState(), 2);
                return b;
            });
        }
        pet.setPos(4.5, 97, 4.5);
        level.addFreshEntity(pet);
        p("shown in the way", () -> {
            StringBuilder b = new StringBuilder();
            BlockState full = PILLAR.get().defaultBlockState(), ghost = BlockItemProbe.GHOST.get().defaultBlockState();
            for (BlockPos where : List.of(at, at.above(), at.above(2), at.above(3), at.above().east())) {
                BlockPlaceContext c = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, new ItemStack(PLACER.get()), new BlockHitResult(Vec3.atCenterOf(where), Direction.UP, where, true));
                b.append(level.isUnobstructed(full, where, CollisionContext.empty())).append(level.isUnobstructed(ghost, where, CollisionContext.empty()))
                        .append(level.isUnobstructed(pet, Shapes.block().move(where.getX(), where.getY(), where.getZ()))).append(level.isUnobstructed(null, Shapes.empty())).append(c.getClickedPos().equals(where)).append(' ');
            }
            // As far as it touches, and a hair more.
            for (double d : new double[] {0.55, 0.05, 0.0499, -0.5}) b.append(level.isUnobstructed(null, Shapes.create(new AABB(4.0 - d, 97, 4, 4.1 - d, 98, 5)))).append(' ');
            return b;
        });
        pet.discard();
        p("shown room", () -> {
            level.setBlock(at, block("stone").defaultBlockState(), 2);
            StringBuilder b = new StringBuilder();
            for (double[] c : new double[][] {{4.2, 97, 4.2, 4.8, 98, 4.8}, {4.2, 96.99, 4.2, 4.8, 98, 4.8}, {4.2, 96.9999999, 4.2, 4.8, 98, 4.8}, {5, 96, 4, 5.5, 97, 5}, {4.9, 96, 4, 5.5, 97, 5}, {3, 95, 3, 6, 98, 6}, {10, 120, 10, 11, 121, 11}}) {
                AABB box = new AABB(c[0], c[1], c[2], c[3], c[4], c[5]);
                b.append(level.noCollision(box)).append(level.noCollision(null, box)).append(level.noCollision(player, box)).append(' ');
            }
            return b;
        });
        p("shown looks", () -> {
            StringBuilder b = new StringBuilder();
            player.setPos(300.25, 250.5, 300.75);
            for (float[] turn : new float[][] {{0, 0}, {30, 45}, {-90, 180}, {89, -170}, {12.5F, 300}}) {
                player.setXRot(turn[0]);
                player.setYRot(turn[1]);
                BlockHitResult hit = Placer.looks(level, player, ClipContext.Fluid.SOURCE_ONLY);
                b.append(hit.getType()).append(hit.getLocation()).append(hit.getBlockPos()).append(hit.getDirection()).append(' ');
            }
            return b;
        });
        p("shown eyes", () -> player.getEyeHeight() + " " + new net.minecraft.world.entity.decoration.ArmorStand(level, 0, 0, 0).getEyeHeight() + " "
                + new net.minecraft.world.entity.item.ItemEntity(level, 0, 0, 0, ItemStack.EMPTY).getEyeHeight());
        p("shown recipes known", () -> player.getRecipeBook().contains((net.minecraft.world.item.crafting.RecipeHolder<?>) null));
    }

    private static void walked(ServerLevel level) {
        OwnEntityProbe.Pet pet = OwnEntityProbe.PET.get().create(level);
        BlockPos at = new BlockPos(20, 101, 20);
        level.setBlock(at.below(), block("stone").defaultBlockState(), 2);
        for (String name : List.of("air", "stone", "water", "lava", "short_grass", "snow", "chest", "fire", "powder_snow", "furnace", "glowstone", "bedrock", "oak_log", "oak_stairs", "tall_grass", "repeater")) {
            p("shown walked " + name, () -> {
                StringBuilder b = new StringBuilder();
                List<BlockState> states = GameBlocksProbe.states(block(name));
                for (int i = 0; i < states.size(); i += Math.max(1, states.size() / 5)) {
                    level.setBlock(at, states.get(i), 18);
                    // There, over it, beside it over stone.
                    b.append(WalkNodeEvaluator.getPathTypeStatic(pet, at)).append(' ').append(WalkNodeEvaluator.getPathTypeStatic(pet, at.above())).append(' ');
                    level.setBlock(at.east().below(), block("stone").defaultBlockState(), 18);
                    b.append(WalkNodeEvaluator.getPathTypeStatic(pet, at.east())).append("; ");
                    level.setBlock(at.east().below(), block("air").defaultBlockState(), 18);
                    level.setBlock(at, block("air").defaultBlockState(), 18);
                }
                return b;
            });
        }
        p("shown walked own", () -> {
            StringBuilder b = new StringBuilder();
            for (Block x : List.of(BlockItemProbe.WITH.get(), BlockItemProbe.GHOST.get(), PILLAR.get())) {
                level.setBlock(at, x.defaultBlockState(), 18);
                b.append(WalkNodeEvaluator.getPathTypeStatic(pet, at)).append(' ').append(WalkNodeEvaluator.getPathTypeStatic(pet, at.above())).append(' ');
            }
            level.setBlock(at, block("air").defaultBlockState(), 18);
            return b;
        });
    }

    private static void made() {
        p("shown steps", () -> {
            StringBuilder b = new StringBuilder();
            for (GenerationStep.Decoration d : GenerationStep.Decoration.values()) b.append(d).append(d.getSerializedName()).append(d.getName()).append(' ');
            return b;
        });
        p("shown rain", () -> {
            StringBuilder b = new StringBuilder().append(ServerLevel.RAIN_DELAY).append(ServerLevel.RAIN_DELAY.getMinValue()).append(' ').append(ServerLevel.RAIN_DELAY.getMaxValue());
            RandomSource random = RandomSource.create(5);
            for (int i = 0; i < 5; i++) b.append(' ').append(ServerLevel.RAIN_DELAY.sample(random)).append(' ').append(net.minecraft.util.valueproviders.UniformInt.of(-3, 3).sample(random));
            return b;
        });
        p("shown attribute", () -> {
            var a = net.neoforged.neoforge.common.NeoForgeMod.CREATIVE_FLIGHT;
            StringBuilder b = new StringBuilder().append(a.getRegisteredName()).append(a.value().getDescriptionId()).append(a.value().getDefaultValue()).append(a.value().isClientSyncable());
            for (double v : new double[] {-1, 0, -0.0, 0.1, 1, 7, Double.NaN, Double.POSITIVE_INFINITY}) b.append(' ').append(a.value().sanitizeValue(v));
            return b.append(new net.neoforged.neoforge.common.BooleanAttribute("x", true).getDefaultValue());
        });
        p("shown names", () -> Item.BASE_ATTACK_DAMAGE_ID + " " + Item.BASE_ATTACK_SPEED_ID + " " + net.minecraft.tags.BlockTags.LEAVES + net.neoforged.neoforge.common.Tags.DamageTypes.IS_TECHNICAL
                + net.minecraft.world.level.biome.Biomes.PLAINS + net.minecraft.core.registries.Registries.DIMENSION_TYPE + net.minecraft.core.registries.Registries.STRUCTURE);
    }
}
