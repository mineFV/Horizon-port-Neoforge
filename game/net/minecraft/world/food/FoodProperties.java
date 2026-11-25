package net.minecraft.world.food;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record FoodProperties(int nutrition, float saturation, boolean canAlwaysEat, float eatSeconds, java.util.Optional usingConvertsTo, java.util.List effects) {
    public FoodProperties {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.world.food.FoodProperties.<init>");
    }
}
