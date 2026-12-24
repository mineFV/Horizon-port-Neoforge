package net.minecraft.world.level.block.entity;

import java.util.ArrayList;
import java.util.List;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.sync.ISyncableData;
import net.minecraft.world.entity.player.Inventory;

/**
 * This tool's glue for Mekanism, not the game's: what one of its machines' menus tells its client that is no object of the server's: the frequencies
 * a player chooses among (TileComponentFrequency.track) and how much of its item a QIO redstone adapter finds stored (TileEntityQIORedstoneAdapter's clientStoredCount), the two
 * whose setter writes elsewhere than their getter reads (each Syncable's pair read with javap in 10.7.19). The rest is the machine's own fields, which its client has here.
 */
public final class HorizonTracked extends MekanismContainer {
    private final List<ISyncableData> kept = new ArrayList<>();
    private final boolean longs;

    HorizonTracked(Inventory inventory, boolean longs) {
        super(mekanism.common.registries.MekanismContainerTypes.QIO_FREQUENCY_SELECT_TILE, -1, inventory);
        this.longs = longs;
    }

    @Override
    public void track(ISyncableData data) {
        if (!(data instanceof mekanism.common.inventory.container.sync.list.SyncableFrequencyList<?>) && !(longs && data instanceof mekanism.common.inventory.container.sync.SyncableLong)) return;
        kept.add(data);
        super.track(data);
    }

    /** No one opens it. */
    @Override
    public boolean stillValid(net.minecraft.world.entity.player.Player player) {
        return true;
    }

    @Override
    public boolean canPlayerAccess(net.minecraft.world.entity.player.Player player) {
        return true;
    }

    /** Those that changed since they were last told, written where a client keeps them. */
    void told(net.minecraft.core.RegistryAccess access) {
        for (int i = 0; i < kept.size(); i++) {
            ISyncableData.DirtyType dirty = kept.get(i).isDirty();
            if (dirty != ISyncableData.DirtyType.CLEAN) kept.get(i).getPropertyData(access, (short) i, dirty).handleWindowProperty(this);
        }
    }
}
