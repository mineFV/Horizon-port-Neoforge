package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;

/** What a mod adds of its own to what the game's cauldrons and dispensers do with an item (Mekanism's fluid tanks and buckets). */
final class CauldronProbe {
    private CauldronProbe() {}

    private static final Block DISPENSER = BlockItemProbe.FACED.get();

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    private static String name(CauldronInteraction i) {
        if (i == CauldronInteraction.FILL_WATER) return "FILL_WATER";
        if (i == CauldronInteraction.FILL_LAVA) return "FILL_LAVA";
        if (i == CauldronInteraction.FILL_POWDER_SNOW) return "FILL_POWDER_SNOW";
        if (i == CauldronInteraction.SHULKER_BOX) return "SHULKER_BOX";
        if (i == CauldronInteraction.BANNER) return "BANNER";
        return i == CauldronInteraction.DYED_ITEM ? "DYED_ITEM" : i == null ? "null" : "another";
    }

    /** A dispenser's behaviour of the probe's that notes what is called of it, in the order it is. */
    private static final class Noted extends OptionalDispenseItemBehavior {
        final List<String> said = new ArrayList<>();
        final boolean works;

        Noted(boolean works) {
            this.works = works;
        }

        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            said.add("execute " + isSuccess());
            setSuccess(works);
            return ItemStack.EMPTY;
        }

        @Override
        protected void playSound(BlockSource source) {
            said.add("playSound " + isSuccess());
        }

        @Override
        protected void playAnimation(BlockSource source, Direction direction) {
            said.add("playAnimation " + direction);
        }
    }

    static void run() {
        p("cauldron maps", () -> CauldronInteraction.INTERACTIONS.getClass().getName() + CauldronInteraction.INTERACTIONS.keySet());
        for (CauldronInteraction.InteractionMap kind : List.of(CauldronInteraction.EMPTY, CauldronInteraction.WATER, CauldronInteraction.LAVA, CauldronInteraction.POWDER_SNOW)) {
            p("cauldron " + kind.name(), () -> {
                Map<Item, CauldronInteraction> map = kind.map();
                TreeSet<String> items = new TreeSet<>();
                map.forEach((item, does) -> items.add(item + "=" + name(does)));
                return map.getClass().getName() + " " + map.size() + " " + items;
            });
            p("cauldron " + kind.name() + " adds", () -> {
                Map<Item, CauldronInteraction> map = kind.map();
                Item own = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("minecraft:nether_star"));
                CauldronInteraction none = map.get(own), mine = (state, level, pos, player, hand, stack) -> net.minecraft.world.ItemInteractionResult.FAIL;
                StringBuilder s = new StringBuilder(name(none)).append(' ').append(map.containsKey(own));
                s.append(none.interact(null, null, null, null, null, null)).append(' ');
                s.append(map.put(own, mine) == none).append(map.get(own) == mine).append(map.size()).append(' ');
                s.append(map.put(own, none) == mine).append(map.remove(own) == none).append(map.remove(own) == none).append(map.get(own) == none).append(map.size());
                return s.append(kind.equals(new CauldronInteraction.InteractionMap(kind.name(), map))).append(CauldronInteraction.INTERACTIONS.get(kind.name()) == kind);
            });
        }
        p("cauldron default interactions", () -> {
            Map<Item, CauldronInteraction> map = new java.util.LinkedHashMap<>();
            CauldronInteraction.addDefaultInteractions(map);
            StringBuilder s = new StringBuilder();
            map.forEach((item, does) -> s.append(item).append('=').append(name(does)).append(' '));
            return s;
        });
        p("cauldron codec", () -> String.valueOf(CauldronInteraction.CODEC));
        p("dispense", () -> {
            StringBuilder s = new StringBuilder();
            for (boolean works : new boolean[] {true, false}) {
                Noted noted = new Noted(works);
                s.append(noted.isSuccess()).append(' ');
                for (Direction facing : new Direction[] {Direction.NORTH, Direction.UP}) {
                    BlockSource source = new BlockSource(null, BlockPos.ZERO, DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, facing), null);
                    s.append(noted.dispense(source, new ItemStack(net.minecraft.world.item.Items.STONE)).isEmpty()).append(noted.said).append(' ');
                    noted.said.clear();
                }
            }
            return s;
        });
    }
}
