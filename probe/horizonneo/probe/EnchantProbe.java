package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** What enchants a stack: the enchantments the data have, what they go on and with, a stack's own, changed, written and read. */
final class EnchantProbe {
    private EnchantProbe() {}

    private static final List<ResourceKey<Enchantment>> KEYS = List.of(Enchantments.SHARPNESS, Enchantments.LOOTING, Enchantments.SILK_TOUCH, Enchantments.FORTUNE, Enchantments.BINDING_CURSE, Enchantments.FLAME);
    static final List<String> ITEMS = List.of("diamond_sword", "diamond_axe", "diamond_pickaxe", "iron_helmet", "bow", "stick", "book", "enchanted_book", "air");

    private static ItemStack stack(String item) {
        return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(item)));
    }

    /** An item that says it is cursed, whatever its stack's data say (registered by BlockItemProbe). */
    static final class Flaming extends net.minecraft.world.item.Item {
        Flaming() {
            super(new net.minecraft.world.item.Item.Properties());
        }

        @Override
        public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
            return enchantment.is(Enchantments.BINDING_CURSE) ? 4 : super.getEnchantmentLevel(stack, enchantment);
        }

        @Override
        public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
            ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(super.getAllEnchantments(stack, lookup));
            m.set(lookup.getOrThrow(Enchantments.BINDING_CURSE), 4);
            return m.toImmutable();
        }

        @Override
        public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
            return enchantment.is(Enchantments.FLAME);
        }
    }

    static void run() {
        HolderLookup.RegistryLookup<Enchantment> all = GameProbe.registries().lookupOrThrow(Registries.ENCHANTMENT);
        for (ResourceKey<Enchantment> key : KEYS) {
            String name = "enchantment " + key.location().getPath();
            Holder<Enchantment> holder = all.getOrThrow(key);
            Enchantment one = holder.value();
            p(name, () -> one + " " + holder + " " + one.description().getString() + " " + one.description() + " " + holder.is(key) + " " + holder.getKey() + " " + (all.getOrThrow(key) == holder));
            p(name + " numbers", () -> one.getMinLevel() + " " + one.getMaxLevel() + " " + one.getWeight() + " " + one.getAnvilCost() + " " + one.getMinCost(1) + " " + one.getMinCost(3) + " " + one.getMaxCost(1) + " " + one.getMaxCost(3));
            for (String item : ITEMS) {
                ItemStack stack = stack(item);
                p(name + " on " + item, () -> one.isSupportedItem(stack) + " " + one.isPrimaryItem(stack) + " " + one.canEnchant(stack) + " " + stack.supportsEnchantment(holder) + " " + stack.isPrimaryItemFor(holder));
            }
            p(name + " with", () -> {
                StringBuilder b = new StringBuilder();
                for (ResourceKey<Enchantment> other : KEYS) b.append(Enchantment.areCompatible(holder, all.getOrThrow(other))).append(' ');
                return b;
            });
        }
        p("enchantment unknown", () -> all.get(ResourceKey.create(Registries.ENCHANTMENT, net.minecraft.resources.ResourceLocation.parse("probe:none"))));
        for (String item : ITEMS) {
            ItemStack stack = stack(item);
            p("enchantable " + item, () -> stack.isEnchantable() + " " + stack.isEnchanted() + " " + stack.getTagEnchantments() + " " + stack.getEnchantments() + " " + stack.isBookEnchantable(stack("book")));
        }
        Holder<Enchantment> sharp = all.getOrThrow(Enchantments.SHARPNESS), loot = all.getOrThrow(Enchantments.LOOTING), curse = all.getOrThrow(Enchantments.BINDING_CURSE), flame = all.getOrThrow(Enchantments.FLAME);
        ItemEnchantments none = ItemEnchantments.EMPTY;
        p("none", () -> none.size() + " " + none.isEmpty() + " " + none.hashCode() + " " + none + " " + none.keySet() + " " + none.entrySet() + " " + none.getLevel(sharp) + " " + none.withTooltip(false) + " " + none.withTooltip(false).hashCode() + " "
                + none.equals(none.withTooltip(true)) + " " + none.equals(none.withTooltip(false)));
        p("changed", () -> {
            StringBuilder b = new StringBuilder();
            ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(none);
            for (int level : new int[] {3, 2, 0, -1, 1, 300, 255, 5}) {
                m.set(sharp, level);
                b.append(m.getLevel(sharp)).append(m.keySet().size()).append(' ');
            }
            for (int level : new int[] {3, 7, 0, -4, 900}) {
                m.upgrade(loot, level);
                m.upgrade(sharp, level);
                b.append(m.getLevel(loot)).append('/').append(m.getLevel(sharp)).append(' ');
            }
            ItemEnchantments made = m.toImmutable();
            b.append(made.size()).append(made.isEmpty()).append(made.getLevel(loot)).append(made.keySet().contains(loot)).append(' ');
            m.set(loot, 1);
            b.append("after ").append(made.getLevel(loot)).append(' ');
            m.removeIf(e -> e.is(Enchantments.LOOTING));
            b.append(m.keySet().size()).append(m.toImmutable()).append(' ').append(made.size());
            return b;
        });
        p("not changed there", () -> none.keySet().add(sharp));
        ItemEnchantments.Mutable two = new ItemEnchantments.Mutable(none.withTooltip(false));
        two.set(sharp, 2);
        ItemEnchantments one = two.toImmutable();
        p("one", () -> one + " " + (one.hashCode() == 31 * (sharp.hashCode() ^ 2)) + " " + one.equals(one.withTooltip(true)) + " " + one.withTooltip(true).equals(one.withTooltip(true)) + " " + one.entrySet().iterator().next().getIntValue() + " "
                + (one.entrySet().iterator().next().getKey() == sharp));
        DynamicOps<Tag> tags = GameProbe.registries().createSerializationContext(NbtOps.INSTANCE);
        DynamicOps<JsonElement> json = GameProbe.registries().createSerializationContext(JsonOps.INSTANCE);
        p("written", () -> ItemEnchantments.CODEC.encodeStart(tags, none) + " " + ItemEnchantments.CODEC.encodeStart(tags, one) + " " + ItemEnchantments.CODEC.encodeStart(tags, one.withTooltip(true)) + " " + ItemEnchantments.CODEC.encodeStart(json, one));
        for (String text : List.of("{}", "{'levels':{}}", "{'levels':{'minecraft:sharpness':2}}", "{'levels':{'sharpness':2},'show_in_tooltip':false}", "{'minecraft:sharpness':4}", "{'levels':{'minecraft:sharpness':0}}", "{'minecraft:sharpness':0}",
                "{'levels':{'minecraft:sharpness':256}}", "{'minecraft:sharpness':-1}", "{'levels':{'probe:none':1}}", "{'levels':3}", "{'levels':{'minecraft:sharpness':'a'}}", "{'levels':{'minecraft:sharpness':1},'show_in_tooltip':'a'}")) {
            p("read " + text, () -> ItemEnchantments.CODEC.parse(json, JsonParser.parseString(text.replace('\'', '"'))));
        }
        p("read json", () -> ItemEnchantments.CODEC.parse(json, JsonParser.parseString("{\"levels\":{\"minecraft:looting\":3},\"show_in_tooltip\":false}")));
        p("sword", () -> {
            ItemStack sword = stack("diamond_sword"), other = stack("diamond_sword");
            sword.enchant(sharp, 2);
            StringBuilder b = new StringBuilder();
            b.append(sword.isEnchanted()).append(sword.isEnchantable()).append(sword.getEnchantmentLevel(sharp)).append(sword.getEnchantmentLevel(loot)).append(' ').append(sword.getAllEnchantments(all)).append(' ');
            sword.enchant(sharp, 1);
            b.append(sword.getEnchantmentLevel(sharp)).append(' ').append(sword.save(GameProbe.registries())).append(' ').append(ItemStack.isSameItemSameComponents(sword, other)).append(' ');
            other.enchant(sharp, 2);
            b.append(ItemStack.isSameItemSameComponents(sword, other)).append(ItemStack.isSameItemSameComponents(sword, sword.copy())).append(' ');
            ItemStack read = ItemStack.parseOptional(GameProbe.registries(), (net.minecraft.nbt.CompoundTag) sword.save(GameProbe.registries()));
            b.append(ItemStack.isSameItemSameComponents(sword, read)).append(read.getEnchantmentLevel(sharp)).append(' ').append(EnchantmentHelper.getItemEnchantmentLevel(sharp, read)).append(EnchantmentHelper.getTagEnchantmentLevel(loot, read));
            return b;
        });
        p("books", () -> {
            ItemStack book = stack("enchanted_book"), plain = stack("book");
            book.enchant(sharp, 3);
            plain.enchant(sharp, 3);
            return book.save(GameProbe.registries()) + " " + book.isEnchanted() + " " + book.get(DataComponents.STORED_ENCHANTMENTS) + " " + plain.save(GameProbe.registries()) + " " + plain.isEnchanted() + " " + plain.isEnchantable();
        });
        p("curse", () -> {
            ItemStack helmet = stack("iron_helmet");
            boolean before = EnchantmentHelper.has(helmet, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
            helmet.enchant(curse, 1);
            ItemStack sword = stack("diamond_sword");
            sword.enchant(sharp, 1);
            return before + " " + EnchantmentHelper.has(helmet, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) + " " + EnchantmentHelper.has(sword, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
        });
        p("nothing enchanted", () -> {
            ItemStack stack = stack("diamond_sword");
            stack.remove(DataComponents.ENCHANTMENTS);
            stack.enchant(sharp, 1);
            return stack.isEnchanted() + " " + stack.isEnchantable() + " " + stack.getTagEnchantments() + " " + EnchantmentHelper.updateEnchantments(stack, m -> m.set(sharp, 1));
        });
        // An item with a say of its own: what asks it, and what doesn't.
        net.minecraft.world.item.Item flaming = BlockItemProbe.FLAMING.get();
        ItemStack own = new ItemStack(flaming);
        p("its own say", () -> own.getEnchantmentLevel(curse) + " " + own.getEnchantmentLevel(flame) + " " + own.getAllEnchantments(all).getLevel(curse) + " " + own.isEnchanted() + " " + own.getTagEnchantments() + " " + own.getEnchantments() + " "
                + EnchantmentHelper.getItemEnchantmentLevel(curse, own) + EnchantmentHelper.getTagEnchantmentLevel(curse, own) + " " + EnchantmentHelper.has(own, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) + " " + own.isPrimaryItemFor(flame) + " "
                + own.supportsEnchantment(flame) + " " + own.isEnchantable() + " " + own.getEnchantmentValue() + " " + flaming.isBookEnchantable(own, own) + " " + flaming.isNotReplaceableByPickAction(own, null, 0));
        p("moves the hand", () -> {
            ItemStack a = stack("bow"), b = stack("bow"), c = stack("bow"), d = stack("stick"), e = stack("stick");
            b.setDamageValue(4);
            c.enchant(sharp, 1);
            e.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("x"));
            StringBuilder s = new StringBuilder();
            for (ItemStack then : List.of(a, b, c, d, e)) for (ItemStack now : List.of(a, b, c, d, e)) {
                s.append(flaming.shouldCauseReequipAnimation(then, now, false)).append(flaming.shouldCauseReequipAnimation(then, now, true)).append(flaming.shouldCauseBlockBreakReset(then, now)).append(' ');
            }
            return s;
        });
    }
}
