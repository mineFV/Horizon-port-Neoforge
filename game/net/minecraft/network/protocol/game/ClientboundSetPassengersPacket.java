package net.minecraft.network.protocol.game;

import net.minecraft.world.entity.Entity;

/** The stand-in for the game's ClientboundSetPassengersPacket: who rides an entity, which Horizon tells its clients itself. */
public class ClientboundSetPassengersPacket implements net.minecraft.network.protocol.Packet<ClientGamePacketListener> {
    private final int vehicle;
    private final int[] passengers;

    public ClientboundSetPassengersPacket(Entity vehicle) {
        this.vehicle = vehicle.getId();
        java.util.List<Entity> riders = vehicle.getPassengers();
        passengers = new int[riders.size()];
        for (int i = 0; i < passengers.length; i++) passengers[i] = riders.get(i).getId();
    }

    public int[] getPassengers() {
        return passengers;
    }

    public int getVehicle() {
        return vehicle;
    }
}
