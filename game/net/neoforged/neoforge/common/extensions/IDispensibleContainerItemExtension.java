package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IDispensibleContainerItemExtension: emptying with the stack, as without it (observed). */
public interface IDispensibleContainerItemExtension {
    default boolean emptyContents(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.BlockHitResult hitResult, net.minecraft.world.item.ItemStack container) {
        return ((net.minecraft.world.item.DispensibleContainerItem) this).emptyContents(player, level, pos, hitResult);
    }
}
