package net.minecraft.world.entity.animal;

/** The stand-in for the game's Cow: the type alone. */
public class Cow extends Animal {
    public Cow(net.minecraft.world.entity.EntityType<? extends Cow> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public Cow(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }

    /** The game's own animals walk in Horizon's world. */
    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        throw net.minecraft.HorizonRefused.of("the steps of the game's own animals");
    }

    /** What Horizon's own does as it is clicked is its game's. */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.animal.Cow.mobInteract");
    }
}
