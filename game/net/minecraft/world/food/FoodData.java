package net.minecraft.world.food;

import net.minecraft.world.level.HorizonAsk;

/**
 * The stand-in for the game's FoodData: how fed a player is. One of Horizon's players' is asked of it, and told it (`key`); one of
 * the mod's own (a fake player's) keeps its own (observed: essais' explore Players).
 */
public class FoodData {
    private final String key;
    private int foodLevel = 20;
    private float saturationLevel = 5.0F;
    private float exhaustionLevel;

    public FoodData() {
        this(null);
    }

    /** Not the game's: that of the player Horizon's questions name so. */
    public FoodData(String key) {
        this.key = key;
    }

    /** Horizon's own: its level, its saturation and its exhaustion ("food" and the player: a number, two floats' bits). */
    private String[] says() {
        String answer = HorizonAsk.ask("fed " + key);
        if (answer == null) throw new IllegalStateException("no world answers for how fed " + key + " is");
        return answer.split(" ");
    }

    private void tell(String what) {
        if (!net.minecraft.world.entity.HorizonEntities.did("feed " + key + " " + what)) throw new UnsupportedOperationException("Horizon doesn't change how fed a player is: " + what + " (horizon-port-neoforge)");
    }

    public int getFoodLevel() {
        return key == null ? foodLevel : Integer.parseInt(says()[0]);
    }

    public float getSaturationLevel() {
        return key == null ? saturationLevel : Float.intBitsToFloat(Integer.parseInt(says()[1]));
    }

    public float getExhaustionLevel() {
        return key == null ? exhaustionLevel : Float.intBitsToFloat(Integer.parseInt(says()[2]));
    }

    public boolean needsFood() {
        return getFoodLevel() < 20;
    }

    public void setFoodLevel(int foodLevel) {
        if (key == null) this.foodLevel = foodLevel;
        else tell("level " + foodLevel);
    }

    public void setSaturation(float saturation) {
        if (key == null) this.saturationLevel = saturation;
        else tell("saturation " + Float.floatToRawIntBits(saturation));
    }

    public void setExhaustion(float exhaustion) {
        if (key == null) this.exhaustionLevel = exhaustion;
        else tell("exhaustion " + Float.floatToRawIntBits(exhaustion));
    }

    /** Observed: 40 of it at most. */
    public void addExhaustion(float exhaustion) {
        if (key == null) this.exhaustionLevel = Math.min(exhaustionLevel + exhaustion, 40.0F);
        else tell("tire " + Float.floatToRawIntBits(exhaustion));
    }

    /** Observed: twice as much saturation as the food times its modifier, no more than what they are fed, 20 at most. */
    public void eat(int foodLevelModifier, float saturationLevelModifier) {
        float saturation = foodLevelModifier * saturationLevelModifier * 2.0F;
        if (key != null) {
            tell("eat " + foodLevelModifier + " " + Float.floatToRawIntBits(saturation));
            return;
        }
        foodLevel = Math.max(0, Math.min(foodLevelModifier + foodLevel, 20));
        saturationLevel = Math.max(0.0F, Math.min(saturation + saturationLevel, foodLevel));
    }
}
