package net.minecraft.world.entity;

/** The stand-in for the game's Mob: one that thinks for itself, which is Horizon's. */
public abstract class Mob extends LivingEntity implements EquipmentUser, Leashable, Targeting {
    protected Mob(net.minecraft.world.entity.EntityType<? extends Mob> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Mob(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    /** Whom it is after: Horizon's own answer; null for no one. */
    @Override
    public LivingEntity getTarget() {
        HorizonFacts after = HorizonFacts.of(net.minecraft.world.level.HorizonAsk.ask("target " + horizonKey()));
        return after != null && HorizonEntities.of(after) instanceof LivingEntity living ? living : null;
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public net.minecraft.world.entity.LivingEntity getControllingPassenger() {
        return super.getControllingPassenger();
    }

    @Override
    public Iterable<net.minecraft.world.item.ItemStack> getHandSlots() {
        return super.getHandSlots();
    }

    @Override
    public Iterable<net.minecraft.world.item.ItemStack> getArmorSlots() {
        return super.getArmorSlots();
    }

    @Override
    public net.minecraft.world.item.ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.getItemBySlot(slot);
    }

    @Override
    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.item.ItemStack stack) {
        super.setItemSlot(slot, stack);
    }

    // ---- where it wears things: observed on each of the game's kinds (essais' explore Bodies)
    @Override
    public boolean canUseSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.canUseSlot(slot);
    }
}
