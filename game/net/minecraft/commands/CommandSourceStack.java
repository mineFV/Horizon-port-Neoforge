package net.minecraft.commands;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class CommandSourceStack implements net.minecraft.commands.ExecutionCommandSource, net.minecraft.commands.SharedSuggestionProvider, net.neoforged.neoforge.common.extensions.ICommandSourceStackExtension {
    protected CommandSourceStack() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.<init>");
    }
    public net.minecraft.commands.CommandSource source;
    public net.minecraft.world.entity.Entity getEntity() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.getEntity");
    }
    public net.minecraft.server.level.ServerLevel getLevel() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.getLevel");
    }
    public net.minecraft.server.level.ServerPlayer getPlayerOrException() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.getPlayerOrException");
    }
    public net.minecraft.world.phys.Vec3 getPosition() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.getPosition");
    }
    public net.minecraft.server.MinecraftServer getServer() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.getServer");
    }
    public boolean hasPermission(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.hasPermission");
    }
    public void sendFailure(net.minecraft.network.chat.Component p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.sendFailure");
    }
    public void sendSuccess(java.util.function.Supplier p0, boolean p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.CommandSourceStack.sendSuccess");
    }
}
