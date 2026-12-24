package net.neoforged.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.common.NeoForge;

/** The stand-in for NeoForge's ClientHooks: two of the events it sends for the client. */
public class ClientHooks {
    public static boolean onDrawHighlight(LevelRenderer context, Camera camera, HitResult target, DeltaTracker deltaTracker, PoseStack poseStack, MultiBufferSource bufferSource) {
        if (!(target instanceof BlockHitResult block)) return false;
        return NeoForge.EVENT_BUS.post(new RenderHighlightEvent.Block(context, camera, block, deltaTracker, poseStack, bufferSource)).isCanceled();
    }

    public static SoundInstance playSound(SoundEngine manager, SoundInstance sound) {
        return NeoForge.EVENT_BUS.post(new PlaySoundEvent(manager, sound)).getSound();
    }
}
