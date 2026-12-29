package net.minecraft.client.animation;

import org.joml.Vector3f;

/** The stand-in for the game's Keyframe: when, where, and how one goes there. */
public record Keyframe(float timestamp, Vector3f target, AnimationChannel.Interpolation interpolation) {}
