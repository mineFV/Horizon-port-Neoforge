package net.minecraft.core;

/**
 * The stand-in for the game's Vec3i: three int coordinates (Horizon's `horizon-core/src/position.rs`, BlockPos's
 * x, y, z). What the game answers beyond that is observed (`standins`, probe/), and each method says so.
 */
public class Vec3i implements Comparable<Vec3i> {
    /** Observed: one Vec3i of zeros, the same object each time. */
    public static final Vec3i ZERO = new Vec3i(0, 0, 0);

    private int x;
    private int y;
    private int z;

    public Vec3i(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    /** For MutableBlockPos, which changes its coordinates in place. */
    protected Vec3i setX(int x) {
        this.x = x;
        return this;
    }

    protected Vec3i setY(int y) {
        this.y = y;
        return this;
    }

    protected Vec3i setZ(int z) {
        this.z = z;
        return this;
    }

    /**
     * Observed: equal to any Vec3i of the same coordinates, whatever its class (a Vec3i, a BlockPos, a
     * MutableBlockPos, a mod's subclass); Horizon's positions as keys are equal by coordinates (`game/explosion.rs`).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vec3i other)) return false;
        return x == other.x && y == other.y && z == other.z;
    }

    /** `game/explosion.rs` and `horizon-world/src/level/redstone.rs`, Vec3i.hashCode: (y + z * 31) * 31 + x. */
    @Override
    public int hashCode() {
        return (y + z * 31) * 31 + x;
    }

    /**
     * The game's order of positions (Horizon's `game/explosion.rs`: y, then z, then x), and the number it gives as
     * observed: the first coordinate that differs, this one's minus the other's, as an int subtraction that wraps
     * ((MAX, 0, 0) against (MIN, 0, 0) gives -1).
     */
    @Override
    public int compareTo(Vec3i other) {
        if (y != other.y) return y - other.y;
        if (z != other.z) return z - other.z;
        return x - other.x;
    }

    /**
     * Observed: the squared distance, in doubles (a difference of extremes doesn't wrap): ((double) x - other's x)
     * squared, and so on, summed.
     */
    /** Of its block's middle from there. */
    public double distToCenterSqr(double x, double y, double z) {
        double dx = getX() + 0.5 - x, dy = getY() + 0.5 - y, dz = getZ() + 0.5 - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distToCenterSqr(Position pos) {
        return distToCenterSqr(pos.x(), pos.y(), pos.z());
    }

    public double distSqr(Vec3i other) {
        double dx = (double) x - other.x;
        double dy = (double) y - other.y;
        double dz = (double) z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Observed: the class's simple name, then the coordinates ("BlockPos{x=1, y=2, z=3}", "{x=1, y=2, z=3}" for an
     * anonymous class); Horizon writes the same for a BlockPos (`game/lan_actions.rs`).
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{x=" + x + ", y=" + y + ", z=" + z + "}";
    }

    // ---- from it to others: itself when nothing is added (compared: probe/VecProbe)

    public Vec3i offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? this : new Vec3i(getX() + dx, getY() + dy, getZ() + dz);
    }

    public Vec3i offset(Vec3i vector) {
        return offset(vector.getX(), vector.getY(), vector.getZ());
    }

    public Vec3i subtract(Vec3i vector) {
        return offset(-vector.getX(), -vector.getY(), -vector.getZ());
    }

    public Vec3i multiply(int scalar) {
        return scalar == 1 ? this : scalar == 0 ? ZERO : new Vec3i(getX() * scalar, getY() * scalar, getZ() * scalar);
    }

    public Vec3i above() {
        return above(1);
    }

    public Vec3i above(int distance) {
        return relative(Direction.UP, distance);
    }

    public Vec3i below() {
        return below(1);
    }

    public Vec3i below(int distance) {
        return relative(Direction.DOWN, distance);
    }

    public Vec3i north() {
        return north(1);
    }

    public Vec3i north(int distance) {
        return relative(Direction.NORTH, distance);
    }

    public Vec3i south() {
        return south(1);
    }

    public Vec3i south(int distance) {
        return relative(Direction.SOUTH, distance);
    }

    public Vec3i west() {
        return west(1);
    }

    public Vec3i west(int distance) {
        return relative(Direction.WEST, distance);
    }

    public Vec3i east() {
        return east(1);
    }

    public Vec3i east(int distance) {
        return relative(Direction.EAST, distance);
    }

    public Vec3i relative(Direction direction) {
        return relative(direction, 1);
    }

    public Vec3i relative(Direction direction, int distance) {
        return distance == 0 ? this : new Vec3i(getX() + direction.getStepX() * distance, getY() + direction.getStepY() * distance, getZ() + direction.getStepZ() * distance);
    }

    public Vec3i relative(Direction.Axis axis, int amount) {
        return amount == 0 ? this : new Vec3i(getX() + (axis == Direction.Axis.X ? amount : 0), getY() + (axis == Direction.Axis.Y ? amount : 0), getZ() + (axis == Direction.Axis.Z ? amount : 0));
    }

    public Vec3i cross(Vec3i vector) {
        return new Vec3i(getY() * vector.getZ() - getZ() * vector.getY(), getZ() * vector.getX() - getX() * vector.getZ(), getX() * vector.getY() - getY() * vector.getX());
    }

    public boolean closerThan(Vec3i vector, double distance) {
        return distSqr(vector) < distance * distance;
    }

    public boolean closerToCenterThan(Position position, double distance) {
        return distToCenterSqr(position) < distance * distance;
    }

    public double distToLowCornerSqr(double x, double y, double z) {
        double dx = getX() - x, dy = getY() - y, dz = getZ() - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public int distManhattan(Vec3i vector) {
        float x = Math.abs(vector.getX() - getX()), y = Math.abs(vector.getY() - getY()), z = Math.abs(vector.getZ() - getZ());
        return (int) (x + y + z);
    }

    public int get(Direction.Axis axis) {
        return axis == Direction.Axis.X ? x : axis == Direction.Axis.Y ? y : z;
    }

    public String toShortString() {
        return getX() + ", " + getY() + ", " + getZ();
    }
}
