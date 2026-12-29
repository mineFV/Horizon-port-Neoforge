package net.minecraft.world.scores;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.HorizonAsk;

/** The stand-in for the game's Scoreboard: Horizon's teams, by their name and by who is of them. Its objectives aren't modelled. */
public class Scoreboard {
    private final Map<String, PlayerTeam> known = new HashMap<>();

    public Scoreboard() {}

    private PlayerTeam said(String answer, String name) {
        if (answer == null || answer.equals("-")) return null;
        PlayerTeam team = known.get(answer);
        if (team == null) known.put(answer, team = new PlayerTeam(this, answer));
        if (name != null) team.horizonName = name;
        return team;
    }

    public PlayerTeam getPlayerTeam(String teamName) {
        return said(HorizonAsk.ask("team named " + teamName), teamName);
    }

    /** By a player's name, or another entity's UUID. */
    public PlayerTeam getPlayersTeam(String username) {
        return said(HorizonAsk.ask("team of " + username), null);
    }
}
