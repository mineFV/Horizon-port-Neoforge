package net.minecraft.world.level.pathfinder;

import java.util.Arrays;

/** The stand-in for the game's BinaryHeap: the places still to look at, the cheapest first; those as cheap in the order of its swaps (after Horizon's path.rs; compared: probe/PathProbe). */
public class BinaryHeap {
    private Node[] heap = new Node[128];
    private int size;

    public BinaryHeap() {}

    public Node insert(Node point) {
        if (point.heapIdx >= 0) throw new IllegalStateException("OW KNOWS!");
        if (size == heap.length) heap = Arrays.copyOf(heap, size << 1);
        heap[size] = point;
        point.heapIdx = size;
        up(size++);
        return point;
    }

    public void clear() {
        size = 0;
    }

    public Node peek() {
        return heap[0];
    }

    public Node pop() {
        Node first = heap[0];
        heap[0] = heap[--size];
        heap[size] = null;
        if (size > 0) down(0);
        first.heapIdx = -1;
        return first;
    }

    public void remove(Node node) {
        heap[node.heapIdx] = heap[--size];
        heap[size] = null;
        if (size > node.heapIdx) {
            if (heap[node.heapIdx].f < node.f) up(node.heapIdx);
            else down(node.heapIdx);
        }
        node.heapIdx = -1;
    }

    public void changeCost(Node point, float cost) {
        float was = point.f;
        point.f = cost;
        if (cost < was) up(point.heapIdx);
        else down(point.heapIdx);
    }

    public int size() {
        return size;
    }

    private void up(int index) {
        Node node = heap[index];
        float cost = node.f;
        while (index > 0) {
            int parent = index - 1 >> 1;
            Node above = heap[parent];
            if (!(cost < above.f)) break;
            heap[index] = above;
            above.heapIdx = index;
            index = parent;
        }
        heap[index] = node;
        node.heapIdx = index;
    }

    private void down(int index) {
        Node node = heap[index];
        float cost = node.f;
        while (true) {
            int left = 1 + (index << 1), right = left + 1;
            if (left >= size) break;
            Node one = heap[left], two = right >= size ? null : heap[right];
            float first = one.f, second = two == null ? Float.POSITIVE_INFINITY : two.f;
            int to = first < second ? left : right;
            if (!(Math.min(first, second) < cost)) break;
            Node below = heap[to];
            heap[index] = below;
            below.heapIdx = index;
            index = to;
        }
        heap[index] = node;
        node.heapIdx = index;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public Node[] getHeap() {
        return Arrays.copyOf(heap, size);
    }
}
