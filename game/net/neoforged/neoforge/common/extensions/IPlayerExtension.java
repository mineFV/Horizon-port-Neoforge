package net.neoforged.neoforge.common.extensions;

import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;

/** The stand-in for NeoForge's IPlayerExtension: opening a menu; the rest isn't modelled. */
public interface IPlayerExtension {
    default OptionalInt openMenu(MenuProvider menuProvider, BlockPos pos) {
        return openMenu(menuProvider, buffer -> buffer.writeBlockPos(pos));
    }

    default OptionalInt openMenu(MenuProvider menuProvider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        return OptionalInt.empty();
    }

    default boolean isFakePlayer() {
        return false;
    }
}
