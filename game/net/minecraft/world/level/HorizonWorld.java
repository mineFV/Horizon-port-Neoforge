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

    /** The level this turn's world answers of; null before any said which. */
    private static net.minecraft.server.level.ServerLevel answers;

    /** HorizonBridge's: that one, from now on. */
    public static void answers(net.minecraft.server.level.ServerLevel level) {
        answers = level;
    }

    /**
     * What a question about a level begins with when it isn't the one this turn's world answers of ("in id "): nothing for that one, nor for a client's. Another of the mod's threads, which is answered
     * as the server ticks, always says which.
     */
    public static String in(BlockGetter level) {
        return level instanceof net.minecraft.server.level.ServerLevel server && answers != null && (server != answers || aside()) ? "in " + server.horizonName() + " " : "";
    }

    /** A question about a level. */
    public static String ask(BlockGetter level, String question) {
        String in = in(level);
        return HorizonAsk.ask(in.isEmpty() ? question : in + question);
    }

    /** One answered with a compound. */
    public static net.minecraft.nbt.Tag asked(BlockGetter level, String question) {
        return HorizonAsk.tag(in(level) + question);
    }

    /** The ids a tag of a registry ("item", "block", "fluid") holds in Horizon's data, in its order, commas between; null when no world answers. */
    public static String tag(String registry, String id) {
        return ask("tag " + registry + " " + id);
    }

    /** The ids of all the tags of a registry ("item", "block", "fluid") Horizon's data has files for, commas between; null when no world answers. */
    public static String tagNames(String registry) {
        return ask("tagnames " + registry);
    }

    /** Whether a registry of Horizon's game ("item", "block", "fluid") holds an id: "true" or "false"; null when no world answers. */
    public static String registered(String registry, String id) {
        return ask("registered " + registry + " " + id);
    }

    /** Where an item of the game's is worn ("worn id": its equippable component's slot, by its name); null for one that isn't, and when no world answers. */
    public static net.minecraft.world.entity.EquipmentSlot worn(String id) {
        String answer = ask("worn " + id);
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) if (slot.getName().equals(answer)) return slot;
        return null;
    }

    /** The text of a data file as the world's data has it ("resource id": its winning file, "=" before it, "-" for none); null for none, and when no world answers. */
    public static String file(String id) {
        String answer = ask("resource " + id);
        return answer == null || !answer.startsWith("=") ? null : answer.substring(1);
    }

    /** The files of the world's data in a folder of any namespace that end so, by their names, commas between ("datafiles"); null where no world answers. */
    public static String files(String folder, String suffix) {
        return ask("datafiles " + folder + " " + suffix);
    }

    /** Whether an entry of a registry of the game's is in a tag of it ("intag registry id tag"); null when no world answers or it isn't an entry. */
    public static String inTag(String registry, String id, String tag) {
        return ask("intag " + registry + " " + id + " " + tag);
    }

    /** The recipes in force of a type, their files as Horizon's data has them (an id, then its JSON, a line each); null when no world answers. */
    public static String recipes(String type) {
        return ask("recipes " + type);
    }

    /** The ids of every item of Horizon's game, commas between; null when no world answers. */
    public static String items() {
        return ask("items");
    }

    /** The ids of every block of Horizon's game, commas between; null when no world answers. */
    public static String blocks() {
        return ask("blocks");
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
    public static boolean checkLight(BlockGetter level, net.minecraft.core.BlockPos pos) {
        String answer = ask(level, "checklight " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the light at " + pos);
        return answer.equals("true");
    }

    /**
     * The state at a position: its block (the mod's own, or one made for a block the mod didn't register, with its id),
     * in the state of the properties Horizon gives ("id[key=value,...]"), its default state when they don't match. Above
     * and below the world, where Horizon has none, void air, as the game gives (observed in a server, 2026-12-22); and so in a client's level where no
     * chunk is there (its empty chunk's, observed 2026-12-24: essais' explore Empty).
     */
    public static BlockState blockState(BlockGetter level, BlockPos pos) {
        String answer = ask(level, "block " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) {
            String heights = ask(level, "height");
            if (heights != null && (level instanceof Level of && of.isClientSide || pos.getY() < heights(level)[0] || pos.getY() >= heights(level)[0] + heights(level)[1])) return HorizonRegistries.block("minecraft:void_air").defaultBlockState();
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

    /** The slots of Horizon's container there whose stacks are in the item its block drops: emptied, for it not to spill them. */
    public static void emptied(BlockGetter level, BlockPos pos, String slots) {
        did(level, "emptied " + at(pos) + " " + slots);
    }

    private static boolean did(BlockGetter level, String question) {
        String answer = ask(level, question);
        if (answer == null) throw new IllegalStateException("no world answers: " + question);
        return answer.equals("true");
    }

    /** Level.removeBlock, Horizon's own: the block gone, its fluid left; false where nothing changed. */
    public static boolean removeBlock(BlockGetter level, BlockPos pos, boolean moving) {
        net.minecraft.world.level.block.entity.HorizonBridge.taken(level, pos);
        return gone(level, pos, did(level, "removeblock " + at(pos) + " " + moving), moving);
    }

    /**
     * Level.destroyBlock, Horizon's own: the block broken, with its drops (`drop`) or without; false where nothing broke. What one of the mod's with a block entity drops is the mod's Java's to
     * say (Block.getDrops), before it goes.
     */
    public static boolean destroyBlock(BlockGetter level, BlockPos pos, boolean drop) {
        if (drop) {
            BlockState state = blockState(level, pos);
            if (!state.getBlock().horizonOther() && state.hasBlockEntity() && level instanceof net.minecraft.server.level.ServerLevel server) {
                for (net.minecraft.world.item.ItemStack fell : Block.getDrops(state, server, pos, server.getBlockEntity(pos), null, net.minecraft.world.item.ItemStack.EMPTY)) Block.popResource(server, pos, fell);
                drop = false;
            }
        }
        net.minecraft.world.level.block.entity.HorizonBridge.taken(level, pos);
        return gone(level, pos, did(level, "destroyblock " + at(pos) + " " + drop), false);
    }

    /** The blocks around a position told that `block` changed there, but for the one beside a face (`except`, null for none): Horizon's own. */
    public static void neighbours(BlockGetter level, BlockPos pos, Block block, net.minecraft.core.Direction except) {
        did(level, "neighbours " + at(pos) + " " + block.horizonId() + (except == null ? "" : " " + except.getSerializedName()));
    }

    /** The game's block at a position told that `block` beside it changed ("neighbour x y z block": Horizon's own, Level.neighborChanged's). */
    public static void neighbour(BlockGetter level, BlockPos pos, Block block) {
        did(level, "neighbour " + at(pos) + " " + block.horizonId());
    }

    /**
     * What a ray meets first (Level.clip): Horizon's own ("clip", from, to, which shapes, which fluids): its answer "-" when nothing, the
     * miss the game gives then (observed: where it ends, facing back); else the block, the face, where, whether from inside. The shapes are
     * those for no one: one that depends on who looks (what they hold) isn't told apart.
     */
    public static net.minecraft.world.phys.BlockHitResult clip(BlockGetter level, ClipContext ray) {
        net.minecraft.world.phys.Vec3 from = ray.getFrom(), to = ray.getTo();
        if (ray.horizonBlock() != ClipContext.Block.OUTLINE && ray.horizonBlock() != ClipContext.Block.COLLIDER) throw new UnsupportedOperationException("a ray stopped by " + ray.horizonBlock() + " shapes isn't modelled (horizon-port-neoforge)");
        String answer = ask(level, "clip " + from.x + " " + from.y + " " + from.z + " " + to.x + " " + to.y + " " + to.z + " " + ray.horizonBlock().name().toLowerCase(java.util.Locale.ROOT) + " "
                + ray.horizonFluid().name().toLowerCase(java.util.Locale.ROOT));
        if (answer == null) throw new IllegalStateException("no world answers for a ray from " + from + " to " + to);
        if (answer.equals("-")) {
            net.minecraft.world.phys.Vec3 back = from.subtract(to);
            return net.minecraft.world.phys.BlockHitResult.miss(to, net.minecraft.core.Direction.getNearest(back.x, back.y, back.z), BlockPos.containing(to));
        }
        String[] w = answer.split(" ");
        return new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(real(w[4]), real(w[5]), real(w[6])), net.minecraft.core.Direction.byName(w[3]),
                new BlockPos(Integer.parseInt(w[0]), Integer.parseInt(w[1]), Integer.parseInt(w[2])), w[7].equals("true"));
    }

    private static double real(String bits) {
        return Double.longBitsToDouble(Long.parseLong(bits));
    }

    /** A sound or particles the game has a number for ("levelevent"): the state it is about goes by its text, for those that are about one (Block.getId's number). */
    public static void levelEvent(BlockGetter level, int type, BlockPos pos, int data) {
        boolean ofState = type == 2001 || type == 2014 || type == 3008;
        did(level, "levelevent " + type + " " + at(pos) + " " + (ofState ? net.minecraft.world.level.block.HorizonGameBlocks.text(Block.stateById(data)) : Integer.toString(data)));
    }

    /**
     * What the block there drops, broken with that (an empty stack: a hand) by that entity (null: none), nothing broken ("drops":
     * Horizon's own roll of its loot table, LevelRef::block_drops).
     */
    public static java.util.List<net.minecraft.world.item.ItemStack> drops(BlockGetter level, BlockPos pos, net.minecraft.world.item.ItemStack tool, net.minecraft.world.entity.Entity breaker) {
        String saved = tool.isEmpty() ? "-" : tool.save(net.minecraft.core.HorizonAccess.INSTANCE).toString();
        net.minecraft.nbt.Tag answer = HorizonAsk.tag(in(level) + "drops " + at(pos) + " " + (breaker == null || !breaker.horizonThere() ? "-" : breaker.horizonKey()) + " " + saved);
        if (!(answer instanceof net.minecraft.nbt.ListTag all)) throw new IllegalStateException("no world answers for the drops at " + pos);
        java.util.List<net.minecraft.world.item.ItemStack> out = new java.util.ArrayList<>();
        for (int i = 0; i < all.size(); i++) out.add(net.minecraft.world.item.ItemStack.parseOptional(net.minecraft.core.HorizonAccess.INSTANCE, all.getCompound(i)));
        return out;
    }

    /** The thread Horizon calls the mod's Java on. */
    private static Thread called;

    /** HorizonBridge's: this is the thread Horizon calls. */
    public static void here() {
        called = Thread.currentThread();
    }

    /** Whether this is another of the mod's threads, one it started: what it asks waits for a server's tick. */
    public static boolean aside() {
        return called != null && Thread.currentThread() != called;
    }

    /** A section of a chunk whole ("section": HorizonSections). */
    public static String section(BlockGetter level, int x, int y, int z) {
        return ask(level, "section " + (x << 4) + " " + (y << 4) + " " + (z << 4));
    }

    /** Eight blocks each way, one after the other along x, then z, then y ("cube": as a section's); none, where no world answers so. */
    static BlockState[] cube(BlockGetter level, int x, int y, int z) {
        String said = ask(level, "cube " + (x << 3) + " " + (y << 3) + " " + (z << 3));
        if (said == null) return new BlockState[0];
        BlockState[] all = new BlockState[512];
        if (said.equals("-")) {
            java.util.Arrays.fill(all, net.minecraft.world.level.block.Blocks.VOID_AIR.defaultBlockState());
            return all;
        }
        int bar = said.indexOf('|'), at = 0;
        String[] names = said.substring(0, bar).split(";");
        BlockState[] states = new BlockState[names.length];
        for (int i = 0; i < names.length; i++) states[i] = net.minecraft.world.level.block.HorizonGameBlocks.state(names[i]);
        for (String row : said.substring(bar + 1).split(",")) {
            int colon = row.indexOf(':'), many = Integer.parseInt(row.substring(0, colon));
            BlockState state = states[Integer.parseInt(row.substring(colon + 1))];
            for (int i = 0; i < many; i++) all[at++] = state;
        }
        return all;
    }

    private static String box(net.minecraft.world.phys.AABB box) {
        return box.minX + " " + box.minY + " " + box.minZ + " " + box.maxX + " " + box.maxY + " " + box.maxZ;
    }

    /** How high each fluid stands in a box, from its bottom ("fluidsin": its name and how high, by ";"); null where no world says. */
    public static String fluidsIn(BlockGetter level, net.minecraft.world.phys.AABB box) {
        return ask(level, "fluidsin " + box(box));
    }

    /** Whether a block stops what would be there ("collides"); null where no world says. */
    static Boolean collides(BlockGetter level, net.minecraft.world.phys.AABB box) {
        String said = ask(level, "collides " + box(box));
        return said == null ? null : said.equals("true");
    }

    /** What of the blocks stops what would be there, a box each ("boxes", then "|" and where there is powder snow, which stops some alone); null where no world says. */
    public static java.util.List<net.minecraft.world.phys.shapes.VoxelShape> boxes(BlockGetter level, net.minecraft.world.phys.AABB box, net.minecraft.world.entity.Entity who) {
        String said = ask(level, "boxes " + box(box));
        if (said == null) return null;
        java.util.List<net.minecraft.world.phys.shapes.VoxelShape> all = new java.util.ArrayList<>();
        int snow = said.indexOf('|');
        if (snow >= 0) {
            String[] at = said.substring(snow + 1).split(" ");
            net.minecraft.world.phys.shapes.CollisionContext context = who == null ? net.minecraft.world.phys.shapes.CollisionContext.empty() : net.minecraft.world.phys.shapes.CollisionContext.of(who);
            for (int i = 0; i + 2 < at.length; i += 3) {
                BlockPos pos = new BlockPos(Integer.parseInt(at[i]), Integer.parseInt(at[i + 1]), Integer.parseInt(at[i + 2]));
                net.minecraft.world.phys.shapes.VoxelShape shape = net.minecraft.world.level.block.Blocks.POWDER_SNOW.defaultBlockState().getCollisionShape(level, pos, context);
                if (!shape.isEmpty() && shape.bounds().move(pos).intersects(box)) all.add(shape.move(pos.getX(), pos.getY(), pos.getZ()));
            }
            said = said.substring(0, snow);
        }
        if (said.isEmpty()) return all;
        String[] w = said.split(" ");
        for (int i = 0; i + 5 < w.length; i += 6) {
            all.add(net.minecraft.world.phys.shapes.Shapes.create(new net.minecraft.world.phys.AABB(Double.parseDouble(w[i]), Double.parseDouble(w[i + 1]), Double.parseDouble(w[i + 2]), Double.parseDouble(w[i + 3]),
                    Double.parseDouble(w[i + 4]), Double.parseDouble(w[i + 5]))));
        }
        return all;
    }

    public static boolean sectionEmpty(BlockGetter level, int x, int y, int z) {
        return did(level, "sectionempty " + (x << 4) + " " + (y << 4) + " " + (z << 4));
    }

    /** What a state of the game's looks like there, or is met as ("shape": its boxes, a block's own measures); null when Horizon can't tell. */
    public static net.minecraft.world.phys.shapes.VoxelShape shape(BlockGetter level, BlockState state, BlockPos pos, String which) {
        String said = ask(level, "shape " + at(pos) + " " + which + " " + net.minecraft.world.level.block.HorizonGameBlocks.text(state));
        if (said == null) return null;
        net.minecraft.world.phys.shapes.VoxelShape all = net.minecraft.world.phys.shapes.Shapes.empty();
        for (String box : said.split(";")) {
            if (box.isEmpty()) continue;
            String[] w = box.split(" ");
            all = net.minecraft.world.phys.shapes.Shapes.or(all, net.minecraft.world.phys.shapes.Shapes.box(Double.parseDouble(w[0]), Double.parseDouble(w[1]), Double.parseDouble(w[2]), Double.parseDouble(w[3]),
                    Double.parseDouble(w[4]), Double.parseDouble(w[5])));
        }
        return all;
    }

    /** Where the block entities of a chunk are ("blockentities": three numbers each); none while it isn't loaded. */
    public static java.util.List<BlockPos> blockEntities(BlockGetter level, int x, int z) {
        String said = ask(level, "blockentities " + x + " " + z);
        java.util.List<BlockPos> all = new java.util.ArrayList<>();
        if (said == null) throw new UnsupportedOperationException("no world says what block entities a chunk has (horizon-port-neoforge)");
        for (String one : said.split(";")) {
            if (one.isEmpty()) continue;
            String[] w = one.split(" ");
            all.add(new BlockPos(Integer.parseInt(w[0]), Integer.parseInt(w[1]), Integer.parseInt(w[2])));
        }
        return all;
    }

    /** The colour Horizon's client gives the faces of that index of a state, were it there ("blocktint"): -1, none. */
    public static int tint(BlockGetter level, BlockPos pos, String state, int index) {
        String said = ask(level, "blocktint " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + index + " " + state);
        if (said == null) throw new UnsupportedOperationException("a biome's colours are the client's to say (horizon-port-neoforge)");
        return Integer.parseInt(said);
    }

    /** Whether the block there holds what is put on that face of it ("sturdy"). */
    public static boolean sturdy(BlockGetter level, BlockPos pos, net.minecraft.core.Direction face) {
        return did(level, "sturdy " + at(pos) + " " + face.getSerializedName());
    }

    /** A player breaks the block there, as they do with what they hold ("playerbreaks"): whether it broke. A fake one, whom Horizon doesn't have: it is broken by no one. */
    public static boolean playerBreaks(BlockGetter level, BlockPos pos, net.minecraft.world.entity.player.Player player, boolean drops) {
        if (!player.horizonThere()) return destroyBlock(level, pos, drops);
        return gone(level, pos, net.minecraft.world.entity.HorizonEntities.did(in(level) + "playerbreaks " + player.horizonKey() + " " + at(pos) + " " + drops), false);
    }

    /** What comes out of a block of the game's once the mod broke it, besides its drops: a silverfish of an infested one, which isn't modelled. */
    public static void afterBreak(BlockState state, BlockPos pos, net.minecraft.world.item.ItemStack tool) {
        if (state.getBlock().horizonId().getPath().startsWith("infested_")) throw new UnsupportedOperationException("what " + state + " lets out isn't modelled (horizon-port-neoforge)");
    }

    /** TNT lit where its block is ("tnt": Horizon's own, primed there), by an entity of its world or none. */
    public static void lightTnt(BlockGetter level, BlockPos pos, net.minecraft.world.entity.Entity by) {
        did(level, "tnt " + at(pos) + " " + new java.util.Random().nextDouble() * Math.PI * 2);
    }

    /** An explosion of the mod's, set off ("explode"). */
    public static void explode(BlockGetter level, Explosion explosion) {
        did(level, "explode " + explosion.horizonSaid());
    }

    /** A block an explosion of the mod's hit, which breaks and drops as Horizon's would ("explodeblock"). */
    public static void explodeBlock(BlockGetter level, BlockPos pos, Explosion explosion) {
        did(level, "explodeblock " + at(pos) + " " + explosion.horizonSaid());
    }

    /** Whether a place is within the world's border ("inborder"). */
    public static boolean inBorder(double x, double z) {
        return did(null, "inborder " + x + " " + z);
    }

    /** Whether any of the blocks around powers the one there (SignalGetter.hasNeighborSignal, Horizon's own). */
    public static boolean powered(BlockGetter level, BlockPos pos) {
        return did(level, "powered " + at(pos));
    }

    /** The strongest power that reaches the block there from those around (SignalGetter.getBestNeighborSignal, Horizon's own). */
    public static int signal(BlockGetter level, BlockPos pos) {
        String answer = ask(level, "signal " + at(pos));
        if (answer == null) throw new IllegalStateException("no world answers for the redstone at " + pos);
        return Integer.parseInt(answer);
    }

    /** The power the block there gives that way ("signalto", "directsignal": Horizon's own). */
    static int signal(BlockGetter level, String kind, BlockPos pos, net.minecraft.core.Direction direction) {
        String answer = ask(level, kind + " " + at(pos) + " " + direction.getSerializedName());
        if (answer == null) throw new IllegalStateException("no world answers for the redstone at " + pos);
        return Integer.parseInt(answer);
    }

    /**
     * A game event at a position's middle, of no entity's or a player's (null for none), with the state it is about (null for
     * none): Horizon's own, which sculk sensors and the like hear. One its game hasn't (a mod's) isn't heard.
     */
    public static void gameEvent(BlockGetter level, String id, net.minecraft.world.phys.Vec3 at, BlockState about, net.minecraft.world.entity.Entity by) {
        did(level, "gameevent " + id + " " + at.x + " " + at.y + " " + at.z + (about == null ? "" : " " + net.minecraft.world.level.block.HorizonGameBlocks.text(about)) + (by == null ? "" : " by " + by.getUUID()));
    }

    /**
     * A sound at a point, heard by the players near (Horizon's own): by all of them, where the game leaves out the one it is told of,
     * whose client plays it itself, running the mod's code there too: here it doesn't.
     */
    public static void sound(BlockGetter level, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source, double x, double y, double z, float volume, float pitch) {
        did(level, "sound " + sound.getLocation() + " " + source.getName() + " " + x + " " + y + " " + z + " " + volume + " " + pitch);
    }

    /**
     * What the block at a position holds up on each of its faces, as a shape ("support": each face's kind, in Direction's order: all of it, its middle, nothing): a whole block when they all hold all;
     * else a pixel's layer on those that hold all, a post's end in the middle of those that hold what hangs there (Horizon's SupportType, MIT).
     */
    public static net.minecraft.world.phys.shapes.VoxelShape support(BlockGetter level, net.minecraft.core.BlockPos pos) {
        String kinds = ask(level, "support " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (kinds == null || kinds.length() != 6) throw new IllegalStateException("no world answers what the block at " + pos + " holds up");
        if (kinds.equals("ffffff")) return net.minecraft.world.phys.shapes.Shapes.block();
        net.minecraft.world.phys.shapes.VoxelShape shape = net.minecraft.world.phys.shapes.Shapes.empty();
        for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
            char kind = kinds.charAt(side.ordinal());
            if (kind == '-') continue;
            double in = kind == 'f' ? 0 : 0.4375;
            double[] from = {in, in, in}, to = {1 - in, 1 - in, 1 - in};
            int axis = side.getAxis().ordinal();
            boolean far = side.getAxisDirection() == net.minecraft.core.Direction.AxisDirection.POSITIVE;
            from[axis] = far ? 0.9375 : 0;
            to[axis] = far ? 1 : 0.0625;
            shape = net.minecraft.world.phys.shapes.Shapes.or(shape, net.minecraft.world.phys.shapes.Shapes.box(from[0], from[1], from[2], to[0], to[1], to[2]));
        }
        return shape;
    }

    /** Whether the block at a position conducts redstone (BlockState.isRedstoneConductor): Horizon's own answer. */
    public static boolean conducts(BlockGetter level, net.minecraft.core.BlockPos pos) {
        String answer = ask(level, "conductor " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers whether the block at " + pos + " conducts redstone");
        return answer.equals("true");
    }

    /** A game rule's value by its name in Horizon's game: "true", "false" or a number; null when no world answers or it isn't one. */
    /** Whether a state hides all that is behind it: by its text, asked once ("solidrender"). */
    private static final java.util.Map<String, Boolean> SOLID = new java.util.HashMap<>();

    /** One above the highest block that counts for that map in a column ("surface"); the level's bottom for none. */
    public static int surface(LevelReader level, net.minecraft.world.level.levelgen.Heightmap.Types map, int x, int z) {
        String said = ask(level, "surface " + map + " " + x + " " + z);
        if (said == null) throw new UnsupportedOperationException("no world says how high the ground is at " + x + " " + z + " (horizon-port-neoforge)");
        return said.equals("-") ? level.getMinBuildHeight() : Integer.parseInt(said);
    }

    public static synchronized boolean solidRender(String state) {
        Boolean known = SOLID.get(state);
        if (known != null) return known;
        String said = ask("solidrender " + state);
        if (said == null) throw new UnsupportedOperationException("no world says whether " + state + " renders solid (horizon-port-neoforge)");
        SOLID.put(state, said.equals("true"));
        return said.equals("true");
    }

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
    public static net.minecraft.resources.ResourceKey<Level> dimension(BlockGetter level) {
        String answer = ask(level, "dimension");
        if (answer == null) throw new IllegalStateException("no world answers for its dimension");
        return (net.minecraft.resources.ResourceKey) net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.DIMENSION,
                net.minecraft.resources.ResourceLocation.parse(answer));
    }

    /**
     * Tells the comparators beside a position that its output changed ("outputsignal x y z": Horizon's own
     * update_neighbors with OutputSignal, which it does for vanilla's Level.updateNeighbourForOutputSignal; "false"
     * where the position isn't loaded, which does nothing, as in the game).
     */
    public static void outputSignal(BlockGetter level, BlockPos pos) {
        String answer = ask(level, "outputsignal " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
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
    public static String biome(BlockGetter level, BlockPos pos) {
        String answer = ask(level, "biome " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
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
    public static net.minecraft.world.level.dimension.DimensionType dimensionType(BlockGetter level) {
        String answer = ask(level, "dimensiontype");
        if (answer == null) throw new IllegalStateException("no world answers for its dimension type");
        return net.minecraft.world.level.dimension.HorizonDimensions.of(answer);
    }

    /** How much the level's sky light is lowered ("skydarken": Horizon's LevelRef::get_sky_darken, Level.getSkyDarken's). */
    public static int skyDarken(BlockGetter level) {
        String answer = ask(level, "skydarken");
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
    private static String[] weather(BlockGetter level) {
        String answer = ask(level, "weather");
        if (answer == null) throw new IllegalStateException("no world answers for the weather");
        return answer.split(" ");
    }

    /** The rain's level at the tick's end (weather). */
    public static float rainLevel(BlockGetter level) {
        return Float.intBitsToFloat(Integer.parseInt(weather(level)[0]));
    }

    /** The thunder's level at the tick's end, the rain's counted in it (weather). */
    public static float thunderLevel(BlockGetter level) {
        return Float.intBitsToFloat(Integer.parseInt(weather(level)[1]));
    }

    public static boolean isRaining(BlockGetter level) {
        return weather(level)[2].equals("true");
    }

    public static boolean isThundering(BlockGetter level) {
        return weather(level)[3].equals("true");
    }

    /**
     * Whether the sky light at a position is full ("cansee x y z": Horizon's LevelRef::can_see_sky), or, where Horizon has
     * none to read, what the game gives (observed in a server of 1.21.1, 2026-12-22): never in a dimension without sky
     * light; in one with it, yes in a chunk that isn't loaded, and above the world. Below the world refuses.
     */
    public static boolean canSeeSky(BlockGetter level, BlockPos pos) {
        String answer = ask(level, "cansee " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the sky above " + pos);
        if (!answer.equals("-")) return answer.equals("true");
        if (!dimensionType(level).hasSkyLight()) return false;
        if (!hasChunk(level, pos.getX() >> 4, pos.getZ() >> 4)) return true;
        int[] heights = heights(level);
        if (pos.getY() >= heights[0] + heights[1]) return true;
        throw new UnsupportedOperationException("the sky light below the world isn't known (horizon-port-neoforge): at " + pos);
    }

    /**
     * The sky's or the blocks' light at a position ("lights x y z": Horizon's LevelRef::brightness of both), or, where Horizon has none to read, what the game gives (observed: essais' explore Lights):
     * none in a dimension without sky light and below the world, the sky's whole above it and in a chunk that isn't loaded.
     */
    public static int light(BlockGetter level, BlockPos pos, boolean sky) {
        String answer = ask(level, "lights " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the light at " + pos);
        if (!answer.equals("-")) return Integer.parseInt(answer.substring(sky ? 0 : answer.indexOf(' ') + 1, sky ? answer.indexOf(' ') : answer.length()));
        return sky && dimensionType(level).hasSkyLight() && pos.getY() >= heights(level)[0] ? 15 : 0;
    }

    private static volatile long lastTime = -1;

    /** The game time of Horizon's world ("time": its ticks, as Horizon counts the game's); where the world can only be looked at (a block's shape asked for), as it was last told, this tick or the one before. */
    public static long gameTime() {
        String answer = ask("time");
        if (answer == null && lastTime < 0) throw new IllegalStateException("no world answers for the time");
        return answer == null ? lastTime : (lastTime = Long.parseLong(answer));
    }

    /** Whether the chunk at chunk coordinates is in Horizon's world ("loaded x z": "true" or "false"). */
    public static boolean hasChunk(BlockGetter level, int x, int z) {
        String answer = ask(level, "loaded " + x + " " + z);
        if (answer == null) throw new IllegalStateException("no world answers for the chunk " + x + " " + z);
        return answer.equals("true");
    }

    /**
     * The lowest block of the level Horizon runs the block entity in ("height": its lowest y and its height, as
     * Horizon's LevelHeightAccessor.getMinY and getHeight give them).
     */
    public static int minBuildHeight(BlockGetter level) {
        return heights(level)[0];
    }

    /** The height of the level Horizon runs the block entity in ("height"). */
    public static int height(BlockGetter level) {
        return heights(level)[1];
    }

    /** The last heights told of each level: another of the mod's threads looks at a chunk between them block by block, and would wait a tick for each. */
    private static final java.util.Map<BlockGetter, int[]> TOLD = new java.util.concurrent.ConcurrentHashMap<>();

    private static int[] heights(BlockGetter level) {
        int[] last = TOLD.get(level);
        if (last != null && aside()) return last;
        String answer = ask(level, "height");
        if (answer == null) throw new IllegalStateException("no world answers for its height");
        int space = answer.indexOf(' ');
        last = new int[] {Integer.parseInt(answer.substring(0, space)), Integer.parseInt(answer.substring(space + 1))};
        TOLD.put(level, last);
        return last;
    }

    /**
     * Level.isInWorldBounds, as Horizon's world answers it ("bounds x y z": within 30,000,000 blocks on x and z and
     * inside the level's build height).
     */
    public static boolean inWorldBounds(BlockGetter level, BlockPos pos) {
        String answer = ask(level, "bounds " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new IllegalStateException("no world answers for the bounds at " + pos);
        return answer.equals("true");
    }

    /**
     * Level.isLoaded, as Horizon's world answers it ("isloaded x y z": inside the level's height, its chunk loaded).
     */
    public static boolean isLoaded(BlockGetter level, BlockPos pos) {
        String answer = ask(level, "isloaded " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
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
    private static boolean gone(BlockGetter level, BlockPos pos, boolean done, boolean moved) {
        if (done && "true".equals(ask(level, "gone " + at(pos)))) net.minecraft.world.level.block.entity.HorizonBridge.removed((net.minecraft.server.level.ServerLevel) level, pos, moved);
        return done;
    }

    public static boolean setBlock(BlockGetter level, BlockPos pos, BlockState state, int flags) {
        String answer = ask(level, "block " + at(pos));
        if (answer == null) return false;
        int bracket = answer.indexOf('[');
        String id = bracket < 0 ? answer : answer.substring(0, bracket);
        Block block = state.getBlock();
        if (block.horizonId() == null) return false;
        String whole = "setblock " + at(pos) + " " + net.minecraft.world.level.block.HorizonGameBlocks.text(state) + " " + flags;
        if (!block.horizonId().toString().equals(id)) {
            net.minecraft.world.level.block.entity.HorizonGameBlockEntity.spills((Level) level, pos, id);
            return gone(level, pos, did(level, whole), false);
        }
        boolean changed = false;
        for (java.util.Map.Entry<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> e : state.getValues().entrySet()) {
            net.minecraft.world.level.block.state.properties.Property p = e.getKey();
            String said = ask(level, "set " + at(pos) + " " + p.getName() + " " + p.getName((Comparable) e.getValue()) + " " + flags);
            if (said == null) {
                changed = did(level, whole);
                break;
            }
            if (said.equals("true")) changed = true;
        }
        if (changed && (flags & 2) != 0 && level instanceof net.minecraft.server.level.ServerLevel own) net.minecraft.world.level.block.entity.HorizonAfar.updated(own, pos);
        return changed;
    }

    /** Where some blocks are (their ids, commas between) in the chunks from one to another, unloaded ones left out: chunk after chunk along x, then z; in each from the lowest, along x, then z. */
    public static java.util.List<BlockPos> blocksOf(BlockGetter level, ChunkPos from, ChunkPos to, String blocks) {
        String said = ask(level, "blocksof " + from.x + " " + from.z + " " + to.x + " " + to.z + " " + blocks);
        if (said == null) throw new IllegalStateException("no world says where the blocks " + blocks + " are");
        java.util.List<BlockPos> all = new java.util.ArrayList<>();
        if (said.isEmpty()) return all;
        String[] numbers = said.split(" ");
        for (int i = 0; i + 2 < numbers.length; i += 3) all.add(new BlockPos(Integer.parseInt(numbers[i]), Integer.parseInt(numbers[i + 1]), Integer.parseInt(numbers[i + 2])));
        return all;
    }

    /** A block of the game's ticks there now, as if its time had come. */
    public static void ticks(BlockGetter level, BlockPos pos) {
        ask(level, "blocktick " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
    }

    /** Whether the world's data have a loot table of that name. */
    public static boolean hasLoot(BlockGetter level, net.minecraft.resources.ResourceLocation id) {
        String said = ask(level, "resource " + id.getNamespace() + ":loot_table/" + id.getPath() + ".json");
        return said != null && !said.equals("-");
    }

    /** One roll of a loot table there, with that tool, for that one (null: none). */
    public static java.util.List<net.minecraft.world.item.ItemStack> loot(BlockGetter level, net.minecraft.resources.ResourceLocation id, net.minecraft.world.phys.Vec3 at, net.minecraft.world.item.ItemStack tool,
            net.minecraft.world.entity.Entity whom) {
        net.minecraft.nbt.Tag answer = HorizonAsk.tag(in(level) + "loot " + id + " " + at.x + " " + at.y + " " + at.z + " " + (whom == null || !whom.horizonThere() ? "-" : whom.horizonKey()) + " "
                + (tool == null || tool.isEmpty() ? "-" : tool.save(net.minecraft.core.HorizonAccess.INSTANCE).toString()));
        if (!(answer instanceof net.minecraft.nbt.ListTag all)) throw new IllegalStateException("no world rolls the loot table " + id);
        java.util.List<net.minecraft.world.item.ItemStack> stacks = new java.util.ArrayList<>();
        for (net.minecraft.nbt.Tag one : all) stacks.add(net.minecraft.world.item.ItemStack.parseOptional(net.minecraft.core.HorizonAccess.INSTANCE, (net.minecraft.nbt.CompoundTag) one));
        return stacks;
    }
}
