package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;

/**
 * The game's blocks as a machine meets them in the world: each state's properties, the fluid it holds, what it is, what a
 * bucket takes from it and whether a fluid can be put in; a level's writes, its rules and events; flowing fluids' states.
 * In a server, its overworld; with the stand-ins, a world of the probe's (probe/natives/HorizonAsk.java).
 */
final class GameBlocksProbe {
    private GameBlocksProbe() {}

    /**
     * What Horizon says of each (HorizonWorld.states, stateInfo): its properties, then its default state; whether it can be
     * replaced, how hard it is (its bits), its light and how it resists a blast (bits; only of those PlacingProbe asks). Written here from 1.21.1's own blocks (`dump`'s facts).
     */
    static final String[] BLOCKS = {
        "minecraft:air ;minecraft:air true 0 0 0",
        "minecraft:cave_air ;minecraft:cave_air true 0 0 0",
        "minecraft:void_air ;minecraft:void_air true 0 0 0",
        "minecraft:water level=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15;minecraft:water[level=0] true 1120403456 0 1120403456",
        "minecraft:lava level=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15;minecraft:lava[level=0] true 1120403456 15 1120403456",
        "minecraft:bubble_column drag=true|false;minecraft:bubble_column[drag=true] true 0 0 0",
        "minecraft:kelp age=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15|16|17|18|19|20|21|22|23|24|25;minecraft:kelp[age=0] false 0 0 0",
        "minecraft:kelp_plant ;minecraft:kelp_plant false 0 0 0",
        "minecraft:seagrass ;minecraft:seagrass true 0 0 0",
        "minecraft:tall_seagrass half=upper|lower;minecraft:tall_seagrass[half=lower] true 0 0 0",
        "minecraft:powder_snow ;minecraft:powder_snow false 1048576000 0 0",
        "minecraft:cobweb ;minecraft:cobweb false 1082130432 0 1082130432",
        "minecraft:sweet_berry_bush age=0|1|2|3;minecraft:sweet_berry_bush[age=0] false 0 0 0",
        "minecraft:honey_block ;minecraft:honey_block false 0 0 0",
        "minecraft:slime_block ;minecraft:slime_block false 0 0 0",
        "minecraft:hay_block axis=x|y|z;minecraft:hay_block[axis=y] false 1056964608 0 1056964608",
        "minecraft:red_bed facing=north|south|west|east,occupied=true|false,part=head|foot;minecraft:red_bed[facing=north,occupied=false,part=foot] false 1045220557 0 1045220557",
        "minecraft:farmland moisture=0|1|2|3|4|5|6|7;minecraft:farmland[moisture=0] false 1058642330 0 1058642330",
        "minecraft:white_wool ;minecraft:white_wool false 1061997773 0 1061997773",
        "minecraft:white_carpet ;minecraft:white_carpet false 1036831949 0 1036831949",
        "minecraft:sand ;minecraft:sand false 1056964608 0 1056964608",
        "minecraft:oak_planks ;minecraft:oak_planks false 1073741824 0 1077936128",
        "minecraft:amethyst_block ;minecraft:amethyst_block false 1069547520 0 1069547520",
        "minecraft:vine east=true|false,north=true|false,south=true|false,up=true|false,west=true|false;minecraft:vine[east=false,north=false,south=false,up=false,west=false] true 1045220557 0 1045220557",
        "minecraft:oak_stairs facing=north|south|west|east,half=top|bottom,shape=straight|inner_left|inner_right|outer_left|outer_right,waterlogged=true|false;minecraft:oak_stairs[facing=north,half=bottom,shape=straight,waterlogged=false] false 1073741824 0 0",
        "minecraft:barrier waterlogged=true|false;minecraft:barrier[waterlogged=false] false -1082130432 0 0",
        "minecraft:stone ;minecraft:stone false 1069547520 0 1086324736",
        "minecraft:short_grass ;minecraft:short_grass true 0 0 0",
        "minecraft:chest facing=north|south|west|east,type=single|left|right,waterlogged=true|false;minecraft:chest[facing=north,type=single,waterlogged=false] false 1075838976 0 0",
        "minecraft:snow layers=1|2|3|4|5|6|7|8;minecraft:snow[layers=1] true 1036831949 0 0",
        "minecraft:glowstone ;minecraft:glowstone false 1050253722 15 1050253722",
        "minecraft:furnace facing=north|south|west|east,lit=true|false;minecraft:furnace[facing=north,lit=false] false 1080033280 13 0",
        "minecraft:bedrock ;minecraft:bedrock false -1082130432 0 1247525376",
        "minecraft:oak_log axis=x|y|z;minecraft:oak_log[axis=y] false 1073741824 0 0",
        "minecraft:light level=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15,waterlogged=true|false;minecraft:light[level=15,waterlogged=false] true -1082130432 0 0",
        "minecraft:repeater delay=1|2|3|4,facing=north|south|west|east,locked=true|false,powered=true|false;minecraft:repeater[delay=1,facing=north,locked=false,powered=false] false 0 0 0",
        "minecraft:tall_grass half=upper|lower;minecraft:tall_grass[half=lower] true 0 0 0",
        "minecraft:ice ;minecraft:ice false " + Float.floatToRawIntBits(0.5F) + " 0 0",
        "minecraft:soul_sand ;minecraft:soul_sand false " + Float.floatToRawIntBits(0.5F) + " 0 0",
        "minecraft:magma_block ;minecraft:magma_block false " + Float.floatToRawIntBits(0.5F) + " 3 0",
        "minecraft:grass_block snowy=true|false;minecraft:grass_block[snowy=false] false " + Float.floatToRawIntBits(0.6F) + " 0 0",
        "minecraft:dirt ;minecraft:dirt false " + Float.floatToRawIntBits(0.5F) + " 0 0",
        "minecraft:oak_fence east=true|false,north=true|false,south=true|false,waterlogged=true|false,west=true|false;minecraft:oak_fence[east=false,north=false,south=false,waterlogged=false,west=false] false " + Float.floatToRawIntBits(2.0F) + " 0 0",
        "minecraft:oak_door facing=north|south|west|east,half=upper|lower,hinge=left|right,open=true|false,powered=true|false;minecraft:oak_door[facing=north,half=lower,hinge=left,open=false,powered=false] false " + Float.floatToRawIntBits(3.0F)
                + " 0 0",
        "minecraft:fire age=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15,east=true|false,north=true|false,south=true|false,up=true|false,west=true|false;minecraft:fire[age=0,east=false,north=false,south=false,up=false,west=false] true 0 15 0",
    };

    /** Minecraft 26.3's names of the rules, and 1.21.1's defaults. */
    static final String[] RULES = {
        "block_explosion_drop_decay=true", "advance_time=true", "spawn_mobs=true", "keep_inventory=false", "lava_source_conversion=false", "limited_crafting=false", "mob_griefing=true",
        "water_source_conversion=true", "advance_weather=true",
    };

    /** What Horizon says of the items asked as food (HorizonWorld.food), written from Minecraft 26.3's own items: their numbers, bits where they aren't whole. */
    static final String[] FOODS = {
        "minecraft:apple=4 " + Float.floatToRawIntBits(2.4F) + " false " + Float.floatToRawIntBits(1.6F) + " - 0",
        "minecraft:mushroom_stew=6 " + Float.floatToRawIntBits(7.2000003F) + " false " + Float.floatToRawIntBits(1.6F) + " 1*minecraft:bowl 0",
        "minecraft:golden_apple=4 " + Float.floatToRawIntBits(9.6F) + " true " + Float.floatToRawIntBits(1.6F) + " - 2",
        "minecraft:dried_kelp=1 " + Float.floatToRawIntBits(0.6F) + " false " + Float.floatToRawIntBits(0.8F) + " - 0",
        "minecraft:rotten_flesh=4 " + Float.floatToRawIntBits(0.8F) + " false " + Float.floatToRawIntBits(1.6F) + " - 1",
    };

    /** The game events heard in a server (InServer), as the probe's world writes the ones it is told. */
    static final StringBuilder HEARD = new StringBuilder();

    private static final BlockPos AT = new BlockPos(3, 100, 3);

    static void run() {
        Class<?> world = null;
        try {
            if (GameProbe.LEVEL == null) {
                world = Class.forName("net.minecraft.world.level.HorizonAsk");
                world.getMethod("open", String[].class, String[].class, String[].class).invoke(null, java.util.stream.Stream.of(BLOCKS, ToolStateProbe.BLOCKS, PlantProbe.BLOCKS).flatMap(java.util.Arrays::stream).toArray(String[]::new), RULES, FOODS);
            }
            questions(GameProbe.level());
            foods();
            StringBuilder heard = world == null ? HEARD : (StringBuilder) world.getField("HEARD").get(null);
            p("game events heard", () -> heard.toString().replace('\n', ';'));
            PlacingProbe.run(GameProbe.level());
            OwnEntityProbe.run(GameProbe.level());
            ShownProbe.run(GameProbe.level());
            SaysProbe.run(GameProbe.level());
            VirtualsProbe.world(GameProbe.level());
            ToolStateProbe.run(GameProbe.level());
            PlaceCodecProbe.run();
            if (world != null) world.getMethod("close").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    private static void questions(ServerLevel level) {
        BlockState air = block("minecraft:air").defaultBlockState();
        for (String said : BLOCKS) {
            String id = said.substring(0, said.indexOf(' '));
            Block b = block(id);
            p("game block " + id, () -> b.getStateDefinition() + " " + b.defaultBlockState() + " " + (b instanceof BucketPickup) + " " + (b instanceof LiquidBlockContainer) + " " + b.getStateDefinition().any() + " "
                    + properties(b));
            for (BlockState s : states(b)) {
                p("game state " + s, () -> fluid(s.getFluidState()) + " " + s.isAir() + " " + s.liquid() + " " + s.canBeReplaced() + " " + s.getDestroySpeed(level, AT) + " " + s.getLightEmission());
            }
            // Each in the world: set, found there, its fluid taken by a bucket, asked for one, broken, removed.
            for (BlockState s : some(b)) {
                p("game block there " + s, () -> {
                    level.setBlock(AT, air, 2);
                    StringBuilder t = new StringBuilder().append(level.setBlock(AT, s, 2)).append(' ').append(level.getBlockState(AT) == s).append(' ').append(level.getBlockState(AT)).append(' ')
                            .append(level.setBlock(AT, s, 2)).append(' ').append(level.getFluidState(AT) == s.getFluidState()).append(' ').append(level.isEmptyBlock(AT));
                    if (b instanceof LiquidBlockContainer c) {
                        t.append(" takes ").append(c.canPlaceLiquid(null, level, AT, s, Fluids.WATER)).append(c.canPlaceLiquid(null, level, AT, s, Fluids.LAVA));
                        if (!s.getFluidState().isEmpty()) t.append(c.placeLiquid(level, AT, s, Fluids.WATER.getSource(false)));
                        t.append(c.placeLiquid(level, AT, s, Fluids.LAVA.getSource(false))).append(' ').append(level.getBlockState(AT));
                    }
                    if (b instanceof BucketPickup k && !id.equals("minecraft:powder_snow")) {
                        t.append(" gives ").append(k.pickupBlock(null, level, AT, s)).append(' ').append(level.getBlockState(AT)).append(' ')
                                .append(k.getPickupSound().map(x -> x.getLocation().toString()).orElse("none")).append(' ').append(k.getPickupSound(s).map(x -> x.getLocation().toString()).orElse("none"));
                    }
                    return t;
                });
                p("game block gone " + s, () -> {
                    level.setBlock(AT, air, 2);
                    level.setBlock(AT, s, 2);
                    String broken = level.destroyBlock(AT, false) + " " + level.getBlockState(AT);
                    level.setBlock(AT, air, 2);
                    level.setBlock(AT, s, 2);
                    return broken + " " + level.removeBlock(AT, false) + " " + level.getBlockState(AT) + " " + level.removeBlock(AT, true);
                });
            }
        }
        level.setBlock(AT, air, 2);
        for (FlowingFluid f : List.of(Fluids.WATER, Fluids.FLOWING_WATER, Fluids.LAVA, Fluids.FLOWING_LAVA)) {
            p("flowing states of " + BuiltInRegistries.FLUID.getKey(f), () -> {
                StringBuilder t = new StringBuilder(fluid(f.defaultFluidState())).append("; ").append(fluid(f.getSource(true))).append("; ").append(fluid(f.getSource(false)));
                for (int n = 1; n <= 8; n++) t.append("; ").append(fluid(f.getFlowing(n, false))).append("; ").append(fluid(f.getFlowing(n, true)));
                return t;
            });
            p("flowing past its levels " + BuiltInRegistries.FLUID.getKey(f), () -> f.getFlowing(9, false));
        }
        p("empty fluid's block", () -> Fluids.EMPTY.defaultFluidState().createLegacyBlock());
        List<GameRules.Key<GameRules.BooleanValue>> rules = List.of(GameRules.RULE_BLOCK_EXPLOSION_DROP_DECAY, GameRules.RULE_DAYLIGHT, GameRules.RULE_DOMOBSPAWNING, GameRules.RULE_KEEPINVENTORY, GameRules.RULE_LAVA_SOURCE_CONVERSION,
                GameRules.RULE_LIMITED_CRAFTING, GameRules.RULE_MOBGRIEFING, GameRules.RULE_WATER_SOURCE_CONVERSION, GameRules.RULE_WEATHER_CYCLE);
        for (GameRules.Key<GameRules.BooleanValue> k : rules) {
            p("game rule " + k, () -> k.getId() + " " + k.getDescriptionId() + " " + k.getCategory() + " " + k.getCategory().getDescriptionId() + " " + k.hashCode() + " " + k.equals(new GameRules.Key<GameRules.BooleanValue>(k.getId(), GameRules.Category.MISC))
                    + k.equals(rules.get(0)) + k.equals(null) + " " + level.getGameRules().getBoolean(k) + " " + (level.getGameRules() == level.getServer().getGameRules()));
        }
        List<net.minecraft.core.Holder.Reference<GameEvent>> events = List.of(GameEvent.BLOCK_CHANGE, GameEvent.BLOCK_DESTROY, GameEvent.BLOCK_PLACE, GameEvent.DRINK, GameEvent.ELYTRA_GLIDE, GameEvent.ENTITY_INTERACT, GameEvent.ENTITY_PLACE,
                GameEvent.FLUID_PICKUP, GameEvent.FLUID_PLACE, GameEvent.SHEAR);
        for (net.minecraft.core.Holder.Reference<GameEvent> e : events) {
            p("game event " + e.key().location(), () -> e + " " + e.value().notificationRadius() + " " + e.value().equals(new GameEvent(16)) + e.value().equals(new GameEvent(15)));
        }
        p("game event context", () -> {
            BlockState stone = block("minecraft:stone").defaultBlockState();
            GameEvent.Context c = GameEvent.Context.of(null, stone);
            return c + " " + c.equals(GameEvent.Context.of(stone)) + c.equals(new GameEvent.Context(null, null)) + " " + GameEvent.Context.of((net.minecraft.world.entity.Entity) null) + " " + (c.affectedState() == stone)
                    + " " + c.sourceEntity();
        });
        (GameProbe.LEVEL == null ? new StringBuilder() : HEARD).setLength(0);
        level.gameEvent(null, GameEvent.FLUID_PICKUP, AT);
        level.gameEvent(null, GameEvent.FLUID_PLACE, new net.minecraft.world.phys.Vec3(1.25, 100, -3));
        level.gameEvent(GameEvent.BLOCK_DESTROY, AT, GameEvent.Context.of(block("minecraft:oak_stairs").defaultBlockState()));
        level.gameEvent(GameEvent.SHEAR, new net.minecraft.world.phys.Vec3(1.5, 101, 7), GameEvent.Context.of((net.minecraft.world.entity.Entity) null));
    }

    /** What items are as food, as Mekanism's nutritional liquifier asks. */
    private static void foods() {
        for (String id : List.of("apple", "mushroom_stew", "golden_apple", "dried_kelp", "rotten_flesh", "bowl", "diamond", "stone", "air")) {
            net.minecraft.world.item.Item item = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(id));
            p("food " + id, () -> {
                net.minecraft.world.food.FoodProperties f = new net.minecraft.world.item.ItemStack(item, 3).getFoodProperties(null);
                if (f == null) return "none " + (item.getFoodProperties(new net.minecraft.world.item.ItemStack(item), null) == null);
                return f.nutrition() + " " + f.saturation() + " " + f.canAlwaysEat() + " " + f.eatSeconds() + " " + f.eatDurationTicks() + " " + f.usingConvertsTo() + " " + f.effects().size() + " "
                        + (f == new net.minecraft.world.item.ItemStack(item).getFoodProperties(null)) + (f == item.getFoodProperties(new net.minecraft.world.item.ItemStack(item), null)) + " " + (f.effects().isEmpty() ? f : "with effects");
            });
        }
        p("food made", () -> {
            net.minecraft.world.food.FoodProperties a = new net.minecraft.world.food.FoodProperties(1, 2.5F, true, 0.33F, java.util.Optional.empty(), List.of()), b = new net.minecraft.world.food.FoodProperties(1, 2.5F, true, 0.33F, java.util.Optional.empty(), List.of());
            return a + " " + a.equals(b) + (a.hashCode() == b.hashCode()) + a.equals(new net.minecraft.world.food.FoodProperties(1, 2.5F, true, 0.34F, java.util.Optional.empty(), List.of())) + " " + a.eatDurationTicks() + " " + a.hashCode();
        });
    }

    /** Every state, through its properties' values. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static List<BlockState> states(Block b) {
        List<BlockState> all = new ArrayList<>(List.of(b.defaultBlockState()));
        for (Property p : b.getStateDefinition().getProperties()) {
            List<BlockState> next = new ArrayList<>();
            for (BlockState s : all) for (Object v : p.getPossibleValues()) next.add((BlockState) s.setValue(p, (Comparable) v));
            all = next;
        }
        return all;
    }

    /** Those set in the world: the states of a block of a few, the first and the last ones of another. */
    private static List<BlockState> some(Block b) {
        List<BlockState> all = states(b);
        // What the world itself decides isn't asked: air of another kind isn't set where all is air, a fire goes out on nothing.
        if (b.defaultBlockState().isAir() && b != block("minecraft:air") || b == block("minecraft:fire")) return List.of();
        return all.size() <= 16 ? all : List.of(b.defaultBlockState(), all.get(0), all.get(all.size() - 1));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String properties(Block b) {
        StringBuilder t = new StringBuilder();
        for (Property p : b.getStateDefinition().getProperties()) {
            t.append(p.getName()).append('=');
            for (Object v : p.getPossibleValues()) t.append(p.getName((Comparable) v)).append('|');
            t.append(p == b.getStateDefinition().getProperty(p.getName())).append(' ');
        }
        return t.toString();
    }

    private static String fluid(FluidState f) {
        return BuiltInRegistries.FLUID.getKey(f.getType()) + " " + f.getAmount() + " " + f.isSource() + " " + f.isEmpty() + " " + List.copyOf(f.getValues().values()) + " " + f.createLegacyBlock();
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
