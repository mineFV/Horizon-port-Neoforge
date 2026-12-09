package horizonneo.probe;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.holdersets.AnyHolderSet;

/**
 * A tool's component as Mekanism's tools make theirs: a rule denying a tag's drops, one for every block (NeoForge's
 * AnyHolderSet over the blocks' lookup), and what of them can be asked without the server's tags' contents.
 */
final class ToolProbe {
    private ToolProbe() {}

    static void run() {
        TagKey<Block> tag = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("horizonprobe", "tool_tag"));
        p("tool rule", () -> {
            Tool.Rule rule = Tool.Rule.deniesDrops(tag);
            return rule.speed() + " " + rule.correctForDrops() + " " + rule.blocks().unwrapKey() + " " + (rule.blocks() == BuiltInRegistries.BLOCK.getOrCreateTag(tag)) + " "
                    + rule.blocks().getClass().getName() + " " + (((HolderSet.Named) rule.blocks()).key() == tag);
        });
        p("tool lookup", () -> {
            var lookup = BuiltInRegistries.BLOCK.asLookup();
            var any = new AnyHolderSet<>(lookup);
            return (lookup == BuiltInRegistries.BLOCK.asLookup()) + " " + (BuiltInRegistries.BLOCK.holderOwner() == lookup) + " " + (any.registryLookup() == lookup) + " "
                    + any.equals(new AnyHolderSet<>(lookup)) + " " + (any.hashCode() == new AnyHolderSet<>(lookup).hashCode());
        });
        p("tool", () -> {
            var any = new AnyHolderSet<>(BuiltInRegistries.BLOCK.asLookup());
            Tool tool = new Tool(List.of(Tool.Rule.deniesDrops(tag), new Tool.Rule(any, Optional.empty(), Optional.of(true))), 1.0F, 0);
            Tool same = new Tool(List.of(Tool.Rule.deniesDrops(tag), new Tool.Rule(any, Optional.empty(), Optional.of(true))), 1.0F, 0);
            return tool.rules().size() + " " + tool.defaultMiningSpeed() + " " + tool.damagePerBlock() + " " + tool.equals(same) + " " + (tool.hashCode() == same.hashCode()) + " "
                    + BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(net.minecraft.core.component.DataComponents.TOOL);
        });
        p("armour equip sound", () -> {
            var sound = net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GENERIC;
            return sound.value().getLocation() + " " + sound.value().getRange(1.0F) + " " + sound.value().getRange(2.0F) + " " + sound.unwrapKey() + " " + sound.kind() + " "
                    + sound.isBound() + " " + sound.getRegisteredName();
        });
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
