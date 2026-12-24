package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.RenderType;

/** The stand-in for NeoForge's RenderTypeGroup: how a model is drawn as a block, as an item, and as an item with the "fabulous" graphics. */
public record RenderTypeGroup(RenderType block, RenderType entity, RenderType entityFabulous) {
    public static RenderTypeGroup EMPTY = new RenderTypeGroup(null, null, null);

    public RenderTypeGroup {
        if ((block == null) != (entity == null) || (block == null) != (entityFabulous == null)) {
            throw new IllegalArgumentException("The render types in a group must either be all null, or all non-null.");
        }
    }

    public RenderTypeGroup(RenderType block, RenderType entity) {
        this(block, entity, entity);
    }

    public boolean isEmpty() {
        return block == null;
    }
}
