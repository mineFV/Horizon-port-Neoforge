package net.minecraft.client.sounds;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** The stand-in for the game's WeighedSoundEvents: the files one of the game's sounds may be, and its subtitle (observed: DrawProbe). */
public class WeighedSoundEvents implements Weighted<Sound> {
    private final List<Weighted<Sound>> list = new ArrayList<>();
    private final Component subtitle;

    public WeighedSoundEvents(ResourceLocation location, String subtitleKey) {
        this.subtitle = subtitleKey == null ? null : Component.translatable(subtitleKey);
    }

    @Override
    public int getWeight() {
        int all = 0;
        for (Weighted<Sound> one : list) all += one.getWeight();
        return all;
    }

    @Override
    public Sound getSound(RandomSource randomSource) {
        int all = getWeight();
        if (list.isEmpty() || all == 0) return SoundManager.EMPTY_SOUND;
        int at = randomSource.nextInt(all);
        for (Weighted<Sound> one : list) {
            at -= one.getWeight();
            if (at < 0) return one.getSound(randomSource);
        }
        return SoundManager.EMPTY_SOUND;
    }

    public void addSound(Weighted<Sound> accessor) {
        list.add(accessor);
    }

    public Component getSubtitle() {
        return subtitle;
    }

    @Override
    public void preloadIfRequired(SoundEngine engine) {}
}
