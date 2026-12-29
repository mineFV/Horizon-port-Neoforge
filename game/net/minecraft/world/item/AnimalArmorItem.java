package net.minecraft.world.item;

/** The stand-in for the game's AnimalArmorItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class AnimalArmorItem extends net.minecraft.world.item.ArmorItem {

    public AnimalArmorItem(net.minecraft.core.Holder<net.minecraft.world.item.ArmorMaterial> p0, net.minecraft.world.item.AnimalArmorItem.BodyType p1, boolean p2, net.minecraft.world.item.Item.Properties p3) {
        super(p0, (net.minecraft.world.item.ArmorItem.Type) null, p3);
    }

    public net.minecraft.sounds.SoundEvent getBreakingSound() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.getBreakingSound");
    }

    public boolean isEnchantable(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.isEnchantable");
    }

    public net.minecraft.resources.ResourceLocation getTexture() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.getTexture");
    }

    public net.minecraft.resources.ResourceLocation getOverlayTexture() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.getOverlayTexture");
    }

    public net.minecraft.world.item.AnimalArmorItem.BodyType getBodyType() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.getBodyType");
    }

    public enum BodyType {
        EQUESTRIAN, CANINE;
    }
}
