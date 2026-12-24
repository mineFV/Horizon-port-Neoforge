package mekanism.common.inventory.container.tile;

/** Mekanism's (MIT): a machine's menu. Signatures only (apis/README.md). */
public abstract class MekanismTileContainer<TILE extends mekanism.common.tile.base.TileEntityMekanism> extends mekanism.common.inventory.container.MekanismContainer {
    private MekanismTileContainer() {
        super(null, 0, null);
    }

    public TILE getTileEntity() {
        throw new UnsupportedOperationException();
    }
}
