package net.minecraft.network.protocol.game;

import net.minecraft.world.entity.Entity;

/** The stand-in for the game's ClientboundMoveVehiclePacket: where what a player rides is, which Horizon tells its clients itself. */
public class ClientboundMoveVehiclePacket implements net.minecraft.network.protocol.Packet<ClientGamePacketListener> {
    private final double x;
    private final double y;
    private final double z;
    private final float yRot;
    private final float xRot;

    public ClientboundMoveVehiclePacket(Entity vehicle) {
        x = vehicle.getX();
        y = vehicle.getY();
        z = vehicle.getZ();
        yRot = vehicle.getYRot();
        xRot = vehicle.getXRot();
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public float getYRot() {
        return yRot;
    }

    public float getXRot() {
        return xRot;
    }
}
