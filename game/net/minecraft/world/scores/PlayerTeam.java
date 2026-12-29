package net.minecraft.world.scores;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The stand-in for the game's PlayerTeam: one of Horizon's teams (TeamRef), one object for each: whether its own may hurt each other, its colour. What Horizon says of none refuses: its name, who is of it. */
public class PlayerTeam extends Team {
    private final Scoreboard scoreboard;
    private final String horizonKey;
    /** Known once it was asked for by it. */
    String horizonName;

    /** Not the game's: by what Horizon knows it by. */
    PlayerTeam(Scoreboard scoreboard, String horizonKey) {
        this.scoreboard = scoreboard;
        this.horizonKey = horizonKey;
    }

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    private String[] facts() {
        String said = net.minecraft.world.level.HorizonAsk.ask("team is " + horizonKey);
        if (said == null || said.equals("-")) throw new IllegalStateException("no world knows the team " + horizonKey);
        return said.split(" ");
    }

    @Override
    public String getName() {
        if (horizonName == null) throw net.minecraft.HorizonRefused.of("the name of a team found by one of its own");
        return horizonName;
    }

    @Override
    public MutableComponent getFormattedName(Component formattedName) {
        MutableComponent all = Component.empty().append(formattedName);
        ChatFormatting color = getColor();
        return color == ChatFormatting.RESET ? all : all.withStyle(color);
    }

    @Override
    public boolean isAllowFriendlyFire() {
        return facts()[0].equals("true");
    }

    @Override
    public boolean canSeeFriendlyInvisibles() {
        throw net.minecraft.HorizonRefused.of("whether a team sees its own who are invisible");
    }

    @Override
    public ChatFormatting getColor() {
        String color = facts()[1];
        ChatFormatting found = color.equals("-") ? null : ChatFormatting.getByName(color);
        return found == null ? ChatFormatting.RESET : found;
    }

    @Override
    public java.util.Collection<String> getPlayers() {
        throw net.minecraft.HorizonRefused.of("who is of a team");
    }
}
