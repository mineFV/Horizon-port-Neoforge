package net.neoforged.neoforge.common.world.chunk;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record TicketController(net.minecraft.resources.ResourceLocation id, net.neoforged.neoforge.common.world.chunk.LoadingValidationCallback callback) {
    public TicketController {
        if (true) throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketController.<init>");
    }
    public boolean forceChunk(net.minecraft.server.level.ServerLevel p0, net.minecraft.core.BlockPos p1, int p2, int p3, boolean p4, boolean p5) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketController.forceChunk");
    }
}
