package net.neoforged.neoforge.event;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RegisterCommandsEvent extends net.neoforged.bus.api.Event {
    protected RegisterCommandsEvent() {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.RegisterCommandsEvent.<init>");
    }
    public com.mojang.brigadier.CommandDispatcher getDispatcher() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.RegisterCommandsEvent.getDispatcher");
    }
}
