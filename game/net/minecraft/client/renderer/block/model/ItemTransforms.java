package net.minecraft.client.renderer.block.model;

import com.google.common.collect.ImmutableMap;
import net.minecraft.world.item.ItemDisplayContext;

/** The stand-in for the game's ItemTransforms: a model's place for each way an item is shown. */
public class ItemTransforms {
    public static final ItemTransforms NO_TRANSFORMS = new ItemTransforms(ItemTransform.NO_TRANSFORM, ItemTransform.NO_TRANSFORM, ItemTransform.NO_TRANSFORM, ItemTransform.NO_TRANSFORM,
            ItemTransform.NO_TRANSFORM, ItemTransform.NO_TRANSFORM, ItemTransform.NO_TRANSFORM, ItemTransform.NO_TRANSFORM);

    public final ItemTransform thirdPersonLeftHand;
    public final ItemTransform thirdPersonRightHand;
    public final ItemTransform firstPersonLeftHand;
    public final ItemTransform firstPersonRightHand;
    public final ItemTransform head;
    public final ItemTransform gui;
    public final ItemTransform ground;
    public final ItemTransform fixed;
    public final ImmutableMap<ItemDisplayContext, ItemTransform> moddedTransforms;

    public ItemTransforms(ItemTransforms transforms) {
        this(transforms.thirdPersonLeftHand, transforms.thirdPersonRightHand, transforms.firstPersonLeftHand, transforms.firstPersonRightHand, transforms.head, transforms.gui, transforms.ground,
                transforms.fixed, transforms.moddedTransforms);
    }

    public ItemTransforms(ItemTransform thirdPersonLeftHand, ItemTransform thirdPersonRightHand, ItemTransform firstPersonLeftHand, ItemTransform firstPersonRightHand, ItemTransform head,
            ItemTransform gui, ItemTransform ground, ItemTransform fixed) {
        this(thirdPersonLeftHand, thirdPersonRightHand, firstPersonLeftHand, firstPersonRightHand, head, gui, ground, fixed, ImmutableMap.of());
    }

    public ItemTransforms(ItemTransform thirdPersonLeftHand, ItemTransform thirdPersonRightHand, ItemTransform firstPersonLeftHand, ItemTransform firstPersonRightHand, ItemTransform head,
            ItemTransform gui, ItemTransform ground, ItemTransform fixed, ImmutableMap<ItemDisplayContext, ItemTransform> moddedTransforms) {
        this.thirdPersonLeftHand = thirdPersonLeftHand;
        this.thirdPersonRightHand = thirdPersonRightHand;
        this.firstPersonLeftHand = firstPersonLeftHand;
        this.firstPersonRightHand = firstPersonRightHand;
        this.head = head;
        this.gui = gui;
        this.ground = ground;
        this.fixed = fixed;
        this.moddedTransforms = moddedTransforms;
    }

    public ItemTransform getTransform(ItemDisplayContext context) {
        return switch (context) {
            case THIRD_PERSON_LEFT_HAND -> thirdPersonLeftHand;
            case THIRD_PERSON_RIGHT_HAND -> thirdPersonRightHand;
            case FIRST_PERSON_LEFT_HAND -> firstPersonLeftHand;
            case FIRST_PERSON_RIGHT_HAND -> firstPersonRightHand;
            case HEAD -> head;
            case GUI -> gui;
            case GROUND -> ground;
            case FIXED -> fixed;
            default -> ItemTransform.NO_TRANSFORM;
        };
    }

    public boolean hasTransform(ItemDisplayContext context) {
        return getTransform(context) != ItemTransform.NO_TRANSFORM;
    }
}
