package net.neoforged.neoforge.items.wrapper;

import net.minecraft.world.entity.player.Inventory;

/** The stand-in for NeoForge's PlayerOffhandInvWrapper: a player's other hand. */
public class PlayerOffhandInvWrapper extends RangedWrapper {
    public PlayerOffhandInvWrapper(Inventory inv) {
        super(new InvWrapper(inv), inv.items.size() + inv.armor.size(), inv.items.size() + inv.armor.size() + inv.offhand.size());
    }
}
