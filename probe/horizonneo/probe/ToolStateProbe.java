package horizonneo.probe;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** What a tool makes of a block (getToolModifiedState), on some of the game's of each kind, all their states. Called by GameBlocksProbe, a world open. */
final class ToolStateProbe {
    private ToolStateProbe() {}

    /** A tool of the probe's that does all a tool can. */
    static final DeferredHolder<Item, Item> ALL = ComponentProbe.ITEMS.register("probe_tool", () -> new Item(new Item.Properties()) {
        @Override
        public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
            return true;
        }
    });

    /** Touches the class, for its item to be registered. */
    static void init() {}

    /** As GameBlocksProbe.BLOCKS: the blocks, as Horizon says them. */
    static final String[] BLOCKS = {
        "minecraft:spruce_log axis=x|y|z;minecraft:spruce_log[axis=y] false 1073741824 0 0",
        "minecraft:stripped_spruce_log axis=x|y|z;minecraft:stripped_spruce_log[axis=y] false 1073741824 0 0",
        "minecraft:copper_block ;minecraft:copper_block false 1077936128 0 0",
        "minecraft:exposed_copper ;minecraft:exposed_copper false 1077936128 0 0",
        "minecraft:cut_copper_slab type=top|bottom|double,waterlogged=true|false;minecraft:cut_copper_slab[type=bottom,waterlogged=false] false 1077936128 0 0",
        "minecraft:exposed_cut_copper_slab type=top|bottom|double,waterlogged=true|false;minecraft:exposed_cut_copper_slab[type=bottom,waterlogged=false] false 1077936128 0 0",
        "minecraft:weathered_cut_copper_slab type=top|bottom|double,waterlogged=true|false;minecraft:weathered_cut_copper_slab[type=bottom,waterlogged=false] false 1077936128 0 0",
        "minecraft:oxidized_cut_copper_slab type=top|bottom|double,waterlogged=true|false;minecraft:oxidized_cut_copper_slab[type=bottom,waterlogged=false] false 1077936128 0 0",
        "minecraft:waxed_weathered_cut_copper_slab type=top|bottom|double,waterlogged=true|false;minecraft:waxed_weathered_cut_copper_slab[type=bottom,waterlogged=false] false 1077936128 0 0",
        "minecraft:waxed_copper_block ;minecraft:waxed_copper_block false 1077936128 0 0",
        "minecraft:dirt ;minecraft:dirt false 1056964608 0 0",
        "minecraft:coarse_dirt ;minecraft:coarse_dirt false 1056964608 0 0",
        "minecraft:rooted_dirt ;minecraft:rooted_dirt false 1056964608 0 0",
        "minecraft:grass_block snowy=true|false;minecraft:grass_block[snowy=false] false 1058642330 0 0",
        "minecraft:podzol snowy=true|false;minecraft:podzol[snowy=false] false 1056964608 0 0",
        "minecraft:dirt_path ;minecraft:dirt_path false 1059481190 0 0",
        "minecraft:farmland moisture=0|1|2|3|4|5|6|7;minecraft:farmland[moisture=0] false 1058642330 0 0",
        "minecraft:campfire facing=north|south|west|east,lit=true|false,signal_fire=true|false,waterlogged=true|false;minecraft:campfire[facing=north,lit=true,signal_fire=false,waterlogged=false] false 1073741824 15 0",
        "minecraft:candle candles=1|2|3|4,lit=true|false,waterlogged=true|false;minecraft:candle[candles=1,lit=false,waterlogged=false] false 1036831949 0 0",
        "minecraft:candle_cake lit=true|false;minecraft:candle_cake[lit=false] false 1056964608 0 0",
        "minecraft:twisting_vines age=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15|16|17|18|19|20|21|22|23|24|25;minecraft:twisting_vines[age=0] false 0 0 0",
    };

    private static final List<ItemAbility> ALL_OF_THEM = List.of(ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF, ItemAbilities.SHOVEL_FLATTEN, ItemAbilities.SHOVEL_DOUSE, ItemAbilities.HOE_TILL,
            ItemAbilities.FIRESTARTER_LIGHT, ItemAbilities.SHEARS_TRIM, ItemAbilities.SHEARS_CARVE);

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    static void run(ServerLevel level) {
        BlockPos at = new BlockPos(5, 100, 5);
        FakePlayer player = new FakePlayer(level, new com.mojang.authlib.GameProfile(new java.util.UUID(5, 8), "tooled"));
        BlockState air = block("minecraft:air").defaultBlockState();
        level.setBlock(at.above(), air, 2);
        for (String said : BLOCKS) {
            Block b = block(said.substring(0, said.indexOf(' ')));
            p("tools on " + b, () -> {
                StringBuilder s = new StringBuilder();
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ALL.get()));
                for (BlockState state : GameBlocksProbe.states(b)) {
                    for (ItemAbility ability : ALL_OF_THEM) {
                        BlockState made = state.getToolModifiedState(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)), ability, true);
                        if (made != null) s.append(state).append(' ').append(ability.name()).append(' ').append(made).append("; ");
                    }
                }
                return s;
            });
        }
        p("tools on what is covered", () -> {
            StringBuilder s = new StringBuilder();
            level.setBlock(at.above(), block("minecraft:stone").defaultBlockState(), 2);
            for (String id : new String[] {"dirt", "coarse_dirt", "rooted_dirt", "dirt_path", "grass_block", "spruce_log"}) for (ItemAbility ability : ALL_OF_THEM) {
                BlockState made = block("minecraft:" + id).defaultBlockState().getToolModifiedState(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.DOWN, at, false)), ability, true);
                if (made != null) s.append(id).append(' ').append(ability.name()).append(' ').append(made).append("; ");
            }
            level.setBlock(at.above(), air, 2);
            return s;
        });
        p("tools that can't", () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ComponentProbe.PLAIN.value()));
            return block("minecraft:dirt").defaultBlockState().getToolModifiedState(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)), ItemAbilities.HOE_TILL, true);
        });
        p("tools heard of", () -> {
            StringBuilder s = new StringBuilder();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ALL.get()));
            int[] how = {0};
            java.util.function.Consumer<BlockEvent.BlockToolModificationEvent> hears = e -> {
                if (e.getPlayer() != player) return;
                s.append(e.getItemAbility().name()).append(e.isSimulated()).append(e.getPos()).append(e.getState()).append(e.getFinalState()).append(e.getHeldItemStack().getItem() == ALL.get()).append(e.getContext().getClickedFace()).append(e.getLevel() == level);
                if (how[0] == 1) e.setCanceled(true);
                if (how[0] == 2) e.setFinalState(block("minecraft:stone").defaultBlockState());
            };
            NeoForge.EVENT_BUS.addListener(BlockEvent.BlockToolModificationEvent.class, hears);
            for (; how[0] < 3; how[0]++) {
                s.append(" makes ").append(block("minecraft:dirt").defaultBlockState().getToolModifiedState(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)), ItemAbilities.HOE_TILL, true));
            }
            return s;
        });
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
