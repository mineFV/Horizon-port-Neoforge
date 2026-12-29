package net.minecraft.network.protocol;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;

/** Not the game's: the game's packets a mod sends by itself, done as Horizon does them; any other it tells its clients of its own accord. */
public final class HorizonPackets {
    private HorizonPackets() {}

    /** How a text goes to Horizon. */
    public static String text(Component text) {
        return Component.Serializer.toJson(text, net.minecraft.core.HorizonAccess.INSTANCE);
    }

    private static void titles(ServerPlayer to, String what) {
        net.minecraft.world.level.HorizonAsk.ask("titles " + to.horizonKey() + " " + what);
    }

    public static void sent(Packet<?> packet, ServerPlayer to) {
        if (packet instanceof ClientboundSetTitleTextPacket one) titles(to, "title " + text(one.text()));
        else if (packet instanceof ClientboundSetSubtitleTextPacket one) titles(to, "subtitle " + text(one.text()));
        else if (packet instanceof ClientboundSetActionBarTextPacket one) titles(to, "bar " + text(one.text()));
        else if (packet instanceof ClientboundSetTitlesAnimationPacket one) titles(to, "times " + one.getFadeIn() + " " + one.getStay() + " " + one.getFadeOut());
        else if (packet instanceof ClientboundClearTitlesPacket one) titles(to, "clear " + one.shouldResetTimes());
        else if (packet instanceof ClientboundSetEntityMotionPacket one && one.getId() == to.getId()) to.setDeltaMovement(one.getXa(), one.getYa(), one.getZa());
    }
}
