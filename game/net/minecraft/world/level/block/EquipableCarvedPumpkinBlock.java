package net.minecraft.world.level.block;

/** The stand-in for the game's EquipableCarvedPumpkinBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class EquipableCarvedPumpkinBlock extends net.minecraft.world.level.block.CarvedPumpkinBlock implements net.minecraft.world.item.Equipable {

    public EquipableCarvedPumpkinBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.entity.EquipmentSlot getEquipmentSlot() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.EquipableCarvedPumpkinBlock.getEquipmentSlot");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.EquipableCarvedPumpkinBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.EquipableCarvedPumpkinBlock.codec");
    }
}
