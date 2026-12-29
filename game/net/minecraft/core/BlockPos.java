package net.minecraft.core;

/**
 * The stand-in for the game's BlockPos, from Horizon's `horizon-core/src/position.rs`: its packed form (`pack`,
 * `unpack`: 26 bits of x, 26 of z, 12 of y, truncated as in vanilla) and its offsets, which wrap as Java's int
 * additions do (`offset`, `wrapping_add`). Which object a method gives back (this one, a new one, of which class)
 * is observed (`standins`, probe/).
 */
public class BlockPos extends Vec3i {
    // The game's codecs: built as objects that don't run yet (HorizonCodecs, HorizonStreamCodecs).
    public static final com.mojang.serialization.Codec<BlockPos> CODEC = com.mojang.serialization.Codec.INT_STREAM.<BlockPos>comapFlatMap(
            of -> net.minecraft.Util.fixedSize(of, 3).map(p -> new BlockPos(p[0], p[1], p[2])), pos -> java.util.stream.IntStream.of(pos.getX(), pos.getY(), pos.getZ())).stable();
    public static final net.minecraft.network.codec.StreamCodec<Object, BlockPos> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("BlockPos.STREAM_CODEC");

    /** Observed: a BlockPos of its own, not Vec3i.ZERO. */
    public static final BlockPos ZERO = new BlockPos(0, 0, 0);

    public BlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    /** position.rs, `pack`. */
    public static long asLong(int x, int y, int z) {
        return ((long) x & 0x3FFFFFFL) << 38 | ((long) z & 0x3FFFFFFL) << 12 | ((long) y & 0xFFFL);
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }

    /** position.rs, `unpack`: x is the top 26 bits, sign kept. */
    public static int getX(long packed) {
        return (int) (packed >> 38);
    }

    /** position.rs, `unpack`: y is the low 12 bits, sign kept. */
    public static int getY(long packed) {
        return (int) (packed << 52 >> 52);
    }

    /** position.rs, `unpack`: z is the 26 bits above y, sign kept. */
    public static int getZ(long packed) {
        return (int) (packed << 26 >> 38);
    }

    public static BlockPos of(long packed) {
        return new BlockPos(getX(packed), getY(packed), getZ(packed));
    }

    /**
     * Observed: the block a point is in, each coordinate rounded down as an int cast then one less when the cast
     * went up (NaN gives 0, beyond the ints the cast's bound, below MIN it wraps to MAX).
     */
    public static BlockPos containing(double x, double y, double z) {
        return new BlockPos(floor(x), floor(y), floor(z));
    }

    /** Observed: the block a position is in, as containing(x, y, z). */
    public static BlockPos containing(Position p) {
        return containing(p.x(), p.y(), p.z());
    }

    /** Observed: the middle of the block (Vec3.atCenterOf). */
    public net.minecraft.world.phys.Vec3 getCenter() {
        return net.minecraft.world.phys.Vec3.atCenterOf(this);
    }

    private static int floor(double d) {
        int i = (int) d;
        return d < i ? i - 1 : i;
    }

    /** Observed: this one when nothing is added, else a new BlockPos. */
    public BlockPos offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? this : new BlockPos(getX() + dx, getY() + dy, getZ() + dz);
    }

    /** Observed: as offset(int, int, int), called on this object (a MutableBlockPos gives a new BlockPos). */
    public BlockPos offset(Vec3i v) {
        return offset(v.getX(), v.getY(), v.getZ());
    }

    /** Observed: offset by the negated coordinates, which wrap ((1, 2, 3) less (MIN, 0, 0) gives x = -2147483647). */
    public BlockPos subtract(Vec3i v) {
        return offset(-v.getX(), -v.getY(), -v.getZ());
    }

    /** One step towards a direction: its normal added (Horizon's `geometry::Direction::normal`); always a new one. */
    public BlockPos relative(Direction direction) {
        return new BlockPos(getX() + direction.getStepX(), getY() + direction.getStepY(), getZ() + direction.getStepZ());
    }

    /** Observed: this one for 0 steps, else the normal times n added, each with int wrapping. */
    public BlockPos relative(Direction direction, int n) {
        if (n == 0) return this;
        return new BlockPos(getX() + direction.getStepX() * n, getY() + direction.getStepY() * n, getZ() + direction.getStepZ() * n);
    }

    public BlockPos atY(int y) {
        return new BlockPos(getX(), y, getZ());
    }

    public BlockPos above() {
        return new BlockPos(getX(), getY() + 1, getZ());
    }

    public BlockPos below() {
        return new BlockPos(getX(), getY() - 1, getZ());
    }

    public BlockPos north() {
        return new BlockPos(getX(), getY(), getZ() - 1);
    }

    public BlockPos south() {
        return new BlockPos(getX(), getY(), getZ() + 1);
    }

    public BlockPos west() {
        return new BlockPos(getX() - 1, getY(), getZ());
    }

    public BlockPos east() {
        return new BlockPos(getX() + 1, getY(), getZ());
    }

    /** Observed: relative(direction, n), called on this object. */
    public BlockPos above(int n) {
        return relative(Direction.UP, n);
    }

    public BlockPos below(int n) {
        return relative(Direction.DOWN, n);
    }

    public BlockPos north(int n) {
        return relative(Direction.NORTH, n);
    }

    public BlockPos south(int n) {
        return relative(Direction.SOUTH, n);
    }

    public BlockPos west(int n) {
        return relative(Direction.WEST, n);
    }

    public BlockPos east(int n) {
        return relative(Direction.EAST, n);
    }

    public MutableBlockPos mutable() {
        return new MutableBlockPos(getX(), getY(), getZ());
    }

    public BlockPos multiply(int scalar) {
        return scalar == 1 ? this : scalar == 0 ? ZERO : new BlockPos(getX() * scalar, getY() * scalar, getZ() * scalar);
    }

    public BlockPos relative(Direction.Axis axis, int amount) {
        return amount == 0 ? this : new BlockPos(getX() + (axis == Direction.Axis.X ? amount : 0), getY() + (axis == Direction.Axis.Y ? amount : 0), getZ() + (axis == Direction.Axis.Z ? amount : 0));
    }

    public BlockPos rotate(net.minecraft.world.level.block.Rotation rotation) {
        if (rotation == net.minecraft.world.level.block.Rotation.CLOCKWISE_90) return new BlockPos(-getZ(), getY(), getX());
        if (rotation == net.minecraft.world.level.block.Rotation.CLOCKWISE_180) return new BlockPos(-getX(), getY(), -getZ());
        return rotation == net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90 ? new BlockPos(getZ(), getY(), -getX()) : this;
    }

    public BlockPos cross(Vec3i vector) {
        return new BlockPos(getY() * vector.getZ() - getZ() * vector.getY(), getZ() * vector.getX() - getX() * vector.getZ(), getX() * vector.getY() - getY() * vector.getX());
    }

    public net.minecraft.world.phys.Vec3 getBottomCenter() {
        return net.minecraft.world.phys.Vec3.atBottomCenterOf(this);
    }

    /** Observed: this one (a mod's subclass too); a MutableBlockPos gives a copy. */
    public BlockPos immutable() {
        return this;
    }

    /**
     * The stand-in for the game's BlockPos.MutableBlockPos: a position changed in place. Observed: what it gives
     * that isn't itself is a new BlockPos (never this one, even for an offset of nothing), and its setters give it.
     */
    public static class MutableBlockPos extends BlockPos {
        public MutableBlockPos() {
            this(0, 0, 0);
        }

        public MutableBlockPos(int x, int y, int z) {
            super(x, y, z);
        }

        public MutableBlockPos(double x, double y, double z) {
            this(net.minecraft.util.Mth.floor(x), net.minecraft.util.Mth.floor(y), net.minecraft.util.Mth.floor(z));
        }

        @Override
        public BlockPos multiply(int scalar) {
            return super.multiply(scalar).immutable();
        }

        @Override
        public BlockPos relative(Direction.Axis axis, int amount) {
            return super.relative(axis, amount).immutable();
        }

        @Override
        public BlockPos rotate(net.minecraft.world.level.block.Rotation rotation) {
            return super.rotate(rotation).immutable();
        }

        @Override
        public BlockPos offset(int dx, int dy, int dz) {
            return super.offset(dx, dy, dz).immutable();
        }

        @Override
        public BlockPos relative(Direction direction, int n) {
            return super.relative(direction, n).immutable();
        }

        @Override
        public BlockPos immutable() {
            return new BlockPos(getX(), getY(), getZ());
        }

        public MutableBlockPos set(int x, int y, int z) {
            setX(x);
            setY(y);
            setZ(z);
            return this;
        }

        public MutableBlockPos set(double x, double y, double z) {
            return set(net.minecraft.util.Mth.floor(x), net.minecraft.util.Mth.floor(y), net.minecraft.util.Mth.floor(z));
        }

        public MutableBlockPos set(Vec3i vector) {
            return set(vector.getX(), vector.getY(), vector.getZ());
        }

        public MutableBlockPos set(long packedPos) {
            return set(getX(packedPos), getY(packedPos), getZ(packedPos));
        }

        public MutableBlockPos move(Direction direction, int n) {
            return set(getX() + direction.getStepX() * n, getY() + direction.getStepY() * n, getZ() + direction.getStepZ() * n);
        }

        public MutableBlockPos move(int x, int y, int z) {
            return set(getX() + x, getY() + y, getZ() + z);
        }

        public MutableBlockPos move(Vec3i offset) {
            return set(getX() + offset.getX(), getY() + offset.getY(), getZ() + offset.getZ());
        }

        public MutableBlockPos clamp(Direction.Axis axis, int min, int max) {
            if (axis == Direction.Axis.X) return set(Math.max(min, Math.min(getX(), max)), getY(), getZ());
            return axis == Direction.Axis.Y ? set(getX(), Math.max(min, Math.min(getY(), max)), getZ()) : set(getX(), getY(), Math.max(min, Math.min(getZ(), max)));
        }

        public MutableBlockPos setWithOffset(Vec3i v, Direction direction) {
            return set(v.getX() + direction.getStepX(), v.getY() + direction.getStepY(), v.getZ() + direction.getStepZ());
        }

        public MutableBlockPos setWithOffset(Vec3i v, int dx, int dy, int dz) {
            return set(v.getX() + dx, v.getY() + dy, v.getZ() + dz);
        }

        public MutableBlockPos setWithOffset(Vec3i v, Vec3i w) {
            return set(v.getX() + w.getX(), v.getY() + w.getY(), v.getZ() + w.getZ());
        }

        public MutableBlockPos move(Direction direction) {
            return set(getX() + direction.getStepX(), getY() + direction.getStepY(), getZ() + direction.getStepZ());
        }

        @Override
        public MutableBlockPos setX(int x) {
            super.setX(x);
            return this;
        }

        @Override
        public MutableBlockPos setY(int y) {
            super.setY(y);
            return this;
        }

        @Override
        public MutableBlockPos setZ(int z) {
            super.setZ(z);
            return this;
        }
    }

    // ---- all those between two (observed: essais' explore Slots, probe/PlacingProbe): x first, then y, then z ----

    /** The same mutable position each time, moved on. */
    public static Iterable<BlockPos> betweenClosed(BlockPos first, BlockPos second) {
        return betweenClosed(Math.min(first.getX(), second.getX()), Math.min(first.getY(), second.getY()), Math.min(first.getZ(), second.getZ()), Math.max(first.getX(), second.getX()),
                Math.max(first.getY(), second.getY()), Math.max(first.getZ(), second.getZ()));
    }

    /** None when a bound is past the other. */
    public static Iterable<BlockPos> betweenClosed(int x1, int y1, int z1, int x2, int y2, int z2) {
        return () -> new HorizonBetween(x1, y1, z1, x2, y2, z2);
    }

    public static java.util.stream.Stream<BlockPos> betweenClosedStream(BlockPos first, BlockPos second) {
        return java.util.stream.StreamSupport.stream(betweenClosed(first, second).spliterator(), false);
    }

    public static java.util.stream.Stream<BlockPos> betweenClosedStream(int x1, int y1, int z1, int x2, int y2, int z2) {
        return java.util.stream.StreamSupport.stream(betweenClosed(x1, y1, z1, x2, y2, z2).spliterator(), false);
    }

    /** That point brought within this block, a hair from its faces (observed: probe/ArrowProbe). */
    public net.minecraft.world.phys.Vec3 clampLocationWithin(net.minecraft.world.phys.Vec3 pos) {
        return new net.minecraft.world.phys.Vec3(net.minecraft.util.Mth.clamp(pos.x, getX() + 1.0E-5F, getX() + 1.0 - 1.0E-5F), net.minecraft.util.Mth.clamp(pos.y, getY() + 1.0E-5F, getY() + 1.0 - 1.0E-5F),
                net.minecraft.util.Mth.clamp(pos.z, getZ() + 1.0E-5F, getZ() + 1.0 - 1.0E-5F));
    }

    // ---- others beside it (observed: essais' explore Maths; compared: probe/VecProbe)

    public static final int PACKED_Y_LENGTH = 12;

    public BlockPos(Vec3i vector) {
        this(vector.getX(), vector.getY(), vector.getZ());
    }

    public static long offset(long pos, Direction direction) {
        return offset(pos, direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }

    public static long offset(long pos, int dx, int dy, int dz) {
        return asLong(getX(pos) + dx, getY(pos) + dy, getZ(pos) + dz);
    }

    /** Its section's lowest corner of sixteen, of its height alone. */
    public static long getFlatIndex(long packedPos) {
        return packedPos & -16L;
    }

    public static BlockPos min(BlockPos pos1, BlockPos pos2) {
        return new BlockPos(Math.min(pos1.getX(), pos2.getX()), Math.min(pos1.getY(), pos2.getY()), Math.min(pos1.getZ(), pos2.getZ()));
    }

    public static BlockPos max(BlockPos pos1, BlockPos pos2) {
        return new BlockPos(Math.max(pos1.getX(), pos2.getX()), Math.max(pos1.getY(), pos2.getY()), Math.max(pos1.getZ(), pos2.getZ()));
    }

    public static Iterable<BlockPos> randomInCube(net.minecraft.util.RandomSource random, int amount, BlockPos center, int radius) {
        return randomBetweenClosed(random, amount, center.getX() - radius, center.getY() - radius, center.getZ() - radius, center.getX() + radius, center.getY() + radius, center.getZ() + radius);
    }

    /** So many of those between, at random: the same mutable position each time. */
    public static Iterable<BlockPos> randomBetweenClosed(net.minecraft.util.RandomSource random, int amount, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        int wide = maxX - minX + 1, high = maxY - minY + 1, deep = maxZ - minZ + 1;
        return () -> new HorizonPositions(amount, (here, n) -> here.set(minX + random.nextInt(wide), minY + random.nextInt(high), minZ + random.nextInt(deep)));
    }

    public static java.util.stream.Stream<BlockPos> squareOutSouthEast(BlockPos pos) {
        return java.util.stream.Stream.of(pos, pos.south(), pos.east(), pos.south().east());
    }

    /** All those within so many blocks each way, the nearest by its steps first: the same mutable position each time. */
    public static Iterable<BlockPos> withinManhattan(BlockPos pos, int xSize, int ySize, int zSize) {
        java.util.List<int[]> all = new java.util.ArrayList<>();
        for (int far = 0; far <= xSize + ySize + zSize; far++) {
            int xs = Math.min(xSize, far);
            for (int x = -xs; x <= xs; x++) {
                int ys = Math.min(ySize, far - Math.abs(x));
                for (int y = -ys; y <= ys; y++) {
                    int z = far - Math.abs(x) - Math.abs(y);
                    if (z > zSize) continue;
                    all.add(new int[] {x, y, z});
                    if (z != 0) all.add(new int[] {x, y, -z});
                }
            }
        }
        return () -> new HorizonPositions(all.size(), (here, n) -> here.set(pos.getX() + all.get(n)[0], pos.getY() + all.get(n)[1], pos.getZ() + all.get(n)[2]));
    }

    public static java.util.Optional<BlockPos> findClosestMatch(BlockPos pos, int width, int height, java.util.function.Predicate<BlockPos> posFilter) {
        for (BlockPos at : withinManhattan(pos, width, height, width)) if (posFilter.test(at)) return java.util.Optional.of(at);
        return java.util.Optional.empty();
    }

    public static java.util.stream.Stream<BlockPos> withinManhattanStream(BlockPos pos, int xSize, int ySize, int zSize) {
        return java.util.stream.StreamSupport.stream(withinManhattan(pos, xSize, ySize, zSize).spliterator(), false);
    }

    public static java.util.stream.Stream<BlockPos> betweenClosedStream(net.minecraft.world.phys.AABB aabb) {
        return betweenClosedStream(net.minecraft.util.Mth.floor(aabb.minX), net.minecraft.util.Mth.floor(aabb.minY), net.minecraft.util.Mth.floor(aabb.minZ), net.minecraft.util.Mth.floor(aabb.maxX), net.minecraft.util.Mth.floor(aabb.maxY),
                net.minecraft.util.Mth.floor(aabb.maxZ));
    }

    /** Round and round out from it, on a plane of those two ways (Horizon's portal_travel.rs, `spiral_around`). */
    public static Iterable<MutableBlockPos> spiralAround(BlockPos center, int size, Direction rotationDirection, Direction expansionDirection) {
        if (rotationDirection.getAxis() == expansionDirection.getAxis()) throw new IllegalStateException("The two directions cannot be on the same axis");
        java.util.List<MutableBlockPos> all = new java.util.ArrayList<>();
        Direction[] ways = {rotationDirection, expansionDirection, rotationDirection.getOpposite(), expansionDirection.getOpposite()};
        BlockPos last = center.relative(expansionDirection);
        int legs = 4 * size, leg = -1, long_ = 0, at = 0;
        while (true) {
            last = last.relative(ways[(leg + 4) % 4]);
            if (at >= long_) {
                if (leg >= legs) return all;
                leg++;
                at = 0;
                long_ = leg / 2 + 1;
            }
            at++;
            all.add(last.mutable());
        }
    }

    /** From there to those beside, and so on, the nearest first; how many were taken. */
    public static int breadthFirstTraversal(BlockPos startPos, int radius, int maxBlocks, java.util.function.BiConsumer<BlockPos, java.util.function.Consumer<BlockPos>> childrenGetter,
            java.util.function.Predicate<BlockPos> action) {
        java.util.Queue<java.util.Map.Entry<BlockPos, Integer>> next = new java.util.ArrayDeque<>();
        java.util.Set<Long> seen = new java.util.HashSet<>();
        next.add(java.util.Map.entry(startPos, 0));
        int taken = 0;
        while (!next.isEmpty()) {
            java.util.Map.Entry<BlockPos, Integer> one = next.poll();
            BlockPos pos = one.getKey();
            int far = one.getValue();
            if (!seen.add(pos.asLong()) || !action.test(pos)) continue;
            if (++taken >= maxBlocks) return taken;
            if (far < radius) childrenGetter.accept(pos, child -> next.add(java.util.Map.entry(child, far + 1)));
        }
        return taken;
    }
}
