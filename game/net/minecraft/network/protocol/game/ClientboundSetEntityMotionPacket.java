package net.minecraft.network.protocol.game;

import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's ClientboundSetEntityMotionPacket: how an entity goes, told to a client: Horizon tells it of its server's own; one's own player's goes to it. */
public class ClientboundSetEntityMotionPacket implements Packet<ClientGamePacketListener> {
    private final int id, xa, ya, za;

    public ClientboundSetEntityMotionPacket(Entity entity) {
        this(entity.getId(), entity.getDeltaMovement());
    }

    /** Eight thousand steps to a block, four blocks at the most. */
    public ClientboundSetEntityMotionPacket(int id, Vec3 deltaMovement) {
        this.id = id;
        xa = (int) (Mth.clamp(deltaMovement.x, -3.9, 3.9) * 8000.0);
        ya = (int) (Mth.clamp(deltaMovement.y, -3.9, 3.9) * 8000.0);
        za = (int) (Mth.clamp(deltaMovement.z, -3.9, 3.9) * 8000.0);
    }

    public int getId() {
        return id;
    }

    public double getXa() {
        return xa / 8000.0;
    }

    public double getYa() {
        return ya / 8000.0;
    }

    public double getZa() {
        return za / 8000.0;
    }
}
