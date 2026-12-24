package net.minecraft.network.chat;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.HorizonAsk;

/** Not the game's: what a player's client says of a stack of the game's, or of another mod's ("itemlines"): a line of JSON for each. A mod's own say it themselves (Item.appendHoverText). */
public final class HorizonLines {
    private HorizonLines() {}

    /** Null for an item of a mod's own, and where no client answers. */
    public static List<Component> of(ItemStack stack, TooltipFlag flag) {
        if (stack.isEmpty() || !BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("minecraft")) return null;
        String said = HorizonAsk.ask("itemlines " + flag.isAdvanced() + " " + flag.isCreative() + " " + stack.save(HorizonAccess.INSTANCE));
        if (said == null || said.isEmpty()) return null;
        List<Component> lines = new ArrayList<>();
        for (String line : said.split("\n")) lines.add(ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(line)).getOrThrow());
        return lines;
    }
}
