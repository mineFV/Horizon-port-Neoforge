package net.minecraft.world.level.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.HorizonText;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Not the game's: the two events whose listeners change a list (HorizonEvents): what of it stays as Horizon has it is told by its place, "=3", so that nothing of it is lost on the way. */
final class HorizonTold {
    private HorizonTold() {}

    /** A stack's lines, each as Horizon saves a text ("lines"); those the mod leaves, in their order: "=n", or a text's JSON. */
    static ListTag tooltip(CompoundTag about) {
        ListTag said = about.getList("lines", Tag.TAG_COMPOUND);
        List<Component> was = new ArrayList<>();
        List<String> before = new ArrayList<>();
        for (int i = 0; i < said.size(); i++) {
            Component line = ComponentSerialization.CODEC.parse(NbtOps.INSTANCE, said.getCompound(i).get("line")).result().orElse(Component.literal(said.getCompound(i).getString("plain")));
            was.add(line);
            before.add(HorizonText.json(line));
        }
        List<Component> lines = new ArrayList<>(was);
        ItemStack stack = ItemStack.parseOptional(HorizonBridge.REGISTRIES, about.getCompound("stack"));
        TooltipFlag flag = about.getBoolean("advanced") ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
        Player player = net.minecraft.client.Minecraft.getInstance().player;
        HorizonEvents.send(new ItemTooltipEvent(stack, player, lines, flag, Item.TooltipContext.of(player == null ? null : player.level())));
        ListTag out = new ListTag();
        for (Component line : lines) {
            int at = -1;
            for (int i = 0; i < was.size(); i++) if (was.get(i) == line) at = i;
            String json = HorizonText.json(line);
            out.add(StringTag.valueOf(at >= 0 && before.get(at).equals(json) ? "=" + at : json));
        }
        return out;
    }

    /** What one leaves as they die: each a stack, where it is and how it goes ("drops"); those the mod leaves: "was", its place, or the same said of another. */
    static void drops(LivingEntity dies, DamageSource source, CompoundTag about, CompoundTag out) {
        ListTag said = about.getList("drops", Tag.TAG_COMPOUND);
        List<ItemEntity> was = new ArrayList<>();
        List<ItemStack> before = new ArrayList<>();
        for (int i = 0; i < said.size(); i++) {
            CompoundTag one = said.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(HorizonBridge.REGISTRIES, one.getCompound("stack"));
            ItemEntity item = new ItemEntity(dies.level(), one.getDouble("x"), one.getDouble("y"), one.getDouble("z"), stack, one.getDouble("mx"), one.getDouble("my"), one.getDouble("mz"));
            item.setPickUpDelay(one.getInt("delay"));
            was.add(item);
            before.add(stack.copy());
        }
        LivingDropsEvent event = new LivingDropsEvent(dies, source, new ArrayList<>(was), about.getBoolean("hit"));
        HorizonEvents.send(event);
        out.putBoolean("cancelled", event.isCanceled());
        ListTag left = new ListTag();
        for (ItemEntity item : event.getDrops()) {
            CompoundTag one = new CompoundTag();
            int at = -1;
            for (int i = 0; i < was.size(); i++) if (was.get(i) == item) at = i;
            if (at >= 0 && ItemStack.matches(before.get(at), item.getItem())) {
                one.putInt("was", at);
            } else {
                if (item.getItem().isEmpty()) continue;
                one.put("stack", item.getItem().save(HorizonBridge.REGISTRIES));
                one.putDouble("x", item.getX());
                one.putDouble("y", item.getY());
                one.putDouble("z", item.getZ());
                one.putDouble("mx", item.getDeltaMovement().x);
                one.putDouble("my", item.getDeltaMovement().y);
                one.putDouble("mz", item.getDeltaMovement().z);
                one.putInt("delay", 10);
            }
            left.add(one);
        }
        out.put("drops", left);
    }
}
