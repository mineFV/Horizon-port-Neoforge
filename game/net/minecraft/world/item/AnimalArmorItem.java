package net.minecraft.world.item;

/** The stand-in for the game's AnimalArmorItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class AnimalArmorItem extends net.minecraft.world.item.ArmorItem {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.AnimalArmorItem.BodyType getBodyType;

    public AnimalArmorItem(net.minecraft.core.Holder<net.minecraft.world.item.ArmorMaterial> p0, net.minecraft.world.item.AnimalArmorItem.BodyType p1, boolean p2, net.minecraft.world.item.Item.Properties p3) {
        super(p0, net.minecraft.world.item.ArmorItem.Type.BODY, p3);
        getBodyType = p1;
    }

    public net.minecraft.sounds.SoundEvent getBreakingSound() {
        if (horizonGames()) return super.getBreakingSound();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.getBreakingSound");
    }

    public boolean isEnchantable(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.isEnchantable(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.isEnchantable");
    }

    public net.minecraft.resources.ResourceLocation getTexture() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.getTexture");
    }

    public net.minecraft.resources.ResourceLocation getOverlayTexture() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AnimalArmorItem.getOverlayTexture");
    }

    public net.minecraft.world.item.AnimalArmorItem.BodyType getBodyType() {
        return getBodyType;
    }

    public enum BodyType {
        EQUESTRIAN, CANINE;
    }
}
