package net.neoforged.neoforge.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.RenderType;

/** The stand-in for NeoForge's ChunkRenderTypeSet: some of the ways a chunk's blocks are drawn, in the game's order of them. */
public class ChunkRenderTypeSet implements Iterable<RenderType> {
    private static final ChunkRenderTypeSet NONE = new None(), ALL = new All();

    private final int bits;

    private ChunkRenderTypeSet(int bits) {
        this.bits = bits;
    }

    private static List<RenderType> layers() {
        return RenderType.chunkBufferLayers();
    }

    private static ChunkRenderTypeSet of(int bits) {
        return bits == 0 ? NONE : bits == (1 << layers().size()) - 1 ? ALL : new ChunkRenderTypeSet(bits);
    }

    public static ChunkRenderTypeSet none() {
        return NONE;
    }

    public static ChunkRenderTypeSet all() {
        return ALL;
    }

    public static ChunkRenderTypeSet of(RenderType... renderTypes) {
        return of(List.of(renderTypes));
    }

    public static ChunkRenderTypeSet of(Collection<RenderType> renderTypes) {
        int bits = 0;
        for (RenderType type : renderTypes) {
            int at = type.getChunkLayerId();
            if (at < 0) throw new IllegalArgumentException("Attempted to create chunk render type set with a non-chunk render type: " + type);
            bits |= 1 << at;
        }
        return of(bits);
    }

    public static ChunkRenderTypeSet union(ChunkRenderTypeSet... sets) {
        return union(List.of(sets));
    }

    public static ChunkRenderTypeSet union(Collection<ChunkRenderTypeSet> sets) {
        return union((Iterable<ChunkRenderTypeSet>) sets);
    }

    public static ChunkRenderTypeSet union(Iterable<ChunkRenderTypeSet> sets) {
        int bits = 0;
        for (ChunkRenderTypeSet set : sets) bits |= set.all0();
        return of(bits);
    }

    public static ChunkRenderTypeSet intersection(ChunkRenderTypeSet... sets) {
        return intersection(List.of(sets));
    }

    public static ChunkRenderTypeSet intersection(Collection<ChunkRenderTypeSet> sets) {
        return intersection((Iterable<ChunkRenderTypeSet>) sets);
    }

    public static ChunkRenderTypeSet intersection(Iterable<ChunkRenderTypeSet> sets) {
        int bits = -1;
        for (ChunkRenderTypeSet set : sets) bits &= set.all0();
        return of(bits & (1 << layers().size()) - 1);
    }

    int all0() {
        return bits;
    }

    public boolean isEmpty() {
        return all0() == 0;
    }

    public boolean contains(RenderType renderType) {
        int at = renderType.getChunkLayerId();
        return at >= 0 && (all0() & 1 << at) != 0;
    }

    @Override
    public Iterator<RenderType> iterator() {
        return asList().iterator();
    }

    public List<RenderType> asList() {
        List<RenderType> out = new ArrayList<>();
        for (RenderType type : layers()) if (contains(type)) out.add(type);
        return Collections.unmodifiableList(out);
    }

    private static final class None extends ChunkRenderTypeSet {
        private None() {
            super(0);
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(RenderType renderType) {
            return false;
        }

        @Override
        public Iterator<RenderType> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public List<RenderType> asList() {
            return List.of();
        }
    }

    private static final class All extends ChunkRenderTypeSet {
        private All() {
            super(0);
        }

        @Override
        int all0() {
            return (1 << layers().size()) - 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(RenderType renderType) {
            return renderType.getChunkLayerId() >= 0;
        }

        @Override
        public Iterator<RenderType> iterator() {
            return layers().iterator();
        }

        @Override
        public List<RenderType> asList() {
            return layers();
        }
    }
}
