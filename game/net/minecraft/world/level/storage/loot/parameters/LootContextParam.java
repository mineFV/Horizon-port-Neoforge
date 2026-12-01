package net.minecraft.world.level.storage.loot.parameters;

/** The stand-in for the game's LootContextParam: a loot context's parameter, its name and text (observed). */
public class LootContextParam<T> {
    private final net.minecraft.resources.ResourceLocation name;

    public LootContextParam(net.minecraft.resources.ResourceLocation name) {
        this.name = name;
    }

    public net.minecraft.resources.ResourceLocation getName() {
        return name;
    }

    @Override
    public String toString() {
        return "<parameter " + name + ">";
    }
}
