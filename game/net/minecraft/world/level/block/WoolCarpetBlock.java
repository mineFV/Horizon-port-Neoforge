package net.minecraft.world.level.block;

/** The stand-in for the game's WoolCarpetBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WoolCarpetBlock extends net.minecraft.world.level.block.CarpetBlock implements net.minecraft.world.item.Equipable {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.DyeColor getColor;

    public WoolCarpetBlock(net.minecraft.world.item.DyeColor p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        getColor = p0;
    }

    public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot() {
        return net.minecraft.world.entity.EquipmentSlot.BODY;
    }

    public net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> getEquipSound() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WoolCarpetBlock.getEquipSound");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WoolCarpetBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WoolCarpetBlock.codec");
    }

    public net.minecraft.world.item.DyeColor getColor() {
        return getColor;
    }
}
