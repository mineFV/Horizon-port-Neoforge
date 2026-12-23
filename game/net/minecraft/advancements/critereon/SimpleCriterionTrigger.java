package net.minecraft.advancements.critereon;

/**
 * The stand-in for the game's SimpleCriterionTrigger: made as the game makes it (its constructor only makes the
 * empty map of its players' listeners, which nothing here adds to). Triggering one of a mod's does nothing, as in a game where no
 * advancement listens to it: those that would aren't in the package (its README names them). The game's own is Horizon's to trigger, and refuses.
 */
public abstract class SimpleCriterionTrigger<T extends SimpleCriterionTrigger.SimpleInstance> implements net.minecraft.advancements.CriterionTrigger {
    public SimpleCriterionTrigger() {}

    protected void trigger(net.minecraft.server.level.ServerPlayer player, java.util.function.Predicate<T> predicate) {
        if (getClass().getName().startsWith("net.minecraft.")) throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.SimpleCriterionTrigger.trigger");
    }

    /** The stand-in for the game's SimpleCriterionTrigger.SimpleInstance: the player a criterion asks about. */
    public interface SimpleInstance extends net.minecraft.advancements.CriterionTriggerInstance {
        java.util.Optional<ContextAwarePredicate> player();
    }
}
