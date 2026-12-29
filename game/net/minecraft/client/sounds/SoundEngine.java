package net.minecraft.client.sounds;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.HorizonAsk;

/**
 * The stand-in for the game's SoundEngine: the sounds the mod's client plays, played by Horizon ("soundstart": its own volume, pitch, place
 * and way to fade; "soundfade", "soundstop", "soundstate"), each that changes as it goes asked at each tick of the client's. What
 * is heard of them (their range, the player's own volumes, the files' choice) is Horizon's.
 */
public class SoundEngine {
    public final SoundManager soundManager;
    /** Opened by NeoForge's access transformer: what is played now. */
    public final Map<SoundInstance, Object> instanceToChannel = new HashMap<>();
    /** Opened by a mod's access transformer (Mekanism's): who is told of each sound. */
    public final List<SoundEventListener> listeners = new ArrayList<>();

    public SoundEngine(SoundManager soundManager, Options options, ResourceProvider resourceManager) {
        this.soundManager = soundManager;
    }

    public void addEventListener(SoundEventListener listener) {
        listeners.add(listener);
    }

    public void removeEventListener(SoundEventListener listener) {
        listeners.remove(listener);
    }

    /** What the mod's Java has it play: another mod's say first (NeoForge's PlaySoundEvent). */
    public void play(SoundInstance sound) {
        sound = net.neoforged.neoforge.client.ClientHooks.playSound(this, sound);
        if (sound == null || !sound.canPlaySound()) return;
        WeighedSoundEvents events = sound.resolve(soundManager);
        if (events == null) {
            com.mojang.logging.LogUtils.getLogger().warn("Unable to play unknown soundEvent: {}", sound.getLocation());
            return;
        }
        Sound file = sound.getSound();
        if (file == SoundManager.EMPTY_SOUND || file == SoundManager.INTENTIONALLY_EMPTY_SOUND) return;
        // Horizon counts the file's own volume and pitch itself.
        float volume = file.horizonVolume() == 0.0F ? 0.0F : sound.getVolume() / file.horizonVolume(), pitch = file.horizonPitch() == 0.0F ? 0.0F : sound.getPitch() / file.horizonPitch();
        if (volume == 0.0F && !sound.canStartSilent()) return;
        float range = Math.max(sound.getVolume(), 1.0F) * file.getAttenuationDistance();
        for (SoundEventListener listener : listeners) listener.onPlaySound(sound, events, sound.isRelative() || sound.getAttenuation() == SoundInstance.Attenuation.NONE ? Float.POSITIVE_INFINITY : range);
        String number = HorizonAsk.ask("soundstart " + sound.getLocation() + " " + sound.getSource().getName() + " " + volume + " " + pitch + " " + sound.getX() + " " + sound.getY() + " " + sound.getZ() + " " + sound.isLooping() + " "
                + sound.getDelay() + " " + (sound.getAttenuation() == SoundInstance.Attenuation.LINEAR) + " " + sound.isRelative());
        if (number != null && !number.equals("-")) instanceToChannel.put(sound, new HorizonPlayed(number, volume));
    }

    public void stop(SoundInstance sound) {
        if (instanceToChannel.remove(sound) instanceof HorizonPlayed played) HorizonAsk.ask("soundstop " + played.number);
    }

    public void stop(ResourceLocation soundName, SoundSource category) {
        for (SoundInstance sound : new ArrayList<>(instanceToChannel.keySet())) {
            if ((soundName == null || sound.getLocation().equals(soundName)) && (category == null || sound.getSource() == category)) stop(sound);
        }
    }

    public void stopAll() {
        for (SoundInstance sound : new ArrayList<>(instanceToChannel.keySet())) stop(sound);
    }

    public boolean isActive(SoundInstance sound) {
        return instanceToChannel.containsKey(sound);
    }

    /** Those that change as they go do; those that are over are let go. */
    /** Those that begin later, and in how many ticks. */
    private final java.util.Map<SoundInstance, Integer> later = new java.util.LinkedHashMap<>();

    public void playDelayed(SoundInstance sound, int delay) {
        later.put(sound, delay);
    }

    public void tick(boolean isGamePaused) {
        if (isGamePaused) return;
        for (SoundInstance sound : new ArrayList<>(later.keySet())) {
            int left = later.get(sound) - 1;
            if (left > 0) {
                later.put(sound, left);
                continue;
            }
            later.remove(sound);
            play(sound);
        }
        if (instanceToChannel.isEmpty()) return;
        for (SoundInstance sound : new ArrayList<>(instanceToChannel.keySet())) {
            HorizonPlayed played = (HorizonPlayed) instanceToChannel.get(sound);
            if (played == null) continue;
            if (sound instanceof TickableSoundInstance ticks) {
                if (!ticks.canPlaySound()) {
                    stop(sound);
                    continue;
                }
                ticks.tick();
                if (ticks.isStopped()) {
                    stop(sound);
                    continue;
                }
                Sound file = sound.getSound();
                float volume = file == null || file.horizonVolume() == 0.0F ? 0.0F : sound.getVolume() / file.horizonVolume();
                if (volume != played.volume) {
                    played.volume = volume;
                    HorizonAsk.ask("soundfade " + played.number + " " + volume + " 1");
                }
            }
            if ("over".equals(HorizonAsk.ask("soundstate " + played.number))) instanceToChannel.remove(sound);
        }
    }
}
