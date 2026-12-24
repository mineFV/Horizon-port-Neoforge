package net.minecraft.server;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.HorizonAsk;

/** The stand-in for the game's ServerAdvancementManager: the advancements Horizon's data packs hold, by their ids; what one is made of isn't modelled (its value: null). */
public class ServerAdvancementManager extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener {
    ServerAdvancementManager() {
        super();
    }

    /** Null for one there isn't. */
    public AdvancementHolder get(ResourceLocation id) {
        String there = HorizonAsk.ask("advancement " + id);
        if (there == null) throw new IllegalStateException("no world says whether there is an advancement " + id);
        return there.equals("true") ? new AdvancementHolder(id, null) : null;
    }
}
