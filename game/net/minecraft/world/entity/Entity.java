package net.minecraft.world.entity;

/** The stand-in for the game's Entity: the type alone, for the signatures that name it (entities aren't modelled). */
public abstract class Entity extends net.neoforged.neoforge.attachment.AttachmentHolder implements net.minecraft.network.syncher.SyncedDataHolder, net.minecraft.world.Nameable,
        net.minecraft.world.level.entity.EntityAccess, net.minecraft.commands.CommandSource, net.minecraft.world.scores.ScoreHolder, net.neoforged.neoforge.common.extensions.IEntityExtension {
    protected Entity() {}

    /** Not yet: an entity's attachments aren't saved. */
    @Override
    protected boolean horizonKeeps() {
        return false;
    }

    @Override
    public <T> T setData(net.neoforged.neoforge.attachment.AttachmentType<T> type, T data) {
        return super.setData(type, data);
    }

    /** The game's compares entities' ids: entities aren't modelled. */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("entities aren't modelled");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("entities aren't modelled");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("entities aren't modelled");
    }

    /** The level it is in: a player's, the one the mod's machines are in (HorizonPlayer). */
    public net.minecraft.world.level.Level level() {
        throw new UnsupportedOperationException("an entity's level isn't modelled (horizon-port-neoforge)");
    }

    public net.minecraft.core.RegistryAccess registryAccess() {
        return level().registryAccess();
    }

    public boolean isShiftKeyDown() {
        throw new UnsupportedOperationException("whether an entity crouches isn't modelled (horizon-port-neoforge)");
    }

    // ---- where it is and looks: a player's, as Horizon tells it (HorizonPlayer) ----

    public net.minecraft.world.phys.Vec3 position() {
        throw new UnsupportedOperationException("where an entity is isn't modelled (horizon-port-neoforge)");
    }

    public final double getX() {
        return position().x();
    }

    public double getY() {
        return position().y();
    }

    public final double getZ() {
        return position().z();
    }

    public net.minecraft.core.BlockPos blockPosition() {
        return net.minecraft.core.BlockPos.containing(position());
    }

    public float getYRot() {
        throw new UnsupportedOperationException("where an entity looks isn't modelled (horizon-port-neoforge)");
    }

    public float getXRot() {
        throw new UnsupportedOperationException("where an entity looks isn't modelled (horizon-port-neoforge)");
    }

    /** How high its eyes are above its feet: a player's, as Horizon tells it (HorizonPlayer). */
    public final float getEyeHeight() {
        return horizonEyes();
    }

    protected float horizonEyes() {
        throw new UnsupportedOperationException("how high an entity's eyes are isn't modelled (horizon-port-neoforge)");
    }

    public double getEyeY() {
        return position().y() + getEyeHeight();
    }

    public final net.minecraft.world.phys.Vec3 getEyePosition() {
        return new net.minecraft.world.phys.Vec3(getX(), getEyeY(), getZ());
    }

    /** Where it looks, of a length of 1: from its two angles, through the game's sine table (observed: probe/InventoryProbe.java). */
    public final net.minecraft.world.phys.Vec3 calculateViewVector(float xRot, float yRot) {
        float down = xRot * (float) (Math.PI / 180), round = -yRot * (float) (Math.PI / 180), level = net.minecraft.util.Mth.cos(down);
        return new net.minecraft.world.phys.Vec3(net.minecraft.util.Mth.sin(round) * level, -net.minecraft.util.Mth.sin(down), net.minecraft.util.Mth.cos(round) * level);
    }

    public net.minecraft.world.phys.Vec3 getLookAngle() {
        return calculateViewVector(getXRot(), getYRot());
    }

    /** Between two ticks its angles are its last ones' too, which aren't modelled: where it looks at the tick alone. */
    public final net.minecraft.world.phys.Vec3 getViewVector(float partialTicks) {
        if (partialTicks != 1.0F) throw new UnsupportedOperationException("where an entity looks between two ticks isn't modelled (horizon-port-neoforge)");
        return calculateViewVector(getXRot(), getYRot());
    }

    /** The one of the four it faces most. */
    public net.minecraft.core.Direction getDirection() {
        return net.minecraft.core.Direction.fromYRot(getYRot());
    }

    public boolean isSpectator() {
        return false;
    }

    /** A message for a player alone. */
    public void sendSystemMessage(net.minecraft.network.chat.Component component) {}

    /** Its UUID: a player's as Horizon tells it (HorizonPlayer), another entity's not modelled. */
    @Override
    public java.util.UUID getUUID() {
        throw new UnsupportedOperationException("an entity's UUID isn't modelled (horizon-port-neoforge)");
    }

    /** Not modelled: an entity's name (its type's, or the one it was given). */
    @Override
    public net.minecraft.network.chat.Component getName() {
        throw new UnsupportedOperationException("an entity's name isn't modelled (horizon-port-neoforge)");
    }
}
