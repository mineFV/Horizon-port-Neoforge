package net.minecraft.world.entity.ai.village.poi;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;

/** Not the game's: the states of a place of interest, which can't be changed and are the same as no other's (observed: NeoForge's PoiStateSet). */
final class HorizonPoiStates extends AbstractSet<BlockState> {
    private final Set<BlockState> of;

    HorizonPoiStates(Set<BlockState> of) {
        this.of = of;
    }

    @Override
    public Iterator<BlockState> iterator() {
        return of.iterator();
    }

    @Override
    public int size() {
        return of.size();
    }

    @Override
    public boolean contains(Object o) {
        return of.contains(o);
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}
