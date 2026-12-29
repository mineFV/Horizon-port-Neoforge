package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The stand-in for NeoForge's LivingGetProjectileEvent: what one is about to shoot. */
public class LivingGetProjectileEvent extends LivingEvent {
    private final ItemStack projectileWeaponItemStack;
    private ItemStack projectileItemStack;

    public LivingGetProjectileEvent(LivingEntity entity, ItemStack projectileWeaponItemStack, ItemStack ammo) {
        super(entity);
        this.projectileWeaponItemStack = projectileWeaponItemStack;
        this.projectileItemStack = ammo;
    }

    public ItemStack getProjectileWeaponItemStack() {
        return projectileWeaponItemStack;
    }

    public ItemStack getProjectileItemStack() {
        return projectileItemStack;
    }

    public void setProjectileItemStack(ItemStack projectileItemStack) {
        this.projectileItemStack = projectileItemStack;
    }
}
