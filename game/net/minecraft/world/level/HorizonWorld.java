package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * Not the game's: a level's questions to Horizon's world (horizon-port-neoforge's bridge). HorizonAsk.ask is native: the
 * translation sends the question to the thread that holds Horizon's world (bridge.rs) and waits for the answer.
 * Its questions: the block at a position, by its state; setting it, a property of it, or breaking it; the states of a
 * block of the game's and what one is; telling its neighbours, a game event; a game rule; whether a chunk or a block is loaded;
 * whether a block is in the world's bounds; the level's key, heights and game time; telling the comparators beside a
 * block that its output changed; whether a block of the game's has a block entity; a translation key's text; the
 * server's view distance and whether its tick still has time; the biome at a position and a biome's climate; the
 * level's dimension type, day time, weather and sky; what a tag holds and whether a registry holds an id; a type's
 * recipes; the items of the game, and one's block, burn time and components.
 */
public final class HorizonWorld {
    private HorizonWorld() {}

    private static String ask(String question) {
        return HorizonAsk.ask(question);
    }

    /** The ids a tag of a registry ("item", "block", "fluid") holds in Horizon's data, in its order, commas between; null when no world answers. */
    public static String tag(String registry, String id) {
        return ask("tag " + registry + " " + id);
    }

    /** Whether a registry of Horizon's game ("item", "block", "fluid") holds an id: "true" or "false"; null when no world answers. */
    public static String registered(String registry, String id) {
        return ask("registered " + registry + " " + id);
    }

    /** The recipes in force of a type, their files as Horizon's data has them (an id, then its JSON, a line each); null when no world answers. */
    public static String recipes(String type) {
        return ask("recipes " + type);
    }

    /** The ids of every item of Horizon's game, commas between; null when no world answers. */
    public static String items() {
        return ask("items");
    }

    /**
     * An item of Horizon's game: the id of the block it places ("-" for none), how many ticks it burns in a furnace (0
     * for no fuel), what it leaves in a crafting grid ("-" for nothing), then its components as `dump` gives the game's (HorizonRegistries.given), "other" when it has one of
     * `types` (component types' ids, commas between) that isn't among those, spaces between; null when no world answers.
     */
    public static String item(String id, String types) {
        return ask("item " + id + " " + types);
    }

    /**
     * The block light at a position checked again at the level's next light update (Horizon's LevelRef::check_light,
     * LevelLightEngine.checkBlock's): whether it was queued (not off the level being ticked, nor where it isn't loaded).
     */
    public static boolean checkLight(net.minecraft.core.BlockPos pos) {
        String answer = ask("checklight " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the light at " + pos);
        return answer.equals("true");
    }

    /**
     * The state at a position: its block (the mod's own, or one made for a block the mod didn't register, with its id),
     * in the state of the properties Horizon gives ("id[key=value,...]"), its default state when they don't match. Above
     * and below the world, where Horizon has none, void air, as the game gives (observed in a server, 2026-12-22).
     */
    public static BlockState blockState(BlockPos pos) {
        String answer = ask("block " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) {
            String heights = ask("height");
            if (heights != null && (pos.getY() < heights()[0] || pos.getY() >= heights()[0] + heights()[1])) return HorizonRegistries.block("minecraft:void_air").defaultBlockState();
            throw new IllegalStateException("no world answers for " + pos);
        }
        return net.minecraft.world.level.block.HorizonGameBlocks.state(answer);
    }

    /** The states of a block of the game's ("states id": its properties and their values, then its default state); null when no world answers or it isn't one. */
    public static String states(String id) {
        return ask("states " + id);
    }

    /** What Horizon says of a state: whether it can be replaced, how hard it is (a float's bits), the light it gives; null when no world answers. */
    public static String stateInfo(String state) {
        return ask("stateinfo " + state);
    }

    private static String at(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    private static boolean did(String question) {
        String answer = ask(question);
        if (answer == null) throw new IllegalStateException("no world answers: " + question);
        return answer.equals("true");
    }

    /** Level.removeBlock, Horizon's own: the block gone, its fluid left; false where nothing changed. */
    public static boolean removeBlock(BlockPos pos, boolean moving) {
        return gone(pos, did("removeblock " + at(pos) + " " + moving), moving);
    }

    /**
     * Level.destroyBlock, Horizon's own: the block broken, with its drops (`drop`) or without; false where nothing broke. One of
     * the mod's with a block entity isn't broken with its drops: what its drop holds is asked of the mod's Java, which waits.
     */
    public static boolean destroyBlock(BlockPos pos, boolean drop) {
        if (drop) {
            BlockState state = blockState(pos);
            if (!state.getBlock().horizonOther() && state.hasBlockEntity()) throw new UnsupportedOperationException(state + " broken by the mod itself, with its drops, isn't modelled (horizon-port-neoforge)");
        }
        return gone(pos, did("destroyblock " + at(pos) + " " + drop), false);
    }

    /** The blocks around a position told that `block` changed there, but for the one beside a face (`except`, null for none): Horizon's own. */
    public static void neighbours(BlockPos pos, Block block, net.minecraft.core.Direction except) {
        did("neighbours " + at(pos) + " " + block.horizonId() + (except == null ? "" : " " + except.getSerializedName()));
    }

    /** The game's block at a position told that `block` beside it changed ("neighbour x y z block": Horizon's own, Level.neighborChanged's). */
    public static void neighbour(BlockPos pos, Block block) {
        did("neighbour " + at(pos) + " " + block.horizonId());
    }

    /** Whether any of the blocks around powers the one there (SignalGetter.hasNeighborSignal, Horizon's own). */
    public static boolean powered(BlockPos pos) {
        return did("powered " + at(pos));
    }

    /** The strongest power that reaches the block there from those around (SignalGetter.getBestNeighborSignal, Horizon's own). */
    public static int signal(BlockPos pos) {
        String answer = ask("signal " + at(pos));
        if (answer == null) throw new IllegalStateException("no world answers for the redstone at " + pos);
        return Integer.parseInt(answer);
    }

    /** The power the block there gives that way ("signalto", "directsignal": Horizon's own). */
    static int signal(String kind, BlockPos pos, net.minecraft.core.Direction direction) {
        String answer = ask(kind + " " + at(pos) + " " + direction.getSerializedName());
        if (answer == null) throw new IllegalStateException("no world answers for the redstone at " + pos);
        return Integer.parseInt(answer);
    }

    /**
     * A game event at a position's middle, of no entity's or a player's (null for none), with the state it is about (null for
     * none): Horizon's own, which sculk sensors and the like hear. One its game hasn't (a mod's) isn't heard.
     */
    public static void gameEvent(String id, net.minecraft.world.phys.Vec3 at, BlockState about, net.minecraft.world.entity.player.Player by) {
        did("gameevent " + id + " " + at.x + " " + at.y + " " + at.z + (about == null ? "" : " " + net.minecraft.world.level.block.HorizonGameBlocks.text(about)) + (by == null ? "" : " by " + by.getUUID()));
    }

    /**
     * A sound at a point, heard by the players near (Horizon's own): by all of them, where the game leaves out the one it is told of,
     * whose client plays it itself, running the mod's code there too: here it doesn't.
     */
    public static void sound(net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source, double x, double y, double z, float volume, float pitch) {
        did("sound " + sound.getLocation() + " " + source.getName() + " " + x + " " + y + " " + z + " " + volume + " " + pitch);
    }

    /** Whether the block at a position conducts redstone (BlockState.isRedstoneConductor): Horizon's own answer. */
    public static boolean conducts(net.minecraft.core.BlockPos pos) {
        String answer = HorizonAsk.ask("conductor " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers whether the block at " + pos + " conducts redstone");
        return answer.equals("true");
    }

    /** A game rule's value by its name in Horizon's game: "true", "false" or a number; null when no world answers or it isn't one. */
    public static String gameRule(String name) {
        return ask("gamerule " + name);
    }

    /**
     * What an item of the game's is as food ("food id": its nutrition, saturation, whether it can always be eaten, how long
     * it takes, what is left of it and how many effects it has), "-" when it isn't; null when no world answers.
     */
    public static String food(String id) {
        return ask("food " + id);
    }

    /**
     * The key of the level Horizon runs the block entity in ("dimension": its id, as Horizon's level keys write it),
     * one object for each id, as the game's are.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static net.minecraft.resources.ResourceKey<Level> dimension() {
        String answer = ask("dimension");
        if (answer == null) throw new IllegalStateException("no world answers for its dimension");
        return (net.minecraft.resources.ResourceKey) net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.DIMENSION,
                net.minecraft.resources.ResourceLocation.parse(answer));
    }

    /**
     * Tells the comparators beside a position that its output changed ("outputsignal x y z": Horizon's own
     * update_neighbors with OutputSignal, which it does for vanilla's Level.updateNeighbourForOutputSignal; "false"
     * where the position isn't loaded, which does nothing, as in the game).
     */
    public static void outputSignal(BlockPos pos) {
        String answer = ask("outputsignal " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the output signal at " + pos);
    }

    /**
     * Whether a block has a block entity ("blockentity id": Horizon's BlockStates::has_block_entity for the block's first
     * state, "true" or "false"), for a block of the game's or of another mod's, whose properties the stand-ins don't know.
     */
    public static boolean hasBlockEntity(net.minecraft.resources.ResourceLocation id) {
        String answer = ask("blockentity " + id);
        if (answer == null) throw new IllegalStateException("no world answers whether " + id + " has a block entity");
        return answer.equals("true");
    }

    /**
     * The text of a translation key in the language of whoever asks ("text key": "=" then the text, "-" when that
     * language has none), as Horizon's client gives it for a screen's tooltip (ClientHost::translate, the player's
     * language); null where no one answers (a server's tick: Horizon gives it no language).
     */
    public static String text(String key) {
        return ask("text " + key);
    }

    /**
     * The server's view distance in chunks ("viewdistance": Horizon's ConfigServerHost::server_view_distance, which its API
     * gives as PlayerList.getViewDistance's, the `view-distance` property).
     */
    public static int viewDistance() {
        String answer = ask("viewdistance");
        if (answer == null) throw new IllegalStateException("no world answers for the view distance");
        return Integer.parseInt(answer);
    }

    /**
     * Whether the server's current tick still has time before the next is due ("hastime": Horizon's
     * ConfigHost::server_has_time, which its API gives as MinecraftServer.haveTime, ServerTickEvent.hasTime's).
     */
    public static boolean hasTime() {
        String answer = ask("hastime");
        if (answer == null) throw new IllegalStateException("no world answers whether the tick has time");
        return answer.equals("true");
    }

    /**
     * The biome at a position ("biome x y z": Horizon's LevelRef::biome_at, the id LevelReader.getBiome selects with the
     * level's biome zoom), null where Horizon's world has none ("-": a column not loaded).
     */
    public static String biome(BlockPos pos) {
        String answer = ask("biome " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the biome at " + pos);
        return answer.equals("-") ? null : answer;
    }

    /**
     * A biome's climate ("climate id": Horizon's LevelRef::biome_properties, from the level's biome table, data packs
     * included): its base temperature's and its downfall's float bits, whether it has precipitation, whether its
     * temperature modifier is frozen, as "bits bits true false"; null for a biome Horizon doesn't know ("-").
     */
    public static String climate(String id) {
        String answer = ask("climate " + id);
        if (answer == null) throw new IllegalStateException("no world answers for the climate of " + id);
        return answer.equals("-") ? null : answer;
    }

    /**
     * The level's dimension type ("dimensiontype": Horizon's LevelRef::dimension_type, HorizonDimensions.of's text), the
     * same object for the same answer.
     */
    public static net.minecraft.world.level.dimension.DimensionType dimensionType() {
        String answer = ask("dimensiontype");
        if (answer == null) throw new IllegalStateException("no world answers for its dimension type");
        return net.minecraft.world.level.dimension.HorizonDimensions.of(answer);
    }

    /** How much the level's sky light is lowered ("skydarken": Horizon's LevelRef::get_sky_darken, Level.getSkyDarken's). */
    public static int skyDarken() {
        String answer = ask("skydarken");
        if (answer == null) throw new IllegalStateException("no world answers for the sky's darkening");
        return Integer.parseInt(answer);
    }

    /** The day time ("daytime": Horizon's LevelRef::day_time, the ticks /time counts, past 24000). */
    public static long dayTime() {
        String answer = ask("daytime");
        if (answer == null) throw new IllegalStateException("no world answers for the day time");
        return Long.parseLong(answer);
    }

    /**
     * The level's rain and thunder ("weather": Horizon's LevelRef::weather, Level.getRainLevel's and getThunderLevel's at
     * the tick's end, two floats' bits), then whether it rains and thunders (is_raining, is_thundering), as a text's four words.
     */
    private static String[] weather() {
        String answer = ask("weather");
        if (answer == null) throw new IllegalStateException("no world answers for the weather");
        return answer.split(" ");
    }

    /** The rain's level at the tick's end (weather). */
    public static float rainLevel() {
        return Float.intBitsToFloat(Integer.parseInt(weather()[0]));
    }

    /** The thunder's level at the tick's end, the rain's counted in it (weather). */
    public static float thunderLevel() {
        return Float.intBitsToFloat(Integer.parseInt(weather()[1]));
    }

    public static boolean isRaining() {
        return weather()[2].equals("true");
    }

    public static boolean isThundering() {
        return weather()[3].equals("true");
    }

    /**
     * Whether the sky light at a position is full ("cansee x y z": Horizon's LevelRef::can_see_sky), or, where Horizon has
     * none to read, what the game gives (observed in a server of 1.21.1, 2026-12-22): never in a dimension without sky
     * light; in one with it, yes in a chunk that isn't loaded, and above the world. Below the world refuses.
     */
    public static boolean canSeeSky(BlockPos pos) {
        String answer = ask("cansee " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the sky above " + pos);
        if (!answer.equals("-")) return answer.equals("true");
        if (!dimensionType().hasSkyLight()) return false;
        if (!hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return true;
        int[] heights = heights();
        if (pos.getY() >= heights[0] + heights[1]) return true;
        throw new UnsupportedOperationException("the sky light below the world isn't known (horizon-port-neoforge): at " + pos);
    }

    /** The game time of Horizon's world ("time": its ticks, as Horizon counts the game's). */
    public static long gameTime() {
        String answer = ask("time");
        if (answer == null) throw new IllegalStateException("no world answers for the time");
        return Long.parseLong(answer);
    }

    /** Whether the chunk at chunk coordinates is in Horizon's world ("loaded x z": "true" or "false"). */
    public static boolean hasChunk(int x, int z) {
        String answer = ask("loaded " + x + " " + z);
        if (answer == null) throw new IllegalStateException("no world answers for the chunk " + x + " " + z);
        return answer.equals("true");
    }

    /**
     * The lowest block of the level Horizon runs the block entity in ("height": its lowest y and its height, as
     * Horizon's LevelHeightAccessor.getMinY and getHeight give them).
     */
    public static int minBuildHeight() {
        return heights()[0];
    }

    /** The height of the level Horizon runs the block entity in ("height"). */
    public static int height() {
        return heights()[1];
    }

    private static int[] heights() {
        String answer = ask("height");
        if (answer == null) throw new IllegalStateException("no world answers for its height");
        int space = answer.indexOf(' ');
        return new int[] {Integer.parseInt(answer.substring(0, space)), Integer.parseInt(answer.substring(space + 1))};
    }

    /**
     * Level.isInWorldBounds, as Horizon's world answers it ("bounds x y z": within 30,000,000 blocks on x and z and
     * inside the level's build height).
     */
    public static boolean inWorldBounds(BlockPos pos) {
        String answer = ask("bounds " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the bounds at " + pos);
        return answer.equals("true");
    }

    /**
     * Level.isLoaded, as Horizon's world answers it ("isloaded x y z": inside the level's height, its chunk loaded).
     */
    public static boolean isLoaded(BlockPos pos) {
        String answer = ask("isloaded " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers whether " + pos + " is loaded");
        return answer.equals("true");
    }

    /**
     * Level.setBlock: when the block there is the state's, each of the state's properties set in Horizon's world
     * ("set x y z key value flags"); true when one changed. Another block is set whole ("setblock x y z state flags":
     * Horizon's own Level.setBlock), and so is any where a property alone isn't set (off a block entity's own tick);
     * false where Horizon sets none (the same state, a chunk that isn't loaded).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    /** What was just done took a block of the mod's from there ("gone"): it and its block entity are told at once, as a level tells them. */
    private static boolean gone(BlockPos pos, boolean done, boolean moved) {
        if (done && "true".equals(ask("gone " + at(pos)))) net.minecraft.world.level.block.entity.HorizonBridge.removed(pos.getX(), pos.getY(), pos.getZ(), moved);
        return done;
    }

    public static boolean setBlock(BlockPos pos, BlockState state, int flags) {
        String answer = ask("block " + at(pos));
        if (answer == null) return false;
        int bracket = answer.indexOf('[');
        String id = bracket < 0 ? answer : answer.substring(0, bracket);
        Block block = state.getBlock();
        if (block.horizonId() == null) return false;
        String whole = "setblock " + at(pos) + " " + net.minecraft.world.level.block.HorizonGameBlocks.text(state) + " " + flags;
        if (!block.horizonId().toString().equals(id)) return gone(pos, did(whole), false);
        boolean changed = false;
        for (java.util.Map.Entry<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> e : state.getValues().entrySet()) {
            net.minecraft.world.level.block.state.properties.Property p = e.getKey();
            String said = ask("set " + at(pos) + " " + p.getName() + " " + p.getName((Comparable) e.getValue()) + " " + flags);
            if (said == null) return did(whole);
            if (said.equals("true")) changed = true;
        }
        return changed;
    }
}
