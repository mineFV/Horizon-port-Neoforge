package net.minecraft.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's LockCode: the name of the item that opens a container, any when it is empty (observed: ContainerProbe). */
public record LockCode(String key) {
    public static final LockCode NO_LOCK = new LockCode("");
    public static final Codec<LockCode> CODEC = Codec.STRING.xmap(LockCode::new, LockCode::key);
    public static final String TAG_LOCK = "Lock";

    public boolean unlocksWith(ItemStack stack) {
        if (key.isEmpty()) return true;
        net.minecraft.network.chat.Component name = stack.get(DataComponents.CUSTOM_NAME);
        return name != null && key.equals(name.getString());
    }

    public void addToTag(CompoundTag tag) {
        if (!key.isEmpty()) tag.put(TAG_LOCK, StringTag.valueOf(key));
    }

    public static LockCode fromTag(CompoundTag tag) {
        return tag.contains(TAG_LOCK, Tag.TAG_STRING) ? new LockCode(tag.getString(TAG_LOCK)) : NO_LOCK;
    }
}
