package net.neoforged.neoforge.common.world.chunk;

import java.util.function.Consumer;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** The stand-in for NeoForge's RegisterTicketControllersEvent: the mod's ticket controllers, one for an id (observed: essais' explore Tickets2). */
public class RegisterTicketControllersEvent extends Event implements IModBusEvent {
    private final Consumer<TicketController> registrar;

    public RegisterTicketControllersEvent(Consumer<TicketController> registrar) {
        this.registrar = registrar;
    }

    public void register(TicketController controller) {
        registrar.accept(controller);
    }
}
