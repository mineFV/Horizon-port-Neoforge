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
