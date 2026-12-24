package net.minecraft.client.renderer.block.model;

import net.minecraft.core.Direction;
import org.joml.Vector3f;

/** The stand-in for the game's BlockElementRotation: how a model's box is turned, about a point in blocks, stretched back to the block's size or not. */
public record BlockElementRotation(Vector3f origin, Direction.Axis axis, float angle, boolean rescale) {}
