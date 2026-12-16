package net.neoforged.neoforge.common.extensions;

/**
 * The stand-in for NeoForge's TooltipFlagExtension: whether the client's modifier keys are down, which a tooltip may ask.
 * The client's keys aren't modelled: asking refuses.
 */
public interface TooltipFlagExtension {
    default boolean hasControlDown() {
        throw new UnsupportedOperationException("the client's keys aren't modelled: TooltipFlag.hasControlDown (horizon-port-neoforge)");
    }

    default boolean hasShiftDown() {
        throw new UnsupportedOperationException("the client's keys aren't modelled: TooltipFlag.hasShiftDown (horizon-port-neoforge)");
    }

    default boolean hasAltDown() {
        throw new UnsupportedOperationException("the client's keys aren't modelled: TooltipFlag.hasAltDown (horizon-port-neoforge)");
    }

    default boolean shouldDisplayAllInformation() {
        throw new UnsupportedOperationException("the client's keys aren't modelled: TooltipFlag.shouldDisplayAllInformation (horizon-port-neoforge)");
    }
}
