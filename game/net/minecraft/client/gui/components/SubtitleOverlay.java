package net.minecraft.client.gui.components;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's SubtitleOverlay: Horizon shows the subtitles, and this knows of none. */
public class SubtitleOverlay implements SoundEventListener {
    /** Opened by a mod's access transformer (Mekanism's): those shown now. */
    public final List<Subtitle> audibleSubtitles = new ArrayList<>();

    public SubtitleOverlay(net.minecraft.client.Minecraft minecraft) {}

    @Override
    public void onPlaySound(SoundInstance sound, WeighedSoundEvents accessor, float range) {}

    /** The stand-in for SubtitleOverlay.Subtitle. */
    public static class Subtitle {
        private final Component text;

        public Subtitle(Component text, float range, Vec3 location) {
            this.text = text;
        }

        public Component getText() {
            return text;
        }
    }
}
