package net.minecraft.world.entity.vehicle;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Boat extends net.minecraft.world.entity.vehicle.VehicleEntity implements net.minecraft.world.entity.Leashable, net.minecraft.world.entity.VariantHolder, net.neoforged.neoforge.common.extensions.IBoatExtension {
    public Boat(net.minecraft.world.entity.EntityType p0, net.minecraft.world.level.Level p1) {
        super(net.minecraft.HorizonRefused.<net.minecraft.world.entity.EntityType>value("net.minecraft.world.entity.vehicle.Boat.<init>"), (net.minecraft.world.level.Level) null);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.<init>");
    }
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.addAdditionalSaveData");
    }
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.defineSynchedData");
    }
    public net.minecraft.world.entity.LivingEntity getControllingPassenger() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.getControllingPassenger");
    }
    public net.minecraft.world.item.ItemStack getPickResult() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.getPickResult");
    }
    protected net.minecraft.network.chat.Component getTypeName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.getTypeName");
    }
    public net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player p0, net.minecraft.world.InteractionHand p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.interact");
    }
    public boolean isPickable() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.isPickable");
    }
    public boolean isPushable() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.isPushable");
    }
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.readAdditionalSaveData");
    }
    public void remove(net.minecraft.world.entity.Entity.RemovalReason p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.remove");
    }
    public void tick() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.tick");
    }
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider p0, net.minecraft.nbt.CompoundTag p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.vehicle.Boat.deserializeNBT");
    }

    /** What it is made of (observed: OwnKindProbe, essais' explore Extras). */
    public enum Type implements net.minecraft.util.StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
        OAK("oak"), SPRUCE("spruce"), BIRCH("birch"), JUNGLE("jungle"), ACACIA("acacia"), CHERRY("cherry"), DARK_OAK("dark_oak"), MANGROVE("mangrove"), BAMBOO("bamboo");

        public static final net.minecraft.util.StringRepresentable.EnumCodec<Type> CODEC = net.minecraft.util.StringRepresentable.fromEnum(Type::values);

        private final String name;

        Type(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        public String getName() {
            return name;
        }

        public net.minecraft.world.level.block.Block getPlanks() {
            return net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:" + name + "_planks");
        }

        /** A raft, of bamboo, drops the same. */
        public net.minecraft.world.item.Item getSticks() {
            return net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:stick");
        }

        public boolean isRaft() {
            return this == BAMBOO;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
