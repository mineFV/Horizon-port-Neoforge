package mekanism.common.item.interfaces;

/** Mekanism's (MIT): an item with modes. Signatures only (apis/README.md). */
public interface IModeItem {
    interface IAttachmentBasedModeItem<MODE> extends IModeItem {
        default MODE getMode(net.minecraft.world.item.ItemStack stack) {
            throw new UnsupportedOperationException("a declaration alone");
        }
    }
}
