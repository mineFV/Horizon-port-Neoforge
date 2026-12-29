package net.minecraft.world.level.block;

/** The stand-in for the game's SuspiciousEffectHolder, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface SuspiciousEffectHolder {
    static net.minecraft.world.level.block.SuspiciousEffectHolder tryGet(net.minecraft.world.level.ItemLike p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SuspiciousEffectHolder.tryGet");
    }

    static java.util.List<net.minecraft.world.level.block.SuspiciousEffectHolder> getAllEffectHolders() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SuspiciousEffectHolder.getAllEffectHolders");
    }

    net.minecraft.world.item.component.SuspiciousStewEffects getSuspiciousEffects();
}
