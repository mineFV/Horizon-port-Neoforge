package net.minecraft.world.level.pathfinder;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;

/** The stand-in for the game's PathFinder: the search for a mob's way, after Horizon's mobs/path.rs (MIT; compared: probe/PathProbe). */
public class PathFinder {
    private final Node[] neighbors = new Node[32];
    private final int maxVisitedNodes;
    private final NodeEvaluator nodeEvaluator;
    private final BinaryHeap openSet = new BinaryHeap();

    public PathFinder(NodeEvaluator nodeEvaluator, int maxVisitedNodes) {
        this.nodeEvaluator = nodeEvaluator;
        this.maxVisitedNodes = maxVisitedNodes;
    }

    public Path findPath(PathNavigationRegion region, Mob mob, Set<BlockPos> targetPositions, float maxRange, int accuracy, float searchDepthMultiplier) {
        openSet.clear();
        nodeEvaluator.prepare(region, mob);
        Node start = nodeEvaluator.getStart();
        if (start == null) return null;
        Map<Target, BlockPos> targets = new LinkedHashMap<>();
        for (BlockPos pos : targetPositions) targets.putIfAbsent(nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()), pos);
        Path path = search(start, targets, maxRange, accuracy, searchDepthMultiplier);
        nodeEvaluator.done();
        return path;
    }

    private Path search(Node start, Map<Target, BlockPos> positions, float maxRange, int accuracy, float searchDepthMultiplier) {
        Set<Target> targets = positions.keySet();
        start.g = 0.0F;
        start.h = nearest(start, targets);
        start.f = start.h;
        openSet.clear();
        openSet.insert(start);
        int seen = 0, most = (int) (maxVisitedNodes * searchDepthMultiplier);
        Set<Target> reached = new HashSet<>();
        while (!openSet.isEmpty()) {
            if (++seen >= most) break;
            Node here = openSet.pop();
            here.closed = true;
            for (Target target : targets) {
                if (here.distanceManhattan(target) > accuracy) continue;
                target.setReached();
                reached.add(target);
            }
            if (!reached.isEmpty()) break;
            if (here.distanceTo(start) >= maxRange) continue;
            int around = nodeEvaluator.getNeighbors(neighbors, here);
            for (int i = 0; i < around; i++) {
                Node next = neighbors[i];
                float far = distance(here, next);
                next.walkedDistance = here.walkedDistance + far;
                float cost = here.g + far + next.costMalus;
                if (!(next.walkedDistance < maxRange) || next.inOpenSet() && !(cost < next.g)) continue;
                next.cameFrom = here;
                next.g = cost;
                next.h = nearest(next, targets) * 1.5F;
                if (next.inOpenSet()) {
                    openSet.changeCost(next, next.g + next.h);
                } else {
                    next.f = next.g + next.h;
                    openSet.insert(next);
                }
            }
        }
        java.util.stream.Stream<Path> ways = !reached.isEmpty()
                ? reached.stream().map(t -> new Path(Path.back(t.getBestNode()), positions.get(t), true)).sorted(Comparator.comparingInt(Path::getNodeCount))
                : targets.stream().map(t -> new Path(Path.back(t.getBestNode()), positions.get(t), false)).sorted(Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount));
        return ways.findFirst().orElse(null);
    }

    protected float distance(Node first, Node second) {
        return first.distanceTo(second);
    }

    /** How far the nearest of them is; each is told of it. */
    private float nearest(Node node, Set<Target> targets) {
        float nearest = Float.MAX_VALUE;
        for (Target target : targets) {
            float far = node.distanceTo(target);
            target.updateBest(far, node);
            nearest = Math.min(far, nearest);
        }
        return nearest;
    }
}
