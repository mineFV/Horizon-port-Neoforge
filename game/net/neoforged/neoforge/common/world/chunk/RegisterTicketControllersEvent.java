package net.neoforged.neoforge.common.world.chunk;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RegisterTicketControllersEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    public RegisterTicketControllersEvent(java.util.function.Consumer p0) {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent.<init>");
    }
    public void register(net.neoforged.neoforge.common.world.chunk.TicketController p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent.register");
    }
}
