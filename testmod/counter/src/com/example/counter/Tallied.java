package com.example.counter;

import com.mojang.serialization.Codec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** What is attached to a player who uses a tally in the air: how many times they did, kept through their death, and how last, which isn't. */
public final class Tallied {
    private Tallied() {}

    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Counter.MODID);

    static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TIMES = TYPES.register("times", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> LAST = TYPES.register("last", () -> AttachmentType.builder(() -> "never").serialize(Codec.STRING).build());

    static void again(Player player, String how) {
        player.setData(TIMES, player.getData(TIMES) + 1);
        player.setData(LAST, how);
    }
}
