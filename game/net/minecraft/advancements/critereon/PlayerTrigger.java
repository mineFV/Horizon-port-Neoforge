package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** The stand-in for the game's PlayerTrigger: its criteria ask for nothing but the player (their one component). */
public class PlayerTrigger extends SimpleCriterionTrigger<PlayerTrigger.TriggerInstance> {
    public PlayerTrigger() {}

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, any -> true);
    }

    /** The stand-in for the game's PlayerTrigger.TriggerInstance. */
    public static record TriggerInstance(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").xmap(TriggerInstance::new, TriggerInstance::player).codec();
    }
}
