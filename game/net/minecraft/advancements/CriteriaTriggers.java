package net.minecraft.advancements;

import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.advancements.critereon.EffectsChangedTrigger;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.SummonedEntityTrigger;
import net.minecraft.advancements.critereon.UsingItemTrigger;

/** The stand-in for the game's CriteriaTriggers: the triggers of its advancements a mod names, each saying itself what Horizon hears of it. */
public class CriteriaTriggers {
    public static final ConsumeItemTrigger CONSUME_ITEM = new ConsumeItemTrigger();
    public static final EffectsChangedTrigger EFFECTS_CHANGED = new EffectsChangedTrigger();
    public static final ItemUsedOnLocationTrigger ITEM_USED_ON_BLOCK = new ItemUsedOnLocationTrigger();
    public static final SummonedEntityTrigger SUMMONED_ENTITY = new SummonedEntityTrigger();
    public static final UsingItemTrigger USING_ITEM = new UsingItemTrigger();

    public CriteriaTriggers() {}
}
