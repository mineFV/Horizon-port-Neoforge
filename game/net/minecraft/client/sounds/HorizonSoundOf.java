package net.minecraft.client.sounds;

import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** Not the game's: one of a sound's files that is another sound (`"type": "event"`): one of that one's, louder or higher as it says. */
final class HorizonSoundOf implements Weighted<Sound> {
    private final SoundManager manager;
    private final ResourceLocation name;
    private final float volume, pitch;
    private final int weight;

    HorizonSoundOf(SoundManager manager, ResourceLocation name, float volume, float pitch, int weight) {
        this.manager = manager;
        this.name = name;
        this.volume = volume;
        this.pitch = pitch;
        this.weight = weight;
    }

    @Override
    public int getWeight() {
        WeighedSoundEvents events = manager.getSoundEvent(name);
        return events == null ? 0 : events.getWeight();
    }

    @Override
    public Sound getSound(RandomSource random) {
        WeighedSoundEvents events = manager.getSoundEvent(name);
        if (events == null) return SoundManager.EMPTY_SOUND;
        Sound s = events.getSound(random);
        return new Sound(s.getLocation(), s.horizonVolume() * volume, s.horizonPitch() * pitch, weight, s.getAttenuationDistance());
    }

    @Override
    public void preloadIfRequired(SoundEngine engine) {}
}
