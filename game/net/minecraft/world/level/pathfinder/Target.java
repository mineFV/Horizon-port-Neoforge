package net.minecraft.world.level.pathfinder;

/** The stand-in for the game's Target: where a mob would go, and the nearest place to it that its search has seen. */
public class Target extends Node {
    private float bestHeuristic = Float.MAX_VALUE;
    private Node bestNode;
    private boolean reached;

    public Target(Node node) {
        super(node.x, node.y, node.z);
    }

    public Target(int x, int y, int z) {
        super(x, y, z);
    }

    public void updateBest(float heuristic, Node node) {
        if (heuristic >= bestHeuristic) return;
        bestHeuristic = heuristic;
        bestNode = node;
    }

    public Node getBestNode() {
        return bestNode;
    }

    public void setReached() {
        reached = true;
    }

    public boolean isReached() {
        return reached;
    }

    public static Target createFromStream(net.minecraft.network.FriendlyByteBuf buffer) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.pathfinder.Target.createFromStream");
    }
}
