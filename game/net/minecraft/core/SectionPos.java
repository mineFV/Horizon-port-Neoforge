package net.minecraft.core;

/** The stand-in for the game's SectionPos: its coordinates' arithmetic, observed. */
public class SectionPos extends Vec3i {
    public static final int SECTION_BITS = 4;
    public static final int SECTION_SIZE = 16;
    public static final int SECTION_MASK = 15;
    public static final int SECTION_HALF_SIZE = 8;
    public static final int SECTION_MAX_INDEX = 15;

    private SectionPos(int x, int y, int z) {
        super(x, y, z);
    }

    public static int posToSectionCoord(double pos) {
        return blockToSectionCoord(net.minecraft.util.Mth.floor(pos));
    }

    public static int blockToSectionCoord(int block) {
        return block >> 4;
    }

    public static int blockToSectionCoord(double block) {
        return net.minecraft.util.Mth.floor(block) >> 4;
    }

    public static int sectionRelative(int block) {
        return block & 15;
    }

    public static int sectionToBlockCoord(int section) {
        return section << 4;
    }

    public static int sectionToBlockCoord(int section, int offset) {
        return sectionToBlockCoord(section) + offset;
    }

    public static int x(long packed) {
        return (int) (packed << 0 >> 42);
    }

    public static int y(long packed) {
        return (int) (packed << 44 >> 44);
    }

    public static int z(long packed) {
        return (int) (packed << 22 >> 42);
    }

    public static SectionPos of(int chunkX, int chunkY, int chunkZ) {
        return new SectionPos(chunkX, chunkY, chunkZ);
    }

    public static SectionPos of(net.minecraft.core.BlockPos pos) {
        return new SectionPos(blockToSectionCoord(pos.getX()), blockToSectionCoord(pos.getY()), blockToSectionCoord(pos.getZ()));
    }

    public int x() {
        return getX();
    }

    public int y() {
        return getY();
    }

    public int z() {
        return getZ();
    }

    /** Its least corner. */
    public net.minecraft.core.BlockPos origin() {
        return new net.minecraft.core.BlockPos(sectionToBlockCoord(getX()), sectionToBlockCoord(getY()), sectionToBlockCoord(getZ()));
    }

    public static SectionPos of(net.minecraft.world.level.ChunkPos chunkPos, int y) {
        return of(chunkPos.x, y, chunkPos.z);
    }

    @Override
    public SectionPos offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? this : of(x() + dx, y() + dy, z() + dz);
    }

    // ---- one as a number (the protocol's own form of it), and a block of one as a short one (compared: probe/PointsProbe)

    public static long asLong(int x, int y, int z) {
        return (x & 4194303L) << 42 | (z & 4194303L) << 20 | y & 1048575L;
    }

    public static long asLong(net.minecraft.core.BlockPos blockPos) {
        return asLong(blockToSectionCoord(blockPos.getX()), blockToSectionCoord(blockPos.getY()), blockToSectionCoord(blockPos.getZ()));
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }

    public static SectionPos of(long packed) {
        return of(x(packed), y(packed), z(packed));
    }

    public static SectionPos of(Position position) {
        return of(posToSectionCoord(position.x()), posToSectionCoord(position.y()), posToSectionCoord(position.z()));
    }

    public static long offset(long packed, Direction direction) {
        return offset(packed, direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }

    public static long offset(long packed, int dx, int dy, int dz) {
        return asLong(x(packed) + dx, y(packed) + dy, z(packed) + dz);
    }

    /** Of a block, its section. */
    public static long blockToSection(long levelPos) {
        return asLong(blockToSectionCoord(net.minecraft.core.BlockPos.getX(levelPos)), blockToSectionCoord(net.minecraft.core.BlockPos.getY(levelPos)), blockToSectionCoord(net.minecraft.core.BlockPos.getZ(levelPos)));
    }

    public static long getZeroNode(int x, int z) {
        return getZeroNode(asLong(x, 0, z));
    }

    public static long getZeroNode(long pos) {
        return pos & -1048576L;
    }

    public static short sectionRelativePos(net.minecraft.core.BlockPos pos) {
        return (short) (sectionRelative(pos.getX()) << 8 | sectionRelative(pos.getZ()) << 4 | sectionRelative(pos.getY()));
    }

    public static int sectionRelativeX(short x) {
        return x >>> 8 & 15;
    }

    public static int sectionRelativeY(short y) {
        return y & 15;
    }

    public static int sectionRelativeZ(short z) {
        return z >>> 4 & 15;
    }

    public int relativeToBlockX(short x) {
        return minBlockX() + sectionRelativeX(x);
    }

    public int relativeToBlockY(short y) {
        return minBlockY() + sectionRelativeY(y);
    }

    public int relativeToBlockZ(short z) {
        return minBlockZ() + sectionRelativeZ(z);
    }

    public net.minecraft.core.BlockPos relativeToBlockPos(short pos) {
        return new net.minecraft.core.BlockPos(relativeToBlockX(pos), relativeToBlockY(pos), relativeToBlockZ(pos));
    }

    public int minBlockX() {
        return sectionToBlockCoord(x());
    }

    public int maxBlockX() {
        return sectionToBlockCoord(x(), 15);
    }

    public int minBlockY() {
        return sectionToBlockCoord(y());
    }

    public int maxBlockY() {
        return sectionToBlockCoord(y(), 15);
    }

    public int minBlockZ() {
        return sectionToBlockCoord(z());
    }

    public int maxBlockZ() {
        return sectionToBlockCoord(z(), 15);
    }

    public net.minecraft.core.BlockPos center() {
        return origin().offset(8, 8, 8);
    }

    public net.minecraft.world.level.ChunkPos chunk() {
        return new net.minecraft.world.level.ChunkPos(x(), z());
    }
}
