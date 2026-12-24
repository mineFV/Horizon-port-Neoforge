package net.minecraft.advancements;

/** The stand-in for the game's AdvancementHolder: an advancement and its id; two are the same by their ids. */
public record AdvancementHolder(net.minecraft.resources.ResourceLocation id, Advancement value) {
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof AdvancementHolder holder && id.equals(holder.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
