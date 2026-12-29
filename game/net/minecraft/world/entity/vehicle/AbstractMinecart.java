package net.minecraft.world.entity.vehicle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class AbstractMinecart extends net.minecraft.world.entity.vehicle.VehicleEntity implements net.neoforged.neoforge.common.extensions.IAbstractMinecartExtension {
    protected AbstractMinecart(net.minecraft.world.entity.EntityType p0, net.minecraft.world.level.Level p1) {
        super(net.minecraft.HorizonRefused.<net.minecraft.world.entity.EntityType>value("net.minecraft.world.entity.vehicle.AbstractMinecart.<init>"), (net.minecraft.world.level.Level) null);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.<init>");
    }
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.addAdditionalSaveData");
    }
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.defineSynchedData");
    }
    public net.minecraft.world.item.ItemStack getPickResult() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.getPickResult");
    }
    public boolean isPickable() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.isPickable");
    }
    public boolean isPushable() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.isPushable");
    }
    public void lerpMotion(double p0, double p1, double p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.lerpMotion");
    }
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.readAdditionalSaveData");
    }
    public void tick() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.AbstractMinecart.tick");
    }

    /** What it carries (essais' explore Extras). */
    public enum Type {
        RIDEABLE, CHEST, FURNACE, TNT, SPAWNER, HOPPER, COMMAND_BLOCK;
    }
}
