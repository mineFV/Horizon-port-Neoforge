package net.minecraft.world.level.pathfinder;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's Path: the places a mob goes by, one after the other (observed: essais' explore Paths; compared: probe/PathProbe). */
public class Path {
    private final List<Node> nodes;
    private int nextNodeIndex;
    private final BlockPos target;
    private final float distToTarget;
    private final boolean reached;

    public Path(List<Node> nodes, BlockPos target, boolean reached) {
        this.nodes = nodes;
        this.target = target;
        this.distToTarget = nodes.isEmpty() ? Float.MAX_VALUE : nodes.get(nodes.size() - 1).distanceManhattan(target);
        this.reached = reached;
    }

    public void advance() {
        nextNodeIndex++;
    }

    public boolean notStarted() {
        return nextNodeIndex <= 0;
    }

    public boolean isDone() {
        return nextNodeIndex >= nodes.size();
    }

    public Node getEndNode() {
        return nodes.isEmpty() ? null : nodes.get(nodes.size() - 1);
    }

    public Node getNode(int index) {
        return nodes.get(index);
    }

    public void truncateNodes(int length) {
        if (nodes.size() > length) nodes.subList(length, nodes.size()).clear();
    }

    public void replaceNode(int index, Node point) {
        nodes.set(index, point);
    }

    public int getNodeCount() {
        return nodes.size();
    }

    public int getNextNodeIndex() {
        return nextNodeIndex;
    }

    public void setNextNodeIndex(int currentPathIndex) {
        nextNodeIndex = currentPathIndex;
    }

    /** The middle of the blocks a mob so wide stands over there. */
    public Vec3 getEntityPosAtNode(Entity entity, int index) {
        Node node = nodes.get(index);
        double half = (int) (entity.getBbWidth() + 1.0F) * 0.5;
        return new Vec3(node.x + half, node.y, node.z + half);
    }

    public BlockPos getNodePos(int index) {
        return nodes.get(index).asBlockPos();
    }

    public Vec3 getNextEntityPos(Entity entity) {
        return getEntityPosAtNode(entity, nextNodeIndex);
    }

    public BlockPos getNextNodePos() {
        return nodes.get(nextNodeIndex).asBlockPos();
    }

    public Node getNextNode() {
        return nodes.get(nextNodeIndex);
    }

    public Node getPreviousNode() {
        return nextNodeIndex > 0 ? nodes.get(nextNodeIndex - 1) : null;
    }

    public boolean sameAs(Path other) {
        if (other == null || other.nodes.size() != nodes.size()) return false;
        for (int i = 0; i < nodes.size(); i++) {
            Node one = nodes.get(i), two = other.nodes.get(i);
            if (one.x != two.x || one.y != two.y || one.z != two.z) return false;
        }
        return true;
    }

    public boolean canReach() {
        return reached;
    }

    @Override
    public String toString() {
        return "Path(length=" + nodes.size() + ")";
    }

    public BlockPos getTarget() {
        return target;
    }

    public float getDistToTarget() {
        return distToTarget;
    }

    /** The same places in the same list, as far on it. */
    public Path copy() {
        Path path = new Path(nodes, target, reached);
        path.nextNodeIndex = nextNodeIndex;
        return path;
    }

    public void writeToStream(net.minecraft.network.FriendlyByteBuf buffer) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.pathfinder.Path.writeToStream");
    }

    public static Path createFromStream(net.minecraft.network.FriendlyByteBuf buffer) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.pathfinder.Path.createFromStream");
    }

    /** Not the game's: a copy with a list of its own, as the finder gives one (its list is a mob's to cut). */
    static List<Node> back(Node end) {
        List<Node> way = new ArrayList<>();
        for (Node n = end; n != null; n = n.cameFrom) way.add(n);
        java.util.Collections.reverse(way);
        return way;
    }
}
