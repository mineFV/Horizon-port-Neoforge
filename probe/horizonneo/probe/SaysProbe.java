package horizonneo.probe;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.holdersets.AnyHolderSet;

/**
 * What the game asks of an item or a block besides using it, and what those that say nothing of it answer: comparators, redstone, turning, what begins to break it; piglins, endermen, wear; and a
 * tool's component asked of blocks, its rules in their order (essais' explore Says asks the same of all the game's items).
 */
final class SaysProbe {
    private SaysProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    private static Block block(String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(name));
    }

    private static net.minecraft.core.HolderSet<Block> of(String... names) {
        return net.minecraft.core.HolderSet.direct(java.util.Arrays.stream(names).map(name -> block(name).defaultBlockState().getBlockHolder()).toList());
    }

    static void run(ServerLevel level) {
        p("a block that says nothing", () -> {
            StringBuilder b = new StringBuilder();
            BlockPos at = new BlockPos(9, 90, 9);
            for (Block x : List.of(BlockItemProbe.WITH.get(), BlockItemProbe.CLEAR.get(), BlockItemProbe.HARD.get())) {
                BlockState s = x.defaultBlockState();
                s.attack(level, at, null);
                b.append(s.hasAnalogOutputSignal()).append(s.getAnalogOutputSignal(level, at)).append(s.getDirectSignal(level, at, Direction.UP)).append(s.getSignal(level, at, Direction.UP));
                b.append(s.rotate(Rotation.CLOCKWISE_90) == s).append(s.rotate(level, at, Rotation.CLOCKWISE_180) == s).append(s.mirror(Mirror.LEFT_RIGHT) == s).append(s.skipRendering(s, Direction.EAST));
                b.append(s.canRedstoneConnectTo(level, at, Direction.NORTH)).append(s.canRedstoneConnectTo(level, at, null)).append(s.getBlockPathType(level, at, null));
                b.append(s.shouldDisplayFluidOverlay(level, at, net.minecraft.world.level.material.Fluids.WATER.defaultFluidState())).append(' ');
            }
            return b;
        });
        p("a stack's changes put in the place of others", () -> {
            net.minecraft.core.component.PatchedDataComponentMap map = new net.minecraft.core.component.PatchedDataComponentMap(net.minecraft.core.component.DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 64).build());
            map.set(DataComponents.MAX_STACK_SIZE, 5);
            map.set(DataComponents.DAMAGE, 3);
            net.minecraft.core.component.DataComponentPatch patch = net.minecraft.core.component.DataComponentPatch.builder().set(DataComponents.MAX_DAMAGE, 9).remove(DataComponents.MAX_STACK_SIZE).build();
            map.restorePatch(patch);
            StringBuilder b = new StringBuilder();
            b.append(map.get(DataComponents.MAX_STACK_SIZE)).append(' ').append(map.get(DataComponents.DAMAGE)).append(' ').append(map.get(DataComponents.MAX_DAMAGE)).append(' ').append(map.asPatch().size());
            map.set(DataComponents.DAMAGE, 1);
            b.append(' ').append(map.asPatch().size()).append(' ').append(patch.size());
            map.restorePatch(net.minecraft.core.component.DataComponentPatch.EMPTY);
            return b.append(' ').append(map.get(DataComponents.MAX_STACK_SIZE)).append(' ').append(map.get(DataComponents.DAMAGE)).append(' ').append(map.asPatch().isEmpty());
        });
        p("items piglins and endermen look at", () -> {
            StringBuilder b = new StringBuilder();
            for (Item one : List.of(net.minecraft.world.item.Items.DIAMOND, net.minecraft.world.item.Items.STICK, net.minecraft.world.item.Items.DIAMOND_SWORD, BlockItemProbe.ITEM.get())) {
                ItemStack s = new ItemStack(one);
                b.append(s.getItem().isPiglinCurrency(s)).append(s.getItem().makesPiglinsNeutral(s, null)).append(s.getItem().isEnderMask(s, null, null)).append(s.getItem().canWalkOnPowderedSnow(s, null)).append(' ');
            }
            return b;
        });
        p("the wear an item takes", () -> {
            ItemStack s = new ItemStack(BlockItemProbe.ITEM.get());
            return s.canElytraFly(null) + " " + s.elytraFlightTick(null, 20) + " " + s.getItem().damageItem(s, 3, (net.minecraft.world.entity.LivingEntity) null, broken -> {}) + " " + s.getItem().damageItem(s, 0, (net.minecraft.world.entity.LivingEntity) null, broken -> {});
        });
        p("a tool by its rules", () -> {
            StringBuilder b = new StringBuilder();
            var any = new AnyHolderSet<>(BuiltInRegistries.BLOCK.asLookup());
            Tool.Rule all = new Tool.Rule(any, Optional.empty(), Optional.of(true));
            Tool.Rule stones = new Tool.Rule(of("oak_stairs", "kelp"), Optional.of(7.0F), Optional.of(true));
            Tool.Rule fast = new Tool.Rule(of("powder_snow"), Optional.of(9.5F), Optional.empty());
            Tool.Rule denied = new Tool.Rule(of("kelp"), Optional.empty(), Optional.of(false));
            for (List<Tool.Rule> rules : List.of(List.<Tool.Rule>of(), List.of(all), List.of(denied, all), List.of(all, denied),
                    List.of(stones, fast), List.of(denied, stones, fast, all))) {
                ItemStack s = new ItemStack(BlockItemProbe.ITEM.get());
                b.append(s.getDestroySpeed(block("oak_stairs").defaultBlockState())).append(s.isCorrectToolForDrops(block("oak_stairs").defaultBlockState()));
                s.set(DataComponents.TOOL, new Tool(rules, 1.5F, 0));
                for (String name : List.of("oak_stairs", "kelp", "powder_snow", "seagrass", "water")) {
                    BlockState on = block(name).defaultBlockState();
                    b.append(s.getDestroySpeed(on)).append(s.isCorrectToolForDrops(on)).append(s.getItem().getDestroySpeed(s, on)).append(s.getItem().isCorrectToolForDrops(s, on)).append(' ');
                }
                b.append("| ");
            }
            return b.append(any.contains(block("oak_stairs").defaultBlockState().getBlockHolder()));
        });
    }
}
