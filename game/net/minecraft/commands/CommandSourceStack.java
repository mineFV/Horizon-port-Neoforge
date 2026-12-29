package net.minecraft.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's CommandSourceStack: who a command is run by, where, and what they may do, as Horizon's dispatcher says (HorizonCommands); what it tells them is Horizon's to say (observed: essais' explore Commands1). */
public class CommandSourceStack implements net.minecraft.commands.ExecutionCommandSource, net.minecraft.commands.SharedSuggestionProvider, net.neoforged.neoforge.common.extensions.ICommandSourceStackExtension {
    public static final SimpleCommandExceptionType ERROR_NOT_PLAYER = new SimpleCommandExceptionType(Component.translatable("permissions.requires.player"));
    public static final SimpleCommandExceptionType ERROR_NOT_ENTITY = new SimpleCommandExceptionType(Component.translatable("permissions.requires.entity"));
    /** Who hears of it: the player themselves; nothing for the console. */
    public CommandSource source;
    private final Vec3 position;
    private final ServerLevel level;
    private final int permissionLevel;
    private final Entity entity;

    /** Not the game's: its own takes who hears of it, how it is turned and more. */
    public CommandSourceStack(Vec3 position, ServerLevel level, int permissionLevel, Entity entity) {
        this.position = position;
        this.level = level;
        this.permissionLevel = permissionLevel;
        this.entity = entity;
        this.source = entity instanceof CommandSource heard ? heard : null;
    }

    public Vec3 getPosition() {
        return position;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public Entity getEntity() {
        return entity;
    }

    public Entity getEntityOrException() throws CommandSyntaxException {
        if (entity == null) throw ERROR_NOT_ENTITY.create();
        return entity;
    }

    public ServerPlayer getPlayer() {
        return entity instanceof ServerPlayer player ? player : null;
    }

    public ServerPlayer getPlayerOrException() throws CommandSyntaxException {
        if (entity instanceof ServerPlayer player) return player;
        throw ERROR_NOT_PLAYER.create();
    }

    public boolean isPlayer() {
        return entity instanceof ServerPlayer;
    }

    public MinecraftServer getServer() {
        return level.getServer();
    }

    public net.minecraft.core.RegistryAccess registryAccess() {
        return level.registryAccess();
    }

    public boolean hasPermission(int level) {
        return permissionLevel >= level;
    }

    /** Horizon's own way: heard by who ran it, told the operators when it says so. */
    public void sendSuccess(Supplier<Component> messageSupplier, boolean allowLogging) {
        HorizonCommands.tell(messageSupplier.get(), false);
    }

    public void sendFailure(Component message) {
        HorizonCommands.tell(Component.empty().append(message).withStyle(ChatFormatting.RED), true);
    }

    public void sendSystemMessage(Component message) {
        HorizonCommands.tell(message, false);
    }
}
