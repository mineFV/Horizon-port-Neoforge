package net.minecraft.advancements.critereon;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.server.level.ServerPlayer;

/**
 * The stand-in for the game's SimpleCriterionTrigger: fired for a player, it grants the criteria of theirs that name it and that the mod's test passes (HorizonCriteria). The game's own are fired by
 * what happens in Horizon's world; what a mod fires of them itself is heard as each of their stand-ins says.
 */
public abstract class SimpleCriterionTrigger<T extends SimpleCriterionTrigger.SimpleInstance> implements CriterionTrigger<T> {
    public SimpleCriterionTrigger() {}

    protected void trigger(ServerPlayer player, Predicate<T> predicate) {
        HorizonCriteria.trigger(this, player, predicate);
    }

    /** The stand-in for the game's SimpleCriterionTrigger.SimpleInstance: the player a criterion asks about. */
    public interface SimpleInstance extends CriterionTriggerInstance {
        Optional<ContextAwarePredicate> player();
    }
}
