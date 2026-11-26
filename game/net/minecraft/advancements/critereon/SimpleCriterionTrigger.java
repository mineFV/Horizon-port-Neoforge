package net.minecraft.advancements.critereon;

/**
 * The stand-in for the game's SimpleCriterionTrigger: made as the game makes it (its constructor only makes the
 * empty map of its players' listeners, which nothing here adds to); triggering it refuses, players' advancements
 * not being modelled.
 */
public abstract class SimpleCriterionTrigger<T extends SimpleCriterionTrigger.SimpleInstance> implements net.minecraft.advancements.CriterionTrigger {
    public SimpleCriterionTrigger() {}

    protected void trigger(net.minecraft.server.level.ServerPlayer player, java.util.function.Predicate<T> predicate) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.SimpleCriterionTrigger.trigger");
    }

    /** The stand-in for the game's SimpleCriterionTrigger.SimpleInstance: the player a criterion asks about. */
    public interface SimpleInstance extends net.minecraft.advancements.CriterionTriggerInstance {
        java.util.Optional<ContextAwarePredicate> player();
    }
}
