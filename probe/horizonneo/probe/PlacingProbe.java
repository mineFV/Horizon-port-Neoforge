package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.common.util.FakePlayer;

/** A block about to be placed, one broken, blown up, put back; what a block does when it says nothing of its own. Called by GameBlocksProbe, a world open. */
final class PlacingProbe {
    private PlacingProbe() {}

    /** What a block that says nothing of its own does, asked as the game asks it (through its state). */
    static final class Plain extends Block {
        Plain(BlockBehaviour.Properties properties) {
            super(properties);
        }
    }

    private static Block block(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(name));
    }

    private static ItemStack stack(String name, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(name)), count);
    }

    static void run(ServerLevel level) {
        FakePlayer player = new FakePlayer(level, new com.mojang.authlib.GameProfile(new java.util.UUID(3, 9), "[placer]"));
        BlockPos at = new BlockPos(4, 90, 4);
        looks(player);
        for (String there : List.of("air", "stone", "short_grass", "water", "snow", "chest", "light")) {
            for (Direction face : Direction.values()) {
                p("placed on " + there + " " + face, () -> {
                    level.setBlock(at, block(there).defaultBlockState(), 2);
                    level.setBlock(at.relative(face), Blocks.AIR.defaultBlockState(), 2);
                    player.setXRot(20);
                    player.setYRot(100);
                    BlockHitResult hit = new BlockHitResult(new Vec3(4.5, 90.25, 4.75), face, at, false);
                    BlockPlaceContext c = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack("furnace", 1), hit);
                    BlockPlaceContext beside = BlockPlaceContext.at(c, at.above(5), Direction.WEST), own = new BlockPlaceContext(player, InteractionHand.OFF_HAND, stack(there.equals("short_grass") ? "short_grass" : "stone", 1), hit);
                    StringBuilder b = new StringBuilder();
                    b.append(c.getClickedPos()).append(c.replacingClickedOnBlock()).append(c.canPlace()).append(' ').append(java.util.Arrays.toString(c.getNearestLookingDirections())).append(c.getNearestLookingDirection())
                            .append(c.getNearestLookingVerticalDirection()).append(c.getHorizontalDirection()).append(' ').append(c.getClickedFace()).append(c.getClickLocation()).append(c.isInside()).append(c.getHand());
                    b.append(' ').append(beside.getClickedPos()).append(beside.getClickLocation()).append(beside.getClickedFace()).append(beside.replacingClickedOnBlock()).append(' ').append(own.getClickedPos()).append(own.replacingClickedOnBlock());
                    BlockPlaceContext of = new BlockPlaceContext(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                    return b.append(' ').append(of.getClickedPos()).append(of.getItemInHand());
                });
            }
        }
        plain(level, at);
        broken(level, player, at);
        p("cauldron", () -> LayeredCauldronBlock.LEVEL + " " + LayeredCauldronBlock.LEVEL.getPossibleValues() + " " + LayeredCauldronBlock.LEVEL.getName());
        p("property's names", () -> net.minecraft.Util.getPropertyName(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, Direction.UP) + " " + net.minecraft.Util.getPropertyName(LayeredCauldronBlock.LEVEL, 2));
        for (List<String> sherds : java.util.Arrays.asList(null, List.<String>of(), List.of("minecraft:brick", "minecraft:angler_pottery_sherd", "minecraft:brick", "minecraft:arms_up_pottery_sherd"), List.of("minecraft:angler_pottery_sherd"),
                List.of("probe:none"), List.of("minecraft:brick", "minecraft:brick", "minecraft:brick", "minecraft:brick", "minecraft:arms_up_pottery_sherd"))) {
            p("pot " + sherds, () -> {
                net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
                if (sherds != null) {
                    for (String one : sherds) list.add(net.minecraft.nbt.StringTag.valueOf(one));
                    tag.put("sherds", list);
                }
                PotDecorations pot = PotDecorations.load(tag);
                return pot.back() + " " + pot.left() + " " + pot.right() + " " + pot.front() + " " + pot.equals(PotDecorations.EMPTY);
            });
        }
        p("pot of a number", () -> {
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putInt("sherds", 3);
            return PotDecorations.load(tag).equals(PotDecorations.EMPTY);
        });
        p("pot of nothing", () -> PotDecorations.load(null).equals(PotDecorations.EMPTY));
        stacks();
        p("begins to use", () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack("stick", 3));
            var said = net.minecraft.world.item.ItemUtils.startUsingInstantly(level, player, InteractionHand.MAIN_HAND);
            boolean using = player.isUsingItem();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return said.getResult() + " " + said.getObject() + " " + using;
        });
        p("permission unknown", () -> net.neoforged.neoforge.server.permission.PermissionAPI.getOfflinePermission(new java.util.UUID(1, 2), new net.neoforged.neoforge.server.permission.nodes.PermissionNode<>("probe", "none",
                net.neoforged.neoforge.server.permission.nodes.PermissionTypes.BOOLEAN, (a, b, c) -> true)));
        p("one who crafts", () -> {
            CommonHooks.setCraftingPlayer(player);
            boolean there = CommonHooks.getCraftingPlayer() == player;
            CommonHooks.setCraftingPlayer(null);
            return there + " " + CommonHooks.getCraftingPlayer();
        });
        p("kinds", () -> {
            EntityType<?> pig = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.withDefaultNamespace("pig"));
            var pigs = net.minecraft.advancements.critereon.EntityTypePredicate.of(pig);
            return pigs.matches(pig) + " " + pigs.matches(EntityType.ITEM) + " " + net.minecraft.advancements.critereon.EntityTypePredicate.CODEC.encodeStart(GameProbe.registries().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), pigs);
        });
    }

    private static void looks(FakePlayer player) {
        for (int pitch = -90; pitch <= 90; pitch += 9) {
            int down = pitch;
            p("looks " + pitch, () -> {
                StringBuilder b = new StringBuilder();
                for (int yaw = -180; yaw <= 180; yaw += 9) {
                    player.setXRot(down);
                    player.setYRot(yaw + 3);
                    player.setYHeadRot(yaw);
                    for (Direction d : Direction.orderedByNearest(player)) b.append(d.getSerializedName().charAt(0));
                    b.append(' ');
                }
                return b;
            });
        }
    }

    private static void plain(ServerLevel level, BlockPos at) {
        Block plain = BlockItemProbe.WITH.get(), ghost = BlockItemProbe.GHOST.get(), hard = BlockItemProbe.HARD.get(), grassy = BlockItemProbe.GRASSY.get();
        for (Block one : List.of(plain, ghost, hard, grassy)) {
            BlockState state = one.defaultBlockState();
            p("plain " + one, () -> {
                StringBuilder b = new StringBuilder();
                b.append(one.getStateForPlacement(null) == state).append(state.updateShape(Direction.UP, Blocks.AIR.defaultBlockState(), level, at, at.above()) == state).append(state.canSurvive(level, at)).append(' ');
                b.append(one.getExplosionResistance()).append(' ').append(state.getExplosionResistance(level, at, null)).append(' ').append(state.getPistonPushReaction()).append(' ').append(state.isFlammable(level, at, Direction.UP)).append(' ');
                b.append(state.getExpDrop(level, at, null, null, ItemStack.EMPTY)).append(' ').append(Block.updateFromNeighbourShapes(state, level, at) == state).append(' ').append(one.playerWillDestroy(level, at, state, null) == state);
                return b;
            });
            p("plain shapes " + one, () -> state.getShape(level, at).toAabbs() + " " + state.getCollisionShape(level, at).toAabbs() + " " + state.getCollisionShape(level, at, CollisionContext.empty()).toAabbs() + " " + state.getOcclusionShape(level, at).toAabbs() + " "
                    + state.getBlockSupportShape(level, at).toAabbs() + " " + state.getInteractionShape(level, at).toAabbs() + " " + state.getVisualShape(level, at, CollisionContext.empty()).toAabbs());
            p("plain replaced " + one, () -> {
                level.setBlock(at, state, 2);
                FakePlayer player = new FakePlayer(level, new com.mojang.authlib.GameProfile(new java.util.UUID(3, 10), "[other]"));
                BlockHitResult hit = new BlockHitResult(new Vec3(4.5, 91, 4.5), Direction.UP, at, false);
                return new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack("furnace", 1), hit).replacingClickedOnBlock() + " " + new BlockPlaceContext(player, InteractionHand.MAIN_HAND, new ItemStack(one), hit).replacingClickedOnBlock() + " "
                        + new BlockPlaceContext(player, InteractionHand.MAIN_HAND, ItemStack.EMPTY, hit).replacingClickedOnBlock();
            });
        }
        level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
    }

    private static void broken(ServerLevel level, FakePlayer player, BlockPos at) {
        for (GameType type : GameType.values()) {
            p("breaks as " + type, () -> {
                level.setBlock(at, block("stone").defaultBlockState(), 2);
                var event = CommonHooks.fireBlockBreak(level, type, player, at, level.getBlockState(at));
                return event.isCanceled() + " " + event.getPos() + " " + event.getState() + " " + (event.getPlayer() == player) + " " + (event.getLevel() == level);
            });
        }
        p("put back", () -> {
            level.setBlock(at, block("stone").defaultBlockState(), 2);
            BlockSnapshot was = BlockSnapshot.create(level.dimension(), level, at), like = BlockSnapshot.create(level.dimension(), level, at, 2);
            level.setBlock(at, block("glowstone").defaultBlockState(), 2);
            String now = was.getState() + " " + was.getCurrentState() + " " + was.getFlags() + " " + like.getFlags() + " " + was.getPos() + " " + was.getTag() + " " + was.getDimension() + " " + (was.getLevel() == level) + " " + was.equals(like);
            boolean done = was.restore(2);
            return now + " " + done + " " + level.getBlockState(at) + " " + was.restore(2) + " " + level.getBlockState(at);
        });
        p("no one refuses", () -> net.neoforged.neoforge.event.EventHooks.onBlockPlace(player, BlockSnapshot.create(level.dimension(), level, at), Direction.UP) + " "
                + net.neoforged.neoforge.event.EventHooks.onExplosionStart(level, new Explosion(level, null, 0, 0, 0, 1, false, Explosion.BlockInteraction.KEEP)));
        p("explosion", () -> {
            Explosion one = new Explosion(level, player, 1.5, 2.5, -3.5, 4.25F, true, Explosion.BlockInteraction.DESTROY_WITH_DECAY), other = new Explosion(level, null, 1, 2, 3, 1, false, Explosion.BlockInteraction.KEEP);
            return one.center() + " " + one.radius() + " " + one.interactsWithBlocks() + " " + one.getBlockInteraction() + " " + (one.getDirectSourceEntity() == player) + " " + other.interactsWithBlocks() + " " + one.getToBlow() + " " + one.getHitPlayers();
        });
        p("resists", () -> {
            Explosion one = new Explosion(level, null, 1, 2, 3, 1, false, Explosion.BlockInteraction.KEEP);
            StringBuilder b = new StringBuilder();
            for (String name : List.of("stone", "water", "air", "bedrock", "glowstone")) b.append(block(name).defaultBlockState().getExplosionResistance(level, at, one)).append(' ').append(block(name).defaultBlockState().getFluidState().getExplosionResistance(level, at, one)).append(' ');
            return b;
        });
        p("blown up", () -> {
            level.setBlock(at, block("stone").defaultBlockState(), 2);
            level.getBlockState(at).onBlockExploded(level, at, new Explosion(level, null, 1, 2, 3, 1, false, Explosion.BlockInteraction.KEEP));
            return level.getBlockState(at);
        });
    }

    /** Two stacks on the ground made one, and those a blast drops (what a mod's access transformer opens, by reflection). */
    private static void stacks() {
        int[][] counts = {{1, 1}, {40, 20}, {40, 30}, {64, 1}, {64, 64}, {60, 4}, {5, 60}};
        p("merged", () -> {
            StringBuilder b = new StringBuilder();
            for (int[] c : counts) {
                for (int most : new int[] {16, 64, 100}) {
                    ItemStack one = stack("stick", c[0]), other = stack("stick", c[1]);
                    b.append(ItemEntity.areMergable(one, other)).append(' ');
                    b.append(ItemEntity.merge(one, other, most)).append('/').append(one).append('/').append(other).append(", ");
                }
            }
            return b.append(ItemEntity.areMergable(stack("stick", 1), stack("stone", 1))).append(ItemEntity.areMergable(ItemStack.EMPTY, stack("stone", 1))).append(ItemEntity.areMergable(stack("ender_pearl", 9), stack("ender_pearl", 9)));
        });
        p("dropped together", () -> MatcherProbe.asked(() -> {
            Method add = Explosion.class.getDeclaredMethod("addOrAppendStack", List.class, ItemStack.class, BlockPos.class);
            add.setAccessible(true);
            List<com.mojang.datafixers.util.Pair<ItemStack, BlockPos>> all = new ArrayList<>();
            StringBuilder b = new StringBuilder();
            int n = 0;
            for (Object[] one : new Object[][] {{"stick", 3}, {"stone", 5}, {"stick", 4}, {"stick", 20}, {"stick", 1}, {"stone", 16}, {"stick", 60}, {"stick", 2}, {"stone", 64}}) {
                add.invoke(null, all, stack((String) one[0], (int) one[1]), new BlockPos(n++, 0, 0));
                b.append(all.stream().map(e -> e.getFirst() + "@" + e.getSecond().getX()).toList()).append(' ');
            }
            return b;
        }));
    }
}
