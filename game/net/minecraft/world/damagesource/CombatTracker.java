package net.minecraft.world.damagesource;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's CombatTracker: the harms one took lately, and what is told of its death, after Horizon's game/combat.rs (MIT; compared: probe/MindProbe). */
public class CombatTracker {
    public static final int RESET_DAMAGE_STATUS_TIME = 100;
    public static final int RESET_COMBAT_STATUS_TIME = 300;
    private final List<CombatEntry> entries = new ArrayList<>();
    private final LivingEntity mob;
    private int lastDamageTime;
    private int combatStartTime;
    private int combatEndTime;
    private boolean inCombat;
    private boolean takingDamage;

    public CombatTracker(LivingEntity mob) {
        this.mob = mob;
    }

    public void recordDamage(DamageSource source, float damage) {
        recordDamage(source, damage, mob.isAlive());
    }

    /** Not the game's: of one whose health Horizon has taken already, which the game does once it is noted (LivingEntity.horizonHarmed). */
    public void horizonRecord(DamageSource source, float damage) {
        recordDamage(source, damage, true);
    }

    private void recordDamage(DamageSource source, float damage, boolean alive) {
        recheckStatus(alive);
        entries.add(new CombatEntry(source, damage, FallLocation.getCurrentFallLocation(mob), mob.horizonField_fallDistance()));
        lastDamageTime = mob.tickCount;
        takingDamage = true;
        if (inCombat || !alive || !(source.getEntity() instanceof LivingEntity)) return;
        inCombat = true;
        combatStartTime = combatEndTime = mob.tickCount;
        mob.onEnterCombat();
    }

    private static Component told(String key, LivingEntity dead, Entity by, String withItem) {
        ItemStack held = by instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
        return !held.isEmpty() && held.has(DataComponents.CUSTOM_NAME) ? Component.translatable(withItem, dead.getDisplayName(), by.getDisplayName(), held.getDisplayName())
                : Component.translatable(key, dead.getDisplayName(), by.getDisplayName());
    }

    /** One was struck into the void, or fell to their death as another struck them. */
    public Component getFallMessage(CombatEntry combatEntry, Entity entity) {
        DamageSource by = combatEntry.source();
        if (by.is(DamageTypeTags.IS_FALL) || by.is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL)) {
            return Component.translatable(Objects.requireNonNullElse(combatEntry.fallLocation(), FallLocation.GENERIC).languageKey(), mob.getDisplayName());
        }
        Entity struck = by.getEntity();
        if (struck != null && struck != entity) return told("death.fell.assist", mob, struck, "death.fell.assist.item");
        return entity != null ? told("death.fell.finish", mob, entity, "death.fell.finish.item") : Component.translatable("death.fell.killer", mob.getDisplayName());
    }

    public Component getDeathMessage() {
        if (entries.isEmpty()) return Component.translatable("death.attack.generic", mob.getDisplayName());
        DamageSource last = entries.get(entries.size() - 1).source();
        CombatEntry fall = getMostSignificantFall();
        DeathMessageType kind = last.type().deathMessageType();
        if (kind == DeathMessageType.FALL_VARIANTS && fall != null) return getFallMessage(fall, last.getEntity());
        if (kind != DeathMessageType.INTENTIONAL_GAME_DESIGN) return last.getLocalizedDeathMessage(mob);
        String key = "death.attack." + last.getMsgId();
        return Component.translatable(key + ".message", mob.getDisplayName(), ComponentUtils.wrapInSquareBrackets(Component.translatable(key + ".link")).withStyle(INTENTIONAL_GAME_DESIGN_STYLE));
    }

    /** What it shows under the mouse isn't modelled (HoverEvent). */
    public static final Style INTENTIONAL_GAME_DESIGN_STYLE = Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://bugs.mojang.com/browse/MCPE-28723"));

    /** The harm that made one fall farthest, or that took the most from who fell. */
    public CombatEntry getMostSignificantFall() {
        CombatEntry worst = null, farthest = null;
        float most = 0.0F, far = 0.0F;
        for (int i = 0; i < entries.size(); i++) {
            CombatEntry one = entries.get(i), before = i == 0 ? null : entries.get(i - 1);
            boolean always = one.source().is(DamageTypeTags.ALWAYS_MOST_SIGNIFICANT_FALL);
            float fell = always ? Float.MAX_VALUE : one.fallDistance();
            if ((one.source().is(DamageTypeTags.IS_FALL) || always) && fell > 0.0F && (farthest == null || fell > far)) {
                farthest = i == 0 ? one : before;
                far = fell;
            }
            if (one.fallLocation() != null && (worst == null || one.damage() > most)) {
                worst = one;
                most = one.damage();
            }
        }
        return far > 5.0F && farthest != null ? farthest : most > 5.0F && worst != null ? worst : null;
    }

    public int getCombatDuration() {
        return (inCombat ? mob.tickCount : combatEndTime) - combatStartTime;
    }

    public void recheckStatus() {
        recheckStatus(mob.isAlive());
    }

    private void recheckStatus(boolean alive) {
        if (!takingDamage || alive && mob.tickCount - lastDamageTime <= (inCombat ? RESET_COMBAT_STATUS_TIME : RESET_DAMAGE_STATUS_TIME)) return;
        boolean fought = inCombat;
        takingDamage = inCombat = false;
        combatEndTime = mob.tickCount;
        if (fought) mob.onLeaveCombat();
        entries.clear();
    }
}
