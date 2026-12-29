package net.minecraft.world.entity.ai.village.poi;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * The stand-in for the game's PoiManager: a level's points of interest, those of the mod's own kinds, found where their blocks are (Horizon's world, asked each time). Searched
 * after Horizon's own way for its villagers' (villager_brain.rs, MIT; compared: probe/PointsProbe). TODO: the game's own kinds, whom its villagers take, are Horizon's: none is
 * found here, and one who asks for one is told so.
 */
public class PoiManager extends net.minecraft.world.level.chunk.storage.SectionStorage<PoiSection> {
    public static final int MAX_VILLAGE_DISTANCE = 6;
    public static final int VILLAGE_SECTION_SIZE = 1;
    /** The game's own kinds. */
    private static final List<String> OF_THE_GAME = List.of("armorer", "butcher", "cartographer", "cleric", "farmer", "fisherman", "fletcher", "leatherworker", "librarian", "mason", "shepherd", "toolsmith",
            "weaponsmith", "home", "meeting", "beehive", "bee_nest", "nether_portal", "lodestone", "lightning_rod");

    private final ServerLevel level;
    /** Those someone holds a place at, or has let one go of: kept as long as the game runs. */
    private final Map<BlockPos, PoiRecord> held = new HashMap<>();

    /** Not the game's constructor, which reads its files. */
    public PoiManager(ServerLevel level) {
        this.level = level;
    }

    /** The mod's own kinds that are looked for. */
    private static List<Holder<PoiType>> kinds(Predicate<Holder<PoiType>> typePredicate) {
        List<Holder<PoiType>> all = new ArrayList<>();
        for (ResourceKey<?> key : HorizonRegistries.registeredKeys(Registries.POINT_OF_INTEREST_TYPE)) {
            Holder<PoiType> kind = HorizonRegistries.holder(key, (PoiType) HorizonRegistries.get(key));
            if (typePredicate.test(kind)) all.add(kind);
        }
        for (String name : OF_THE_GAME) {
            Holder<PoiType> kind = HorizonRegistries.holder(PoiTypes.key(name), PoiTypes.UNKNOWN);
            if (typePredicate.test(kind)) throw net.minecraft.HorizonRefused.of("looking for the game's own points of interest (" + name + ")");
        }
        return all;
    }

    private static Optional<Holder<PoiType>> kind(BlockState state) {
        for (Holder<PoiType> kind : kinds(PoiManager::ours)) if (kind.value().is(state)) return Optional.of(kind);
        return Optional.empty();
    }

    private static boolean ours(Holder<PoiType> kind) {
        return kind.value() != PoiTypes.UNKNOWN;
    }

    private PoiRecord at(BlockPos pos, Holder<PoiType> kind) {
        PoiRecord known = held.get(pos);
        return known != null && known.getPoiType().equals(kind) ? known : new PoiRecord(pos, kind, () -> {});
    }

    /** Those of some kinds in a chunk's column, from the lowest section; the whole of what is found, asked for a box of chunks at once. */
    private Stream<PoiRecord> found(Predicate<Holder<PoiType>> typePredicate, ChunkPos from, ChunkPos to, Occupancy status) {
        List<Holder<PoiType>> kinds = kinds(typePredicate);
        if (kinds.isEmpty()) return Stream.empty();
        java.util.Set<String> blocks = new java.util.LinkedHashSet<>();
        for (Holder<PoiType> kind : kinds) for (BlockState state : kind.value().matchingStates()) blocks.add(state.getBlockHolder().getRegisteredName());
        List<PoiRecord> all = new ArrayList<>();
        // By section: the game keeps those of one in a set by kind.
        Map<Holder<PoiType>, java.util.Set<PoiRecord>> section = new HashMap<>();
        long last = 0;
        for (BlockPos pos : HorizonWorld.blocksOf(level, from, to, String.join(",", blocks))) {
            BlockState state = level.getBlockState(pos);
            for (Holder<PoiType> kind : kinds) {
                if (!kind.value().is(state)) continue;
                long here = net.minecraft.core.SectionPos.asLong(pos);
                if (here != last) emptied(section, all);
                last = here;
                section.computeIfAbsent(kind, k -> new java.util.HashSet<>()).add(at(pos, kind));
                break;
            }
        }
        emptied(section, all);
        return all.stream().filter(status.getTest());
    }

    private static void emptied(Map<Holder<PoiType>, java.util.Set<PoiRecord>> section, List<PoiRecord> all) {
        for (java.util.Set<PoiRecord> one : section.values()) all.addAll(one);
        section.clear();
    }

    /** Its blocks say it themselves. */
    public void add(BlockPos pos, Holder<PoiType> type) {}

    public void remove(BlockPos pos) {
        held.remove(pos);
    }

    public long getCountInRange(Predicate<Holder<PoiType>> typePredicate, BlockPos pos, int distance, Occupancy status) {
        return getInRange(typePredicate, pos, distance, status).count();
    }

    public boolean existsAtPosition(ResourceKey<PoiType> type, BlockPos pos) {
        return exists(pos, kind -> kind.is(type));
    }

    public Stream<PoiRecord> getInSquare(Predicate<Holder<PoiType>> typePredicate, BlockPos pos, int distance, Occupancy status) {
        int chunks = Math.floorDiv(distance, 16) + 1;
        ChunkPos middle = new ChunkPos(pos);
        return found(typePredicate, new ChunkPos(middle.x - chunks, middle.z - chunks), new ChunkPos(middle.x + chunks, middle.z + chunks), status)
                .filter(point -> Math.abs(point.getPos().getX() - pos.getX()) <= distance && Math.abs(point.getPos().getZ() - pos.getZ()) <= distance);
    }

    public Stream<PoiRecord> getInRange(Predicate<Holder<PoiType>> typePredicate, BlockPos pos, int distance, Occupancy status) {
        int far = distance * distance;
        return getInSquare(typePredicate, pos, distance, status).filter(point -> point.getPos().distSqr(pos) <= far);
    }

    public Stream<PoiRecord> getInChunk(Predicate<Holder<PoiType>> typePredicate, ChunkPos posChunk, Occupancy status) {
        return found(typePredicate, posChunk, posChunk, status);
    }

    public Stream<BlockPos> findAll(Predicate<Holder<PoiType>> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, Occupancy status) {
        return getInRange(typePredicate, pos, distance, status).map(PoiRecord::getPos).filter(posPredicate);
    }

    public Stream<Pair<Holder<PoiType>, BlockPos>> findAllWithType(Predicate<Holder<PoiType>> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, Occupancy status) {
        return getInRange(typePredicate, pos, distance, status).filter(point -> posPredicate.test(point.getPos())).map(point -> Pair.of(point.getPoiType(), point.getPos()));
    }

    public Stream<Pair<Holder<PoiType>, BlockPos>> findAllClosestFirstWithType(Predicate<Holder<PoiType>> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, Occupancy status) {
        return findAllWithType(typePredicate, posPredicate, pos, distance, status).sorted(Comparator.comparingDouble(point -> point.getSecond().distSqr(pos)));
    }

    public Optional<BlockPos> find(Predicate<Holder<PoiType>> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, Occupancy status) {
        return findAll(typePredicate, posPredicate, pos, distance, status).findFirst();
    }

    public Optional<BlockPos> findClosest(Predicate<Holder<PoiType>> typePredicate, BlockPos pos, int distance, Occupancy status) {
        return getInRange(typePredicate, pos, distance, status).map(PoiRecord::getPos).min(Comparator.comparingDouble(point -> point.distSqr(pos)));
    }

    public Optional<Pair<Holder<PoiType>, BlockPos>> findClosestWithType(Predicate<Holder<PoiType>> typePredicate, BlockPos pos, int distance, Occupancy status) {
        return getInRange(typePredicate, pos, distance, status).min(Comparator.comparingDouble(point -> point.getPos().distSqr(pos))).map(point -> Pair.of(point.getPoiType(), point.getPos()));
    }

    public Optional<BlockPos> findClosest(Predicate<Holder<PoiType>> typePredicate, Predicate<BlockPos> posPredicate, BlockPos pos, int distance, Occupancy status) {
        return getInRange(typePredicate, pos, distance, status).map(PoiRecord::getPos).filter(posPredicate).min(Comparator.comparingDouble(point -> point.distSqr(pos)));
    }

    public Optional<BlockPos> take(Predicate<Holder<PoiType>> typePredicate, BiPredicate<Holder<PoiType>, BlockPos> combinedTypePosPredicate, BlockPos pos, int distance) {
        return getInRange(typePredicate, pos, distance, Occupancy.HAS_SPACE).filter(point -> combinedTypePosPredicate.test(point.getPoiType(), point.getPos())).findFirst().map(point -> {
            held.put(point.getPos(), point);
            point.acquireTicket();
            return point.getPos();
        });
    }

    public Optional<BlockPos> getRandom(Predicate<Holder<PoiType>> typePredicate, Predicate<BlockPos> posPredicate, Occupancy status, BlockPos pos, int distance, RandomSource random) {
        List<PoiRecord> all = new ArrayList<>(getInRange(typePredicate, pos, distance, status).toList());
        for (int left = all.size(); left > 1; left--) Collections.swap(all, left - 1, random.nextInt(left));
        return all.stream().filter(point -> posPredicate.test(point.getPos())).findFirst().map(PoiRecord::getPos);
    }

    public boolean release(BlockPos pos) {
        Holder<PoiType> kind = getType(pos).orElseThrow(() -> new IllegalStateException("POI never registered at " + pos));
        PoiRecord point = at(pos, kind);
        held.put(pos, point);
        return point.releaseTicket();
    }

    public boolean exists(BlockPos pos, Predicate<Holder<PoiType>> typePredicate) {
        return getType(pos).filter(typePredicate).isPresent();
    }

    public Optional<Holder<PoiType>> getType(BlockPos pos) {
        return kind(level.getBlockState(pos));
    }

    @Deprecated
    public int getFreeTickets(BlockPos pos) {
        return getType(pos).map(kind -> at(pos, kind).getFreeTickets()).orElse(0);
    }

    public void tick(BooleanSupplier aheadOfTime) {}

    /** The stand-in for PoiManager.Occupancy: whether anyone has a place there. */
    public enum Occupancy {
        HAS_SPACE(PoiRecord::hasSpace),
        IS_OCCUPIED(PoiRecord::isOccupied),
        ANY(point -> true);

        private final Predicate<? super PoiRecord> test;

        Occupancy(Predicate<? super PoiRecord> test) {
            this.test = test;
        }

        public Predicate<? super PoiRecord> getTest() {
            return test;
        }
    }
}
