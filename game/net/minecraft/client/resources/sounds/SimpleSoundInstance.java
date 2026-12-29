package net.minecraft.client.resources.sounds;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** The stand-in for the game's SimpleSoundInstance: a sound of the interface's (observed, ClientProbe: a quarter of the volume, unless it is given). */
public class SimpleSoundInstance extends AbstractSoundInstance {
    private SimpleSoundInstance(SoundEvent soundEvent, float volume, float pitch) {
        super(soundEvent, SoundSource.MASTER, net.minecraft.util.RandomSource.create());
        this.volume = volume;
        this.pitch = pitch;
        this.relative = true;
        this.attenuation = SoundInstance.Attenuation.NONE;
    }

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch) {
        return forUI(sound, pitch, 0.25F);
    }

    public static SimpleSoundInstance forUI(Holder<SoundEvent> soundHolder, float pitch) {
        return forUI(soundHolder.value(), pitch);
    }

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch, float volume) {
        return new SimpleSoundInstance(sound, volume, pitch);
    }

    // ---- those with a place, and the game's own ways of making one (compared: probe/client/ArrowDrawnProbe)

    public SimpleSoundInstance(SoundEvent soundEvent, SoundSource source, float volume, float pitch, net.minecraft.util.RandomSource random, net.minecraft.core.BlockPos entity) {
        this(soundEvent, source, volume, pitch, random, entity.getX() + 0.5, entity.getY() + 0.5, entity.getZ() + 0.5);
    }

    public SimpleSoundInstance(SoundEvent soundEvent, SoundSource source, float volume, float pitch, net.minecraft.util.RandomSource random, double x, double y, double z) {
        this(soundEvent.getLocation(), source, volume, pitch, random, false, 0, SoundInstance.Attenuation.LINEAR, x, y, z, false);
    }

    public SimpleSoundInstance(net.minecraft.resources.ResourceLocation location, SoundSource source, float volume, float pitch, net.minecraft.util.RandomSource random, boolean looping, int delay,
            SoundInstance.Attenuation attenuation, double x, double y, double z, boolean relative) {
        super(location, source, random);
        this.volume = volume;
        this.pitch = pitch;
        this.looping = looping;
        this.delay = delay;
        this.attenuation = attenuation;
        this.x = x;
        this.y = y;
        this.z = z;
        this.relative = relative;
    }

    /** Heard alike wherever one is. */
    private static SimpleSoundInstance everywhere(SoundEvent sound, SoundSource source, float volume, float pitch) {
        return new SimpleSoundInstance(sound.getLocation(), source, volume, pitch, net.minecraft.util.RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true);
    }

    public static SimpleSoundInstance forMusic(SoundEvent sound) {
        return everywhere(sound, SoundSource.MUSIC, 1.0F, 1.0F);
    }

    public static SimpleSoundInstance forJukeboxSong(SoundEvent sound, net.minecraft.world.phys.Vec3 pos) {
        return new SimpleSoundInstance(sound, SoundSource.RECORDS, 4.0F, 1.0F, net.minecraft.util.RandomSource.create(), pos.x, pos.y, pos.z);
    }

    /** Its pitch comes before its volume. */
    public static SimpleSoundInstance forLocalAmbience(SoundEvent sound, float pitch, float volume) {
        return everywhere(sound, SoundSource.AMBIENT, volume, pitch);
    }

    public static SimpleSoundInstance forAmbientAddition(SoundEvent sound) {
        return forLocalAmbience(sound, 1.0F, 1.0F);
    }

    public static SimpleSoundInstance forAmbientMood(SoundEvent soundEvent, net.minecraft.util.RandomSource random, double x, double y, double z) {
        return new SimpleSoundInstance(soundEvent, SoundSource.AMBIENT, 1.0F, 1.0F, random, x, y, z);
    }
}
