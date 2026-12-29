package net.minecraft.world.scores;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The stand-in for the game's Team: whom one plays with. */
public abstract class Team {
    public Team() {}

    public boolean isAlliedTo(Team other) {
        return other != null && this == other;
    }

    public abstract String getName();

    public abstract MutableComponent getFormattedName(Component formattedName);

    public abstract boolean canSeeFriendlyInvisibles();

    public abstract boolean isAllowFriendlyFire();

    public abstract ChatFormatting getColor();

    public abstract java.util.Collection<String> getPlayers();
}
