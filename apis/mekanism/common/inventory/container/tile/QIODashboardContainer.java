package mekanism.common.inventory.container.tile;

/** Mekanism's (MIT): a QIO dashboard's menu. Signatures only (apis/README.md). */
public abstract class QIODashboardContainer extends mekanism.common.inventory.container.QIOItemViewerContainer {
    private QIODashboardContainer() {
        super();
    }

    public mekanism.common.tile.qio.TileEntityQIODashboard getTileEntity() {
        throw new UnsupportedOperationException();
    }
}
