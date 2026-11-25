package net.neoforged.neoforge.event;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ItemAttributeModifierEvent extends net.neoforged.bus.api.Event {
    public ItemAttributeModifierEvent(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.component.ItemAttributeModifiers p1) {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.ItemAttributeModifierEvent.<init>");
    }
    public net.minecraft.world.item.ItemStack getItemStack() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.ItemAttributeModifierEvent.getItemStack");
    }
}
