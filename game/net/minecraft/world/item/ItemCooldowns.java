package net.minecraft.world.item;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.HorizonAsk;

/** The stand-in for the game's ItemCooldowns: how long until a player may use an item again: one of Horizon's players' asked of it (`key`); a fake one's its own. */
public class ItemCooldowns {
    private final String key;
    /** When each ends, and how long it lasts, by the ticks counted here. */
    private final Map<Item, int[]> cooldowns = new HashMap<>();
    private int tickCount;

    public ItemCooldowns() {
        this(null);
    }

    /** Not the game's: that of the player Horizon's questions name so. */
    public ItemCooldowns(String key) {
        this.key = key;
    }

    private String ask(String question) {
        String answer = HorizonAsk.ask(question);
        if (answer == null) throw new IllegalStateException("no world answers: " + question);
        return answer;
    }

    private static String id(Item item) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public boolean isOnCooldown(Item item) {
        return getCooldownPercent(item, 0.0F) > 0.0F;
    }

    public float getCooldownPercent(Item item, float partialTicks) {
        // Nothing never has one.
        if (item == Items.AIR) return 0.0F;
        if (key != null) {
            if (partialTicks != 0.0F) throw new UnsupportedOperationException("a cooldown between two ticks isn't modelled (horizon-port-neoforge)");
            return Float.intBitsToFloat(Integer.parseInt(ask("cooldown " + key + " " + id(item))));
        }
        int[] one = cooldowns.get(item);
        return one == null ? 0.0F : Math.max(0.0F, Math.min(1.0F, (one[0] - (tickCount + partialTicks)) / one[1]));
    }

    public void tick() {
        tickCount++;
        cooldowns.values().removeIf(one -> one[0] <= tickCount);
    }

    public void addCooldown(Item item, int ticks) {
        if (key == null) cooldowns.put(item, new int[] {tickCount + ticks, ticks});
        else net.minecraft.world.entity.HorizonEntities.did("setcooldown " + key + " " + id(item) + " " + ticks);
    }

    public void removeCooldown(Item item) {
        if (key == null) cooldowns.remove(item);
        else net.minecraft.world.entity.HorizonEntities.did("setcooldown " + key + " " + id(item) + " 0");
    }
}
