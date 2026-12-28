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
import net.minecraft.client.renderer.entity.HorizonMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * Not the game's: what the mod draws over a body, a player's or a mob's that wears armour (its layers over the game's own, given on EntityRenderersEvent.AddLayers): what they wear of it. Horizon draws the body and
 * says each frame how its parts are turned, after this has run: so each part is put by itself here, unturned and far from the others, and what is drawn near one is drawn with it there
 * (draws.rs, Worn).
 */
public final class HorizonWorn {
    private HorizonWorn() {}

    /** How far apart the parts are, in blocks. */
    public static final int APART = 64;
    private static final Map<PlayerSkin.Model, PlayerRenderer> RENDERERS = new LinkedHashMap<>();
    /** Those of the game's mobs whose renderers draw armour over them (observed: essais' explore Layers). */
    private static final List<String> CLOTHED = List.of("armor_stand", "bogged", "drowned", "giant", "husk", "piglin", "piglin_brute", "skeleton", "stray", "wither_skeleton", "zombie", "zombie_villager",
            "zombified_piglin");
    private static final Map<EntityType<?>, HorizonMobRenderer> MOBS = new LinkedHashMap<>();

    /** A body's parts, with no boxes: how they are drawn is Horizon's. */
    private static ModelPart body() {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (String name : List.of("head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg", "ear", "cloak", "left_sleeve", "right_sleeve", "left_pants", "right_pants", "jacket")) {
            parts.put(name, new ModelPart(List.of(), Map.of()));
        }
        return new ModelPart(List.of(), parts);
    }

    /** The armour of one of Horizon's mobs, as it has its boxes ("minecraft:zombie#helmet"...): for each slot a body with the parts it covers alone; null when it says nothing of them. */
    private static Map<net.minecraft.world.entity.EquipmentSlot, HumanoidModel<LivingEntity>> pieces(EntityRendererProvider.Context context, String mob) {
        Map<net.minecraft.world.entity.EquipmentSlot, HumanoidModel<LivingEntity>> all = new LinkedHashMap<>();
        Map<net.minecraft.world.entity.EquipmentSlot, String> layers = new LinkedHashMap<>();
        layers.put(net.minecraft.world.entity.EquipmentSlot.CHEST, "chestplate");
        layers.put(net.minecraft.world.entity.EquipmentSlot.LEGS, "leggings");
        layers.put(net.minecraft.world.entity.EquipmentSlot.FEET, "boots");
        layers.put(net.minecraft.world.entity.EquipmentSlot.HEAD, "helmet");
        try {
            for (Map.Entry<net.minecraft.world.entity.EquipmentSlot, String> e : layers.entrySet()) {
                ModelPart root = context.bakeLayer(new net.minecraft.client.model.geom.ModelLayerLocation(net.minecraft.resources.ResourceLocation.withDefaultNamespace(mob), e.getValue()));
                Map<String, ModelPart> parts = new LinkedHashMap<>();
                for (String part : List.of("head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg")) parts.put(part, root.hasChild(part) ? root.getChild(part) : new ModelPart(List.of(), Map.of()));
                all.put(e.getKey(), new HumanoidModel<>(new ModelPart(List.of(), parts)));
            }
        } catch (UnsupportedOperationException e) {
            com.mojang.logging.LogUtils.getLogger().warn("the mod's plain armour isn't drawn over a " + mob + ": " + net.minecraft.HorizonRefused.why(e));
            return null;
        }
        return all;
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
        MOBS.clear();
        for (String name : net.neoforged.neoforge.registries.HorizonRegistries.entityTypesGiven() ? CLOTHED : List.<String>of()) {
            EntityType<?> type = net.neoforged.neoforge.registries.HorizonRegistries.knownEntityType("minecraft:" + name);
            if (type == null) continue;
            HorizonMobRenderer renderer = new HorizonMobRenderer(context, new HumanoidModel<>(body()));
            HumanoidArmorLayer<LivingEntity, HumanoidModel<LivingEntity>, HumanoidModel<LivingEntity>> armour = new HumanoidArmorLayer<>(renderer, new HumanoidModel<>(body()), new HumanoidModel<>(body()),
                    context.getModelManager());
            if (!name.equals("armor_stand")) armour.horizonPieces = pieces(context, name);
            renderer.addLayer(armour);
            MOBS.put(type, renderer);
        }
        post.accept(new EntityRenderersEvent.AddLayers(new LinkedHashMap<>(MOBS), new LinkedHashMap<>(RENDERERS), context));
    }

    /** The renderer of a mob; of one that a later game than the mod's has, any that wears armour; null for one of the mod's. */
    public static HorizonMobRenderer renderer(LivingEntity mob) {
        HorizonMobRenderer own = MOBS.get(mob.getType());
        return own != null || !EntityType.getKey(mob.getType()).getNamespace().equals("minecraft") ? own : MOBS.values().stream().findFirst().orElse(null);
    }

    /** The renderer of a player, whose arms are Horizon's to say: the wide ones' until it does. */
    public static PlayerRenderer renderer() {
        return RENDERERS.get(slim ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE);
    }

    private static boolean slim;

    /** The parts of a body, what is over each with it. */
    private static ModelPart[][] parts(HumanoidModel<?> of) {
        if (!(of instanceof PlayerModel<?> player)) return new ModelPart[][] {{of.head, of.hat}, {of.body}, {of.rightArm}, {of.leftArm}, {of.rightLeg}, {of.leftLeg}};
        return new ModelPart[][] {{of.head, of.hat, player.ear}, {of.body, player.jacket, player.cloak}, {of.rightArm, player.rightSleeve}, {of.leftArm, player.leftSleeve}, {of.rightLeg, player.rightPants},
                {of.leftLeg, player.leftPants}};
    }

    private static final String[][] NAMES = {{"head", "hat"}, {"body", "jacket"}, {"right_arm", "right_sleeve"}, {"left_arm", "left_sleeve"}, {"right_leg", "right_pants"}, {"left_leg", "left_pants"}};

    /** Whether a body's parts are put where they are drawn over here: how it moves changes nothing of that. */
    public static boolean posed(HumanoidModel<?> model) {
        return posing != null && posing == model;
    }

    private static HumanoidModel<?> posing;

    /**
     * Drawn: what the mod adds over them now, near each part; then, two places further, what it draws in the place of their right and of their left arm as they see it (RenderArmEvent). Its answer:
     * the parts of their own body the mod hides under it, a comma between, a semicolon, and which arms it draws itself (null when it has nothing to add).
     */
    public static String worn(LocalPlayer player, boolean slimArms, float partialTick, Consumer<Event> post) {
        slim = slimArms;
        PlayerRenderer renderer = renderer();
        if (renderer == null || player == null) return null;
        String hidden = worn(player, renderer, renderer.horizonLayers(), partialTick, post);
        posing = renderer.getModel();
        try {
            return hidden + ";" + arms(player, renderer.getModel(), post);
        } finally {
            posing = null;
        }
    }

    /** The same over another, without arms: another player, the arms of their skin `slim` or not, or a mob. */
    public static String worn(LivingEntity other, boolean slim, float partialTick, Consumer<Event> post) {
        if (other instanceof AbstractClientPlayer player) {
            PlayerRenderer renderer = RENDERERS.get(slim ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE);
            return renderer == null ? null : worn(player, renderer, renderer.horizonLayers(), partialTick, post) + ";";
        }
        HorizonMobRenderer renderer = renderer(other);
        return renderer == null ? null : worn(other, renderer, renderer.horizonLayers(), partialTick, post) + ";";
    }

    private static <T extends LivingEntity, M extends HumanoidModel<T>> String worn(T entity, LivingEntityRenderer<T, M> renderer, List<RenderLayer<T, M>> layers, float partialTick, Consumer<Event> post) {
        posing = renderer.getModel();
        try {
            return drawn(entity, renderer, layers, partialTick, post);
        } finally {
            posing = null;
        }
    }

    private static <T extends LivingEntity, M extends HumanoidModel<T>> String drawn(T player, LivingEntityRenderer<T, M> renderer, List<RenderLayer<T, M>> layers, float partialTick, Consumer<Event> post) {
        M model = renderer.getModel();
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
            for (int i = 0; i < Math.min(parts[k].length, NAMES[k].length); i++) if (!parts[k][i].visible) hidden.append(hidden.isEmpty() ? "" : ",").append(NAMES[k][i]);
        }
        for (RenderLayer<T, M> layer : layers) {
            layer.render(new PoseStack(), HorizonPainter.CLIENT, light, player, 0.0F, 0.0F, partialTick, player.tickCount + partialTick, 0.0F, 0.0F);
        }
        HorizonPainter.CLIENT.endBatch();
        post.accept(new RenderLivingEvent.Post<>(player, renderer, partialTick, new PoseStack(), HorizonPainter.CLIENT, light));
        HorizonPainter.CLIENT.endBatch();
        return hidden.toString();
    }

    private static String arms(LocalPlayer player, PlayerModel<AbstractClientPlayer> model, Consumer<Event> post) {
        StringBuilder own = new StringBuilder();
        ModelPart[][] parts = parts(model);
        int light = 0xF000F0;
        model.setAllVisible(true);
        for (boolean right : new boolean[] {true, false}) {
            for (ModelPart part : parts[right ? 2 : 3]) part.setPos((right ? 7 : 8) * APART * 16.0F, 0.0F, 0.0F);
            net.neoforged.neoforge.client.event.RenderArmEvent event = new net.neoforged.neoforge.client.event.RenderArmEvent(new PoseStack(), HorizonPainter.CLIENT, light, player,
                    right ? net.minecraft.world.entity.HumanoidArm.RIGHT : net.minecraft.world.entity.HumanoidArm.LEFT);
            post.accept(event);
            HorizonPainter.CLIENT.endBatch();
            if (event.isCanceled()) own.append(right ? "right," : "left,");
        }
        return own.toString();
    }
}
