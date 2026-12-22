package net.minecraft.world.food;

/** The stand-in for the game's FoodProperties: what a stack is as food, its values given (HorizonFoods; observed: FoodProbe). */
@SuppressWarnings("rawtypes")
public record FoodProperties(int nutrition, float saturation, boolean canAlwaysEat, float eatSeconds, java.util.Optional<net.minecraft.world.item.ItemStack> usingConvertsTo, java.util.List effects) {
    /** Observed: twenty ticks a second, cut to a whole one. */
    public int eatDurationTicks() {
        return (int) (eatSeconds * 20.0F);
    }
}
