package net.minecraft.world.entity.vehicle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class VehicleEntity extends net.minecraft.world.entity.Entity {
    public VehicleEntity(net.minecraft.world.entity.EntityType p0, net.minecraft.world.level.Level p1) {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.VehicleEntity.<init>");
    }
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.VehicleEntity.defineSynchedData");
    }
    public boolean hurt(net.minecraft.world.damagesource.DamageSource p0, float p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.VehicleEntity.hurt");
    }
}
