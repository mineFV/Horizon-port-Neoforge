package net.minecraft.world.entity.ai.village.poi;

import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's PoiType: a kind of place villagers look for, by the states it is of (observed: LoadingProbe). Who looks for one is Horizon's. */
public record PoiType(Set<BlockState> matchingStates, int maxTickets, int validRange) {
    public static final Predicate<Holder<PoiType>> NONE = type -> false;

    public PoiType {
        matchingStates = new HorizonPoiStates(Set.copyOf(matchingStates));
    }

    public boolean is(BlockState state) {
        return matchingStates.contains(state);
    }
}
