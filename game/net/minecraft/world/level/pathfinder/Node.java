package net.minecraft.world.level.pathfinder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's Node: a place on a mob's way, and what it costs to be there (observed: essais' explore Paths; compared: probe/PathProbe). */
public class Node {
    public final int x;
    public final int y;
    public final int z;
    private final int hash;
    public int heapIdx = -1;
    public float g;
    public float h;
    public float f;
    public Node cameFrom;
    public boolean closed;
    public float walkedDistance;
    public float costMalus;
    public PathType type = PathType.BLOCKED;

    public Node(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.hash = createHash(x, y, z);
    }

    public Node cloneAndMove(int x, int y, int z) {
        Node there = new Node(x, y, z);
        there.heapIdx = heapIdx;
        there.g = g;
        there.h = h;
        there.f = f;
        there.cameFrom = cameFrom;
        there.closed = closed;
        there.walkedDistance = walkedDistance;
        there.costMalus = costMalus;
        there.type = type;
        return there;
    }

    /** Eight bits of its height, fifteen of its x, eight of its z, and whether each of those two is below zero (each bit observed). */
    public static int createHash(int x, int y, int z) {
        return y & 255 | (x & 32767) << 8 | (z & 255) << 24 | (x < 0 ? Integer.MIN_VALUE : 0) | (z < 0 ? 32768 : 0);
    }

    private static float far(float dx, float dy, float dz) {
        return Mth.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public float distanceTo(Node other) {
        return far(other.x - x, other.y - y, other.z - z);
    }

    public float distanceToXZ(Node other) {
        return far(other.x - x, 0.0F, other.z - z);
    }

    public float distanceTo(BlockPos pos) {
        return far(pos.getX() - x, pos.getY() - y, pos.getZ() - z);
    }

    public float distanceToSqr(Node other) {
        return squared(other.x - x, other.y - y, other.z - z);
    }

    public float distanceToSqr(BlockPos pos) {
        return squared(pos.getX() - x, pos.getY() - y, pos.getZ() - z);
    }

    private static float squared(float dx, float dy, float dz) {
        return dx * dx + dy * dy + dz * dz;
    }

    public float distanceManhattan(Node other) {
        return Math.abs(other.x - x) + Math.abs(other.y - y) + Math.abs(other.z - z);
    }

    public float distanceManhattan(BlockPos pos) {
        return Math.abs(pos.getX() - x) + Math.abs(pos.getY() - y) + Math.abs(pos.getZ() - z);
    }

    public BlockPos asBlockPos() {
        return new BlockPos(x, y, z);
    }

    public Vec3 asVec3() {
        return new Vec3(x, y, z);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Node node && hash == node.hash && x == node.x && y == node.y && z == node.z;
    }

    @Override
    public int hashCode() {
        return hash;
    }

    public boolean inOpenSet() {
        return heapIdx >= 0;
    }

    @Override
    public String toString() {
        return "Node{x=" + x + ", y=" + y + ", z=" + z + "}";
    }

    public void writeToStream(net.minecraft.network.FriendlyByteBuf buffer) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.pathfinder.Node.writeToStream");
    }

    public static Node createFromStream(net.minecraft.network.FriendlyByteBuf buffer) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.pathfinder.Node.createFromStream");
    }
}
