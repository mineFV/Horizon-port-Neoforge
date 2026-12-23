package net.neoforged.neoforge.items.wrapper;

import net.minecraft.world.entity.player.Inventory;

/** The stand-in for NeoForge's PlayerInvWrapper: all a player has: their 36 slots, what they wear, their other hand (observed). */
public class PlayerInvWrapper extends CombinedInvWrapper {
    public PlayerInvWrapper(Inventory inv) {
        super(new PlayerMainInvWrapper(inv), new PlayerArmorInvWrapper(inv), new PlayerOffhandInvWrapper(inv));
    }
}
