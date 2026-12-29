package net.minecraft.world.entity.ai.village.poi;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;

/** The stand-in for the game's PoiRecord: a point of interest, and how many more may have a place there (compared: probe/PointsProbe). */
public class PoiRecord {
    private final BlockPos pos;
    private final Holder<PoiType> poiType;
    private final Runnable setDirty;
    private int freeTickets;

    public PoiRecord(BlockPos pos, Holder<PoiType> poiType, Runnable setDirty) {
        this.pos = pos.immutable();
        this.poiType = poiType;
        this.freeTickets = poiType.value().maxTickets();
        this.setDirty = setDirty;
    }

    @Deprecated
    public int getFreeTickets() {
        return freeTickets;
    }

    protected boolean acquireTicket() {
        if (freeTickets <= 0) return false;
        freeTickets--;
        setDirty.run();
        return true;
    }

    protected boolean releaseTicket() {
        if (freeTickets >= poiType.value().maxTickets()) return false;
        freeTickets++;
        setDirty.run();
        return true;
    }

    public boolean hasSpace() {
        return freeTickets > 0;
    }

    public boolean isOccupied() {
        return freeTickets != poiType.value().maxTickets();
    }

    public BlockPos getPos() {
        return pos;
    }

    public Holder<PoiType> getPoiType() {
        return poiType;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other != null && getClass() == other.getClass() && java.util.Objects.equals(pos, ((PoiRecord) other).pos);
    }

    @Override
    public int hashCode() {
        return pos.hashCode();
    }
}
