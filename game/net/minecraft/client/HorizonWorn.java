package net.minecraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.HorizonPainter;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * Not the game's: what the mod draws over a player's body (its layers over the game's own, given on EntityRenderersEvent.AddLayers): what they wear of it. Horizon draws the body and
 * says each frame how its parts are turned, after this has run: so each part is put by itself here, unturned and far from the others, and what is drawn near one is drawn with it there
 * (draws.rs, Worn).
 */
public final class HorizonWorn {
    private HorizonWorn() {}

    /** How far apart the parts are, in blocks. */
    public static final int APART = 64;
    private static final Map<PlayerSkin.Model, PlayerRenderer> RENDERERS = new LinkedHashMap<>();

    /** A body's parts, with no boxes: how they are drawn is Horizon's. */
    private static ModelPart body() {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (String name : List.of("head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg", "ear", "cloak", "left_sleeve", "right_sleeve", "left_pants", "right_pants", "jacket")) {
            parts.put(name, new ModelPart(List.of(), Map.of()));
        }
        return new ModelPart(List.of(), parts);
    }

    /** The players' renderers, one for each kind of arms, and what the mod adds to them, asked once its client's files are read. */
    static void load(EntityRendererProvider.Context context, Consumer<Event> post) {
        RENDERERS.clear();
        for (PlayerSkin.Model arms : PlayerSkin.Model.values()) {
            PlayerRenderer renderer = PlayerRenderer.horizonOf(context, new PlayerModel<>(body(), arms == PlayerSkin.Model.SLIM));
            renderer.addLayer(new HumanoidArmorLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>, HumanoidModel<AbstractClientPlayer>>(renderer, new HumanoidModel<>(body()),
                    new HumanoidModel<>(body()), context.getModelManager()));
            RENDERERS.put(arms, renderer);
        }
        post.accept(new EntityRenderersEvent.AddLayers(Map.of(), new LinkedHashMap<>(RENDERERS), context));
    }

    /** The renderer of a player, whose arms are Horizon's to say: the wide ones' until it does. */
    public static PlayerRenderer renderer() {
        return RENDERERS.get(slim ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE);
    }

    private static boolean slim;

    /** The parts of a body, what is over each with it. */
    private static ModelPart[][] parts(HumanoidModel<?> of) {
        PlayerModel<?> player = (PlayerModel<?>) of;
        return new ModelPart[][] {{of.head, of.hat, player.ear}, {of.body, player.jacket, player.cloak}, {of.rightArm, player.rightSleeve}, {of.leftArm, player.leftSleeve}, {of.rightLeg, player.rightPants},
                {of.leftLeg, player.leftPants}};
    }

    private static final String[][] NAMES = {{"head", "hat"}, {"body", "jacket"}, {"right_arm", "right_sleeve"}, {"left_arm", "left_sleeve"}, {"right_leg", "right_pants"}, {"left_leg", "left_pants"}};

    /** Whether a body's parts are put where they are drawn over here: how it moves changes nothing of that. */
    public static boolean posed(HumanoidModel<?> model) {
        PlayerRenderer renderer = renderer();
        return posing && renderer != null && renderer.getModel() == model;
    }

    private static boolean posing;

    /**
     * Drawn: what the mod adds over them now, near each part; then, two places further, what it draws in the place of their right and of their left arm as they see it (RenderArmEvent). Its answer:
     * the parts of their own body the mod hides under it, a comma between, a semicolon, and which arms it draws itself (null when it has nothing to add).
     */
    public static String worn(LocalPlayer player, boolean slimArms, float partialTick, Consumer<Event> post) {
        slim = slimArms;
        PlayerRenderer renderer = renderer();
        if (renderer == null || player == null) return null;
        posing = true;
        try {
            return drawn(player, renderer, partialTick, post);
        } finally {
            posing = false;
        }
    }

    private static String drawn(LocalPlayer player, PlayerRenderer renderer, float partialTick, Consumer<Event> post) {
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        model.setAllVisible(true);
        model.young = model.riding = model.crouching = false;
        model.attackTime = model.swimAmount = 0.0F;
        ModelPart[][] parts = parts(model);
        for (int k = 0; k < parts.length; k++) {
            for (ModelPart part : parts[k]) {
                part.setPos((k + 1) * APART * 16.0F, 0.0F, 0.0F);
                part.setRotation(0.0F, 0.0F, 0.0F);
            }
        }
        int light = 0xF000F0;
        post.accept(new RenderLivingEvent.Pre<>(player, renderer, partialTick, new PoseStack(), HorizonPainter.CLIENT, light));
        StringBuilder hidden = new StringBuilder();
        for (int k = 0; k < parts.length; k++) {
            for (int i = 0; i < NAMES[k].length; i++) if (!parts[k][i].visible) hidden.append(hidden.isEmpty() ? "" : ",").append(NAMES[k][i]);
        }
        for (RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> layer : renderer.horizonLayers()) {
            layer.render(new PoseStack(), HorizonPainter.CLIENT, light, player, 0.0F, 0.0F, partialTick, player.tickCount + partialTick, 0.0F, 0.0F);
        }
        HorizonPainter.CLIENT.endBatch();
        post.accept(new RenderLivingEvent.Post<>(player, renderer, partialTick, new PoseStack(), HorizonPainter.CLIENT, light));
        HorizonPainter.CLIENT.endBatch();
        hidden.append(';');
        model.setAllVisible(true);
        for (boolean right : new boolean[] {true, false}) {
            for (ModelPart part : parts[right ? 2 : 3]) part.setPos((right ? 7 : 8) * APART * 16.0F, 0.0F, 0.0F);
            net.neoforged.neoforge.client.event.RenderArmEvent event = new net.neoforged.neoforge.client.event.RenderArmEvent(new PoseStack(), HorizonPainter.CLIENT, light, player,
                    right ? net.minecraft.world.entity.HumanoidArm.RIGHT : net.minecraft.world.entity.HumanoidArm.LEFT);
            post.accept(event);
            HorizonPainter.CLIENT.endBatch();
            if (event.isCanceled()) hidden.append(right ? "right," : "left,");
        }
        return hidden.toString();
    }
}
