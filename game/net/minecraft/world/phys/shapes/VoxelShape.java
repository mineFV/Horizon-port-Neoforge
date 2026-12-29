package net.minecraft.world.phys.shapes;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * The stand-in for the game's VoxelShape: a grid of cells over exact coordinates, each full or not, its class the
 * game's (CubeVoxelShape over a cube's grid, ArrayVoxelShape else). After Horizon's horizon_core::geometry::shape
 * (MIT, tested against vanilla there): its grid, discrete bounds, joins (Shapes), optimize and the greedy boxes
 * forAllBoxes and toAabbs give, a line through it, a face of it. Observed in a server (`standins`, probe/ShapeProbe.java). Not here
 * (it refuses), the edges, collide, singleEncompassing, getCoords.
 */
public abstract class VoxelShape {
    /** The boundaries along each axis: a grid of (length - 1) cells. */
    final double[][] coords;
    final int[] sizes;
    /** The full cells, by (x * ny + y) * nz + z. */
    final long[] cells;
    /** The axes whose boundaries are a cube's, i / size (a merge of two keeps that). */
    final boolean[] cubeAxes;
    final int[] discreteMin;
    final int[] discreteMax;
    /** No cell of it is full. */
    private final boolean empty;
    /** The greedy boxes: minX, minY, minZ, maxX, maxY, maxZ each; found once they are asked for (many shapes are only joined). */
    private double[][] boxes;

    VoxelShape(double[][] coords, long[] cells, boolean[] cubeAxes, int[] discreteMin, int[] discreteMax, boolean empty) {
        this.coords = coords;
        this.sizes = new int[] {coords[0].length - 1, coords[1].length - 1, coords[2].length - 1};
        this.cells = cells;
        this.cubeAxes = cubeAxes;
        this.discreteMin = discreteMin;
        this.discreteMax = discreteMax;
        this.empty = empty;
    }

    /** A grid's shape, its cells full or not as told, by (x * ny + y) * nz + z. */
    static VoxelShape build(double[][] coords, boolean[] occupied, boolean cube, boolean[] cubeAxes) {
        int nx = coords[0].length - 1, ny = coords[1].length - 1, nz = coords[2].length - 1;
        checkSize(nx, ny, nz);
        long[] cells = new long[(occupied.length + 63) / 64];
        int minX = nx, minY = ny, minZ = nz, maxX = 0, maxY = 0, maxZ = 0;
        for (int i = 0; i < occupied.length; i++) {
            if (!occupied[i]) continue;
            cells[i >> 6] |= 1L << (i & 63);
            int x = i / (ny * nz), y = i / nz % ny, z = i % nz;
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x + 1);
            maxY = Math.max(maxY, y + 1);
            maxZ = Math.max(maxZ, z + 1);
        }
        return make(coords, cells, cube, cubeAxes, new int[] {minX, minY, minZ}, new int[] {maxX, maxY, maxZ}, maxX == 0);
    }

    static void checkSize(int nx, int ny, int nz) {
        if ((long) nx * ny * nz > 1 << 20) throw new UnsupportedOperationException("a voxel shape of more than 2^20 cells isn't modelled (horizon-port-neoforge)");
    }

    static VoxelShape make(double[][] coords, long[] cells, boolean cube, boolean[] cubeAxes, int[] min, int[] max, boolean empty) {
        return cube ? new CubeVoxelShape(coords, cells, cubeAxes, min, max, empty) : new ArrayVoxelShape(coords, cells, cubeAxes, min, max, empty);
    }

    /** A cube's grid of these sizes: boundaries i / size. */
    static VoxelShape cube(int[] sizes, boolean[] occupied) {
        double[][] coords = new double[3][];
        for (int a = 0; a < 3; a++) {
            coords[a] = new double[sizes[a] + 1];
            for (int i = 0; i <= sizes[a]; i++) coords[a][i] = (double) i / (double) sizes[a];
        }
        return build(coords, occupied, true, new boolean[] {true, true, true});
    }

    /** The same shape with these discrete bounds (a cube's box keeps those it was made of). */
    VoxelShape withDiscreteBounds(int[] min, int[] max) {
        return make(coords, cells, this instanceof CubeVoxelShape, cubeAxes, min, max, empty);
    }

    static boolean full(long[] cells, int i) {
        return (cells[i >> 6] & (1L << (i & 63))) != 0;
    }

    /** Where this row of cells (along z) starts among them, or -1 when the grid has none there. */
    int row(int x, int y) {
        return x < 0 || y < 0 || x >= sizes[0] || y >= sizes[1] ? -1 : (x * sizes[1] + y) * sizes[2];
    }

    double[][] boxes() {
        double[][] found = boxes;
        if (found == null) boxes = found = decompose(coords, cells, sizes[0], sizes[1], sizes[2]);
        return found;
    }

    /** The full cells as boxes: by y, then x, a run along z, widened along x, then along y. */
    private static double[][] decompose(double[][] coords, long[] cells, int nx, int ny, int nz) {
        long[] remaining = cells.clone();
        java.util.ArrayList<double[]> out = new java.util.ArrayList<>();
        for (int y = 0; y < ny; y++) {
            for (int x = 0; x < nx; x++) {
                int run = -1;
                for (int z = 0; z <= nz; z++) {
                    if (z < nz && full(remaining, (x * ny + y) * nz + z)) {
                        if (run < 0) run = z;
                        continue;
                    }
                    if (run < 0) continue;
                    int zStart = run;
                    run = -1;
                    clear(remaining, ny, nz, x, y, zStart, z);
                    int xEnd = x + 1;
                    while (xEnd < nx && strip(remaining, ny, nz, xEnd, y, zStart, z)) {
                        clear(remaining, ny, nz, xEnd, y, zStart, z);
                        xEnd++;
                    }
                    int yEnd = y + 1;
                    while (yEnd < ny) {
                        boolean all = true;
                        for (int u = x; u < xEnd && all; u++) all = strip(remaining, ny, nz, u, yEnd, zStart, z);
                        if (!all) break;
                        for (int u = x; u < xEnd; u++) clear(remaining, ny, nz, u, yEnd, zStart, z);
                        yEnd++;
                    }
                    out.add(new double[] {coords[0][x], coords[1][y], coords[2][zStart], coords[0][xEnd], coords[1][yEnd], coords[2][z]});
                }
            }
        }
        return out.toArray(new double[0][]);
    }

    private static boolean strip(long[] cells, int ny, int nz, int x, int y, int min, int max) {
        for (int z = min; z < max; z++) if (!full(cells, (x * ny + y) * nz + z)) return false;
        return true;
    }

    private static void clear(long[] cells, int ny, int nz, int x, int y, int min, int max) {
        for (int z = min; z < max; z++) {
            int i = (x * ny + y) * nz + z;
            cells[i >> 6] &= ~(1L << (i & 63));
        }
    }

    public double min(Direction.Axis axis) {
        int a = axis.ordinal();
        int index = discreteMin[a];
        return index >= sizes[a] ? 1.0 / 0.0 : coords[a][index];
    }

    public double max(Direction.Axis axis) {
        int a = axis.ordinal();
        int index = discreteMax[a];
        return index <= 0 ? -1.0 / 0.0 : coords[a][index];
    }

    public AABB bounds() {
        if (isEmpty()) throw new UnsupportedOperationException("No bounds for empty shape.");
        return new AABB(min(Direction.Axis.X), min(Direction.Axis.Y), min(Direction.Axis.Z), max(Direction.Axis.X), max(Direction.Axis.Y), max(Direction.Axis.Z));
    }

    public boolean isEmpty() {
        return empty;
    }

    /** Moved: an array shape over the moved boundaries, even for no offset; the empty shape stays itself. */
    public VoxelShape move(double x, double y, double z) {
        if (isEmpty()) return Shapes.empty();
        double[] offset = {x, y, z};
        double[][] moved = new double[3][];
        for (int a = 0; a < 3; a++) {
            moved[a] = coords[a].clone();
            for (int i = 0; i < moved[a].length; i++) moved[a][i] += offset[a];
        }
        return new ArrayVoxelShape(moved, cells, new boolean[3], discreteMin, discreteMax, false);
    }

    /** Its boxes joined one by one, from nothing, each made a shape (Shapes.create). */
    public VoxelShape optimize() {
        VoxelShape result = Shapes.empty();
        for (double[] b : boxes()) result = Shapes.joinUnoptimized(result, Shapes.create(b[0], b[1], b[2], b[3], b[4], b[5]), BooleanOp.OR);
        return result;
    }

    public void forAllBoxes(Shapes.DoubleLineConsumer action) {
        for (double[] b : boxes()) action.consume(b[0], b[1], b[2], b[3], b[4], b[5]);
    }

    /**
     * The edges of what is full, those in one line as one: along z, then y, then x, each from its lower end (after Horizon's own, MIT: crates/horizon-core/src/geometry/shape.rs, edges; observed: essais'
     * explore Outline).
     */
    public void forAllEdges(Shapes.DoubleLineConsumer action) {
        for (int axis = 2; axis >= 0; axis--) {
            int a = (axis + 1) % 3, b = (axis + 2) % 3;
            for (int u = 0; u <= sizes[a]; u++) {
                for (int v = 0; v <= sizes[b]; v++) {
                    int start = -1;
                    for (int t = 0; t <= sizes[axis]; t++) {
                        int count = 0, odd = 0;
                        for (int i = 0; i < 4; i++) {
                            int[] p = new int[3];
                            p[axis] = t;
                            p[a] = u + (i >> 1) - 1;
                            p[b] = v + (i & 1) - 1;
                            int row = row(p[0], p[1]);
                            if (row < 0 || p[2] < 0 || p[2] >= sizes[2] || !full(cells, row + p[2])) continue;
                            count++;
                            odd ^= i >> 1 ^ i & 1;
                        }
                        if (count == 1 || count == 3 || count == 2 && odd == 0) {
                            if (start < 0) start = t;
                        } else if (start >= 0) {
                            double[] from = new double[3];
                            from[axis] = coords[axis][start];
                            from[a] = coords[a][u];
                            from[b] = coords[b][v];
                            double[] to = from.clone();
                            to[axis] = coords[axis][t];
                            action.consume(from[0], from[1], from[2], to[0], to[1], to[2]);
                            start = -1;
                        }
                    }
                }
            }
        }
    }

    public java.util.List<AABB> toAabbs() {
        java.util.List<AABB> list = new java.util.ArrayList<>();
        forAllBoxes((x1, y1, z1, x2, y2, z2) -> list.add(new AABB(x1, y1, z1, x2, y2, z2)));
        return list;
    }

    /** The nearest place in it (Horizon's geometry/shape.rs, `closest_point`). */
    public java.util.Optional<net.minecraft.world.phys.Vec3> closestPointTo(net.minecraft.world.phys.Vec3 point) {
        net.minecraft.world.phys.Vec3 nearest = null;
        for (AABB box : toAabbs()) {
            net.minecraft.world.phys.Vec3 there = new net.minecraft.world.phys.Vec3(net.minecraft.util.Mth.clamp(point.x(), box.minX, box.maxX), net.minecraft.util.Mth.clamp(point.y(), box.minY, box.maxY),
                    net.minecraft.util.Mth.clamp(point.z(), box.minZ, box.maxZ));
            if (nearest == null || point.distanceToSqr(there) < point.distanceToSqr(nearest)) nearest = there;
        }
        return java.util.Optional.ofNullable(nearest);
    }

    /**
     * Of the face that way: the cells a hair within the block there, as deep as the block (Horizon's shape/face.rs, MIT; observed:
     * VirtualsProbe). One that doesn't reach there is empty, though the game reads its bits before the first or past the row all the
     * same: so do its boxes here (SliceShape).
     */
    public VoxelShape getFaceShape(Direction direction) {
        int a = direction.getAxis().ordinal();
        if (isEmpty() || whole(coords[a])) return this;
        int index = findIndex(direction.getAxis(), direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 0.9999999 : 1.0E-7);
        int[] min = new int[3], max = new int[3];
        boolean none = false;
        for (int i = 0; i < 3; i++) {
            int start = i == a ? index : 0, end = i == a ? index + 1 : sizes[i];
            min[i] = Math.clamp(discreteMin[i], start, end) - start;
            max[i] = Math.clamp(discreteMax[i], start, end) - start;
            none |= min[i] >= max[i];
        }
        double[][] over = {coords[0], coords[1], coords[2]};
        over[a] = new double[] {0.0, 1.0};
        int nx = over[0].length - 1, ny = over[1].length - 1, nz = over[2].length - 1, all = sizes[0] * sizes[1] * sizes[2], before = 0;
        long[] face = new long[(nx * ny * nz + 63) / 64];
        for (int x = 0; x < nx; x++) for (int y = 0; y < ny; y++) for (int z = 0; z < nz; z++) {
            int[] at = {x, y, z};
            at[a] = index;
            int from = (at[0] * sizes[1] + at[1]) * sizes[2] + at[2], to = (x * ny + y) * nz + z;
            if (from < 0) before = Math.min(before, from);
            else if (from < all && (cells[from >> 6] >> (from & 63) & 1L) != 0) face[to >> 6] |= 1L << (to & 63);
        }
        boolean[] cubes = cubeAxes.clone();
        cubes[a] = true;
        return new SliceShape(over, face, cubes, min, max, none, before);
    }

    /** From one side of the block to the other in one. */
    private static boolean whole(double[] boundaries) {
        return boundaries.length == 2 && Math.abs(boundaries[0]) <= 1.0E-7 && Math.abs(boundaries[1] - 1.0) <= 1.0E-7;
    }

    /** The cell along an axis a coordinate is in: -1 before the first, their number past the last. */
    protected int findIndex(Direction.Axis axis, double position) {
        int i = axis.ordinal();
        int start = 0, end = coords[i].length;
        while (start < end) {
            int middle = (start + end) / 2;
            if (position < coords[i][middle]) end = middle;
            else start = middle + 1;
        }
        return start - 1;
    }

    /**
     * Where a line first meets it, it being at that position; null when it doesn't. One that starts in it (a thousandth of its length on)
     * meets it there, on the face it comes from.
     */
    public net.minecraft.world.phys.BlockHitResult clip(net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to, net.minecraft.core.BlockPos pos) {
        if (isEmpty()) return null;
        net.minecraft.world.phys.Vec3 along = to.subtract(from);
        if (along.lengthSqr() < 1.0E-7) return null;
        net.minecraft.world.phys.Vec3 on = from.add(along.scale(0.001));
        int x = findIndex(Direction.Axis.X, on.x() - pos.getX()), y = findIndex(Direction.Axis.Y, on.y() - pos.getY()), z = findIndex(Direction.Axis.Z, on.z() - pos.getZ());
        if (x >= 0 && y >= 0 && z >= 0 && x < sizes[0] && y < sizes[1] && z < sizes[2] && full(cells, (x * sizes[1] + y) * sizes[2] + z)) {
            return new net.minecraft.world.phys.BlockHitResult(on, Direction.getNearest((float) along.x(), (float) along.y(), (float) along.z()).getOpposite(), pos, true);
        }
        return AABB.clip(toAabbs(), from, to, pos);
    }

    /** How far that box may go along an axis before it meets it, no further than asked: after Horizon's horizon_core::geometry::shape (MIT; compared: probe/MoveProbe). */
    public double collide(Direction.Axis movementAxis, AABB collisionBox, double desiredOffset) {
        if (isEmpty()) return desiredOffset;
        if (Math.abs(desiredOffset) < 1.0E-7) return 0.0;
        Direction.Axis[] all = Direction.Axis.values();
        int along = movementAxis.ordinal(), p = (along + 1) % 3, q = (along + 2) % 3;
        int pStart = Math.max(0, findIndex(all[p], collisionBox.min(all[p]) + 1.0E-7)), pEnd = Math.min(sizes[p], findIndex(all[p], collisionBox.max(all[p]) - 1.0E-7) + 1);
        int qStart = Math.max(0, findIndex(all[q], collisionBox.min(all[q]) + 1.0E-7)), qEnd = Math.min(sizes[q], findIndex(all[q], collisionBox.max(all[q]) - 1.0E-7) + 1);
        if (desiredOffset > 0.0) {
            double edge = collisionBox.max(movementAxis);
            for (int layer = findIndex(movementAxis, edge - 1.0E-7) + 1; layer < sizes[along]; layer++) {
                if (!layered(along, layer, p, pStart, pEnd, q, qStart, qEnd)) continue;
                double far = coords[along][layer] - edge;
                return far >= -1.0E-7 ? Math.min(desiredOffset, far) : desiredOffset;
            }
        } else {
            double edge = collisionBox.min(movementAxis);
            for (int layer = findIndex(movementAxis, edge + 1.0E-7) - 1; layer >= 0; layer--) {
                if (!layered(along, layer, p, pStart, pEnd, q, qStart, qEnd)) continue;
                double far = coords[along][layer + 1] - edge;
                return far <= 1.0E-7 ? Math.max(desiredOffset, far) : desiredOffset;
            }
        }
        return desiredOffset;
    }

    private boolean layered(int along, int layer, int p, int pStart, int pEnd, int q, int qStart, int qEnd) {
        if (layer >= sizes[along]) return false;
        int[] at = new int[3];
        at[along] = layer;
        for (at[p] = pStart; at[p] < pEnd; at[p]++) for (at[q] = qStart; at[q] < qEnd; at[q]++) if (full(cells, (at[0] * sizes[1] + at[1]) * sizes[2] + at[2])) return true;
        return false;
    }

    /** Observed: "EMPTY", or its bounds. */
    @Override
    public String toString() {
        return isEmpty() ? "EMPTY" : "VoxelShape[" + bounds() + "]";
    }

    /** Where its cells begin and end along an axis. */
    protected it.unimi.dsi.fastutil.doubles.DoubleList getCoords(Direction.Axis axis) {
        double[] all = coords[axis.ordinal()];
        it.unimi.dsi.fastutil.doubles.DoubleArrayList list = new it.unimi.dsi.fastutil.doubles.DoubleArrayList(all.length);
        for (double one : all) list.add(one);
        return list;
    }

    /** Not the game's: the heights its cells begin and end at. */
    public double[] horizonHeights() {
        return coords[1];
    }
}
