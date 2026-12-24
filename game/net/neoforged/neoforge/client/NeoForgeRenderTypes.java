package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.RenderType;

/** The stand-in for NeoForge's NeoForgeRenderTypes: the ways to draw an item's faces on the blocks' atlas, by what its model says ("render_type"). */
public enum NeoForgeRenderTypes {
    ITEM_LAYERED_SOLID("neoforge_item_entity_solid", false, false),
    ITEM_LAYERED_CUTOUT("neoforge_item_entity_cutout", false, false),
    ITEM_LAYERED_CUTOUT_MIPPED("neoforge_item_entity_cutout_mipped", true, false),
    ITEM_LAYERED_TRANSLUCENT("neoforge_item_entity_translucent_cull", false, true);

    private final String type;
    private final boolean mipmap;
    private final boolean lets;

    NeoForgeRenderTypes(String type, boolean mipmap, boolean lets) {
        this.type = type;
        this.mipmap = mipmap;
        this.lets = lets;
    }

    public RenderType get() {
        return RenderType.horizonItems(type, mipmap, lets);
    }
}
