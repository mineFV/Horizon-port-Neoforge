package mekanism.common.network.to_client.container.property;

/** Mekanism's (MIT): a value on its way to a menu's client. Signatures only (apis/README.md). */
public abstract class PropertyData {
    public PropertyType getType() {
        throw new UnsupportedOperationException();
    }

    public abstract void handleWindowProperty(mekanism.common.inventory.container.MekanismContainer container);
}
