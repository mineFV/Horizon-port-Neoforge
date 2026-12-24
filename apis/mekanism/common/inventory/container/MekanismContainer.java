package mekanism.common.inventory.container;

/** Mekanism's (MIT): its menus' own class. Signatures only (apis/README.md). */
public abstract class MekanismContainer extends net.minecraft.world.inventory.AbstractContainerMenu {
    protected MekanismContainer(mekanism.common.registration.impl.ContainerTypeRegistryObject<?> type, int id, net.minecraft.world.entity.player.Inventory inv) {
        super(null, id);
    }

    public void track(mekanism.common.inventory.container.sync.ISyncableData data) {
        throw new UnsupportedOperationException();
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slot) {
        throw new UnsupportedOperationException();
    }

    public abstract boolean canPlayerAccess(net.minecraft.world.entity.player.Player player);
}
