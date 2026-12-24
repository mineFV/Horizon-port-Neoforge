package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.Entity;

/** The stand-in for the game's EntityArgument: entities a player names or selects, which Horizon finds (HorizonCommands); those that aren't the kind asked, or none, it refuses itself. */
public class EntityArgument implements ArgumentType<Object> {
    private final boolean single, playersOnly;

    protected EntityArgument(boolean single, boolean playersOnly) {
        this.single = single;
        this.playersOnly = playersOnly;
    }

    public static EntityArgument entity() {
        return new EntityArgument(true, false);
    }

    public static EntityArgument entities() {
        return new EntityArgument(false, false);
    }

    public static EntityArgument player() {
        return new EntityArgument(true, true);
    }

    public static EntityArgument players() {
        return new EntityArgument(false, true);
    }

    /** Not the game's: Horizon's kind of it. */
    public String horizonKind() {
        return playersOnly ? single ? "player" : "players" : single ? "entity" : "entities";
    }

    @SuppressWarnings("unchecked")
    public static Collection<? extends Entity> getEntities(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Collection.class);
    }

    public static Entity getEntity(CommandContext<CommandSourceStack> context, String name) {
        return getEntities(context, name).iterator().next();
    }
}
