package net.neoforged.neoforge.event.level;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class LevelEvent extends net.neoforged.bus.api.Event {
    public LevelEvent(net.minecraft.world.level.LevelAccessor p0) {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.level.LevelEvent.<init>");
    }
    public net.minecraft.world.level.LevelAccessor getLevel() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.level.LevelEvent.getLevel");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Load extends net.neoforged.neoforge.event.level.LevelEvent {
        public Load(net.minecraft.world.level.LevelAccessor p0) {
            super(net.minecraft.HorizonRefused.<net.minecraft.world.level.LevelAccessor>value("net.neoforged.neoforge.event.level.LevelEvent$Load.<init>"));
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.level.LevelEvent$Load.<init>");
        }
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Unload extends net.neoforged.neoforge.event.level.LevelEvent {
        public Unload(net.minecraft.world.level.LevelAccessor p0) {
            super(net.minecraft.HorizonRefused.<net.minecraft.world.level.LevelAccessor>value("net.neoforged.neoforge.event.level.LevelEvent$Unload.<init>"));
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.level.LevelEvent$Unload.<init>");
        }
    }
}
