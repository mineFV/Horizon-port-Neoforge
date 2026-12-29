package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HorizonFacts;
import net.minecraft.world.entity.HorizonStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The stand-in for the game's RemotePlayer: another player a client sees: who they are, how they are and what they wear, as Horizon's client has it of them. */
public class RemotePlayer extends AbstractClientPlayer {
    private static final Map<Integer, RemotePlayer> SEEN = new HashMap<>();
    private final GameProfile profile;
    private final Map<EquipmentSlot, HorizonStack> has = new HashMap<>();
    private int number = -1;

    public RemotePlayer(ClientLevel clientLevel, GameProfile gameProfile) {
        this.profile = gameProfile;
    }

    /** Not the game's: the player Horizon says that of: the one whose client it is, or another. */
    public static AbstractClientPlayer horizonOf(HorizonFacts facts) {
        LocalPlayer own = Minecraft.getInstance().player;
        if (own != null && own.getUUID().equals(facts.uuid)) return own;
        RemotePlayer seen = SEEN.get(facts.id);
        if (seen == null || !seen.getUUID().equals(facts.uuid)) {
            seen = new RemotePlayer(ClientLevel.HORIZON, new GameProfile(facts.uuid, facts.name()));
            seen.number = facts.id;
            SEEN.put(facts.id, seen);
        }
        return seen;
    }

    /** Asked of by their number: a client knows no one by their UUID. */
    @Override
    public String horizonKey() {
        return Integer.toString(number);
    }

    @Override
    public boolean horizonThere() {
        return number >= 0;
    }

    @Override
    public UUID getUUID() {
        return profile.getId();
    }

    @Override
    public GameProfile getGameProfile() {
        return profile;
    }

    @Override
    public Component getName() {
        return Component.literal(profile.getName());
    }

    @Override
    public Level level() {
        return ClientLevel.HORIZON;
    }

    /** What they wear and hold: all a client knows of what they have. */
    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        if (!horizonThere()) return super.getItemBySlot(slot);
        HorizonStack there = has.get(slot);
        if (there == null) {
            String where = horizonKey() + " " + slot.getName();
            there = new HorizonStack("equipment " + where, "equip " + where);
            has.put(slot, there);
        }
        return there.get();
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return List.of(getItemBySlot(EquipmentSlot.FEET), getItemBySlot(EquipmentSlot.LEGS), getItemBySlot(EquipmentSlot.CHEST), getItemBySlot(EquipmentSlot.HEAD));
    }

    /** Observed: hurt here, whatever by; what comes of it is its server's. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return true;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        super.lerpMotion(x, y, z);
    }

    @Override
    public void sendSystemMessage(Component component) {
        super.sendSystemMessage(component);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public boolean shouldRenderAtSqrDistance(double a0) {
        return super.shouldRenderAtSqrDistance(a0);
    }
}
