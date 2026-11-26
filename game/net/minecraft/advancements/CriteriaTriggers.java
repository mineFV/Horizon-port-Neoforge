package net.minecraft.advancements;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class CriteriaTriggers {
    public static final net.minecraft.advancements.critereon.ConsumeItemTrigger CONSUME_ITEM = net.minecraft.HorizonRefused.<net.minecraft.advancements.critereon.ConsumeItemTrigger>value("net.minecraft.advancements.CriteriaTriggers.CONSUME_ITEM");
    public static final net.minecraft.advancements.critereon.EffectsChangedTrigger EFFECTS_CHANGED = net.minecraft.HorizonRefused.<net.minecraft.advancements.critereon.EffectsChangedTrigger>value("net.minecraft.advancements.CriteriaTriggers.EFFECTS_CHANGED");
    public static final net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger ITEM_USED_ON_BLOCK = net.minecraft.HorizonRefused.<net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger>value("net.minecraft.advancements.CriteriaTriggers.ITEM_USED_ON_BLOCK");
    public static final net.minecraft.advancements.critereon.SummonedEntityTrigger SUMMONED_ENTITY = net.minecraft.HorizonRefused.<net.minecraft.advancements.critereon.SummonedEntityTrigger>value("net.minecraft.advancements.CriteriaTriggers.SUMMONED_ENTITY");
    public static final net.minecraft.advancements.critereon.UsingItemTrigger USING_ITEM = net.minecraft.HorizonRefused.<net.minecraft.advancements.critereon.UsingItemTrigger>value("net.minecraft.advancements.CriteriaTriggers.USING_ITEM");
    public CriteriaTriggers() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.CriteriaTriggers.<init>");
    }
}
