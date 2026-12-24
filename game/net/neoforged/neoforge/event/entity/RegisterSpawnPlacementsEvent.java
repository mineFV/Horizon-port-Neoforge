package net.neoforged.neoforge.event.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RegisterSpawnPlacementsEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    public RegisterSpawnPlacementsEvent(java.util.Map p0) {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.<init>");
    }
    public void register(net.minecraft.world.entity.EntityType p0, net.minecraft.world.entity.SpawnPlacementType p1, net.minecraft.world.level.levelgen.Heightmap.Types p2, net.minecraft.world.entity.SpawnPlacements.SpawnPredicate p3, net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation p4) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.register");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static enum Operation {
        AND, OR, REPLACE;

    }
}
