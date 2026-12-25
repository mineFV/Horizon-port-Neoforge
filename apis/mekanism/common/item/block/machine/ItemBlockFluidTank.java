package mekanism.common.item.block.machine;

/** Mekanism's (MIT): a fluid tank as an item, a bucket in one of its two modes. Signatures only (apis/README.md). */
public abstract class ItemBlockFluidTank extends net.minecraft.world.item.BlockItem implements mekanism.common.item.interfaces.IModeItem.IAttachmentBasedModeItem<Boolean> {
    protected ItemBlockFluidTank() {
        super(null, null);
    }
}
