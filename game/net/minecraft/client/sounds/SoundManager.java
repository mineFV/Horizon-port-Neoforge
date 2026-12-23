package net.minecraft.client.sounds;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** The stand-in for the game's SoundManager: a sound of the interface's played by Horizon's client, for this player alone ("playsound"). */
public class SoundManager extends SimplePreparableReloadListener {
    SoundManager() {}

    /** Not the game's: the one there is. */
    public static final SoundManager HORIZON = new SoundManager();

    public void play(SoundInstance sound) {
        if (!sound.isRelative() || sound.isLooping()) throw net.minecraft.HorizonRefused.of("net.minecraft.client.sounds.SoundManager.play, a sound of the world's");
        net.minecraft.world.level.HorizonAsk.ask("playsound " + sound.getLocation() + " " + sound.getSource().getName() + " " + sound.getVolume() + " " + sound.getPitch());
    }

    protected Preparations prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.sounds.SoundManager.prepare");
    }

    protected void apply(Preparations object, ResourceManager resourceManager, ProfilerFiller profiler) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.sounds.SoundManager.apply");
    }

    /** What the game reads of its sounds' files: Horizon reads them. */
    protected static class Preparations {
        protected Preparations() {}
    }
}
