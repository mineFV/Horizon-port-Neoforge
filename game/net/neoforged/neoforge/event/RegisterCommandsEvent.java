package net.neoforged.neoforge.event;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** The stand-in for NeoForge's RegisterCommandsEvent: the mod adds its commands to the server's (HorizonCommands). */
public class RegisterCommandsEvent extends net.neoforged.bus.api.Event {
    private final CommandDispatcher<CommandSourceStack> dispatcher;
    private final Commands.CommandSelection environment;

    /** Not NeoForge's: its own takes what a command is made with. */
    public RegisterCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection environment) {
        this.dispatcher = dispatcher;
        this.environment = environment;
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return dispatcher;
    }

    /** What a command reads the names of items and blocks with. */
    public net.minecraft.commands.CommandBuildContext getBuildContext() {
        return net.minecraft.commands.CommandBuildContext.simple(net.minecraft.core.HorizonAccess.INSTANCE, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS);
    }

    public Commands.CommandSelection getCommandSelection() {
        return environment;
    }
}
