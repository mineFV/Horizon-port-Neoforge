package net.minecraft.world.entity;

/**
 * Not the game's: one of Horizon's entities of which only the number is known: told of where there is no world to ask of the others (who harms a player, HorizonEvents). A listener that doesn't look at
 * it goes on; one that does is refused what it asks.
 */
final class HorizonUnknown extends Entity {
    HorizonUnknown(int number) {
        super(HorizonFacts.of(number + " - 0 0 _ 0 0 0 0 0 0 0 0 0"));
    }

    private UnsupportedOperationException unknown(String what) {
        return new UnsupportedOperationException(what + " isn't known where one is harmed, of entity " + getId() + " met there first (horizon-port-neoforge)");
    }

    @Override
    protected HorizonFacts horizonFacts() {
        throw unknown("where and how it is");
    }

    @Override
    public EntityType<?> getType() {
        throw unknown("the type");
    }

    @Override
    public java.util.UUID getUUID() {
        throw unknown("the UUID");
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {}

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {}
}
