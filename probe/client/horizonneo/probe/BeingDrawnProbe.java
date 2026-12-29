package horizonneo.probe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Random;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.gui.HorizonCanvas;
import net.minecraft.client.model.AgeableHierarchicalModel;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.WalkAnimationState;

/** What lives, drawn: turned, walking, hurt, dying, named, young, large, by each kind of model, its parts moved by animations; corner by corner to the bit. */
final class BeingDrawnProbe {
    private BeingDrawnProbe() {}

    // ---- one that is told how it is

    private static final class Thing extends PathfinderMob {
        boolean young;
        float large;
        int frozen;
        Component named;
        Pose lies;
        Direction bed;

        @SuppressWarnings("unchecked")
        private Thing() {
            super((EntityType<? extends PathfinderMob>) (EntityType<?>) EntityType.PIG, null);
        }

        @Override
        public boolean isBaby() {
            return young;
        }

        @Override
        public float getScale() {
            return large;
        }

        @Override
        public boolean isAlive() {
            return true;
        }

        @Override
        public boolean isPassenger() {
            return false;
        }

        @Override
        public boolean isSpectator() {
            return false;
        }

        @Override
        public boolean isCurrentlyGlowing() {
            return false;
        }

        @Override
        public boolean isInvisible() {
            return false;
        }

        @Override
        public int getTicksFrozen() {
            return frozen;
        }

        @Override
        public boolean isAutoSpinAttack() {
            return false;
        }

        @Override
        public Pose getPose() {
            return lies;
        }

        @Override
        public boolean hasPose(Pose pose) {
            return lies == pose;
        }

        @Override
        public Direction getBedOrientation() {
            return bed;
        }

        @Override
        public EntityDimensions getDefaultDimensions(Pose pose) {
            return EntityDimensions.scalable(0.9F, 1.4F).withEyeHeight(1.2F);
        }

        @Override
        public boolean hasCustomName() {
            return named != null;
        }

        @Override
        public Component getName() {
            return named == null ? Component.literal("thing") : named;
        }

        @Override
        public Component getDisplayName() {
            return getName();
        }
    }

    private static void set(Object of, Class<?> in, String field, Object value) {
        try {
            java.lang.reflect.Field f = in.getDeclaredField(field);
            f.setAccessible(true);
            f.set(of, value);
        } catch (NoSuchFieldException e) {
            // The stand-ins' alone, or the game's.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Made without its constructor, which wants a loader's registries. */
    private static Thing thing(Random random) {
        Thing one;
        try {
            java.lang.reflect.Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
            f.setAccessible(true);
            one = (Thing) f.get(null).getClass().getMethod("allocateInstance", Class.class).invoke(f.get(null), Thing.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        set(one, Entity.class, "horizonId", -1);
        set(one, Entity.class, "dimensions", one.getDefaultDimensions(Pose.STANDING));
        set(one, LivingEntity.class, "walkAnimation", new WalkAnimationState());
        one.young = random.nextInt(3) == 0;
        one.large = random.nextInt(3) == 0 ? 0.5F + random.nextInt(8) / 4.0F : 1.0F;
        one.setYRot(random.nextFloat() * 720 - 360);
        one.yRotO = one.getYRot();
        one.setXRot(random.nextFloat() * 180 - 90);
        one.xRotO = one.getXRot() + random.nextFloat() * 20 - 10;
        one.setYBodyRot(random.nextFloat() * 720 - 360);
        one.yBodyRotO = one.getVisualRotationYInDegrees() + random.nextFloat() * 40 - 20;
        one.setYHeadRot(one.getVisualRotationYInDegrees() + random.nextFloat() * 160 - 80);
        one.yHeadRotO = one.getYHeadRot() + random.nextFloat() * 40 - 20;
        one.tickCount = random.nextInt(5000);
        for (int i = random.nextInt(6); i > 0; i--) one.walkAnimation.update(random.nextFloat() * 1.6F, 0.4F);
        if (random.nextInt(4) == 0) one.hurtTime = 1 + random.nextInt(9);
        if (random.nextInt(4) == 0) one.deathTime = 1 + random.nextInt(19);
        if (random.nextInt(5) == 0) one.named = Component.literal(new String[] {"Dinnerbone", "Grumm", "\u00a7cDinnerbone", "someone"}[random.nextInt(4)]);
        if (random.nextInt(6) == 0) one.frozen = random.nextInt(300);
        one.lies = random.nextInt(6) == 0 ? Pose.SLEEPING : Pose.STANDING;
        if (random.nextBoolean()) one.bed = Direction.from2DDataValue(random.nextInt(4));
        one.attackAnim = random.nextFloat();
        one.oAttackAnim = random.nextFloat();
        return one;
    }

    // ---- models

    private static PartDefinition box(PartDefinition under, String name, Random random) {
        return under.addOrReplaceChild(name, CubeListBuilder.create().texOffs(random.nextInt(20), random.nextInt(20)).addBox(-2, -1 - random.nextInt(4), -2, 4, 3 + random.nextInt(4), 5),
                PartPose.offsetAndRotation(random.nextInt(9) - 4, random.nextInt(24), random.nextInt(9) - 4, random.nextInt(3) / 4.0F, 0, random.nextInt(3) / 5.0F));
    }

    private static final String[] PARTS = {"head", "body", "right_hind_leg", "left_hind_leg", "right_front_leg", "left_front_leg"};

    private static ModelPart made(Random random) {
        MeshDefinition mesh = new MeshDefinition();
        for (String part : PARTS) {
            PartDefinition one = box(mesh.getRoot(), part, random);
            if (part.equals("head")) box(box(one, "nose", random), "tip", random);
        }
        return LayerDefinition.create(mesh, 64, 32).bakeRoot();
    }

    private static void said(StringBuilder b, float... all) {
        for (float f : all) b.append(DrawProbe.bits(f)).append(' ');
    }

    private static final class Whole extends HierarchicalModel<Thing> {
        final ModelPart root;
        final StringBuilder told;

        Whole(ModelPart root, StringBuilder told) {
            this.root = root;
            this.told = told;
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void prepareMobModel(Thing entity, float limbSwing, float limbSwingAmount, float partialTick) {
            said(told.append(" prepared "), limbSwing, limbSwingAmount, partialTick);
        }

        @Override
        public void setupAnim(Thing entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            said(told.append(" set "), limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, attackTime);
            told.append(young).append(riding);
            root.getChild("head").yRot = netHeadYaw * 0.017F;
        }
    }

    private static final class Listed extends AgeableListModel<Thing> {
        final ModelPart root;

        Listed(ModelPart root, Random random) {
            super(random.nextBoolean(), random.nextInt(20) - 10, random.nextInt(20) / 4.0F, 1 + random.nextInt(8) / 4.0F, 1 + random.nextInt(8) / 4.0F, random.nextInt(40));
            this.root = root;
        }

        @Override
        protected Iterable<ModelPart> headParts() {
            return List.of(root.getChild("head"));
        }

        @Override
        protected Iterable<ModelPart> bodyParts() {
            return List.of(root.getChild("body"), root.getChild("left_hind_leg"));
        }

        @Override
        public void setupAnim(Thing entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}
    }

    private static final class Four extends QuadrupedModel<Thing> {
        Four(ModelPart root, Random random) {
            super(root, random.nextBoolean(), random.nextInt(9), random.nextInt(9), 2, 2, 24);
        }
    }

    private static final class Young extends AgeableHierarchicalModel<Thing> {
        final ModelPart root;

        Young(ModelPart root, Random random) {
            super(0.25F + random.nextInt(4) / 8.0F, random.nextInt(48));
            this.root = root;
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(Thing entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}
    }

    // ---- drawn

    /** What is drawn into it, corner by corner; the first few of each batch, and a sum of them all. */
    private static final class Written implements VertexConsumer, MultiBufferSource {
        final StringBuilder all = new StringBuilder();
        int corners;

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            all.append(" into ").append(type.mode());
            return this;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            corners++;
            all.append(" |");
            said(all, x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            all.append(r).append(',').append(g).append(',').append(b).append(',').append(a).append(' ');
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            said(all, u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            all.append(u).append('/').append(v).append(' ');
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            all.append(u).append('/').append(v).append(' ');
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            said(all, x, y, z);
            return this;
        }

        /** Every tenth corner, and all of them in a number. */
        String told() {
            String[] each = all.toString().split("\\|");
            StringBuilder b = new StringBuilder().append(corners).append(' ').append(all.toString().hashCode());
            for (int i = 0; i < each.length; i += i == 0 ? 1 : 16) b.append(" | ").append(each[i]);
            return b.toString();
        }
    }

    private static final class Layer extends RenderLayer<Thing, EntityModel<Thing>> {
        final StringBuilder told;

        Layer(RenderLayerParent<Thing, EntityModel<Thing>> of, StringBuilder told) {
            super(of);
            this.told = told;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Thing one, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            said(told.append(" layer "), limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
            told.append(packedLight).append(' ').append(DrawProbe.of(poseStack.last().pose()));
        }
    }

    private static final class Drawer extends LivingEntityRenderer<Thing, EntityModel<Thing>> {
        Drawer(EntityModel<Thing> model) {
            super(HorizonCanvas.context(), model, 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(Thing entity) {
            return ResourceLocation.parse("m:textures/a.png");
        }

        @Override
        protected boolean shouldShowName(Thing entity) {
            return false;
        }

        @Override
        protected void scale(Thing entity, PoseStack poseStack, float partialTick) {
            poseStack.scale(1.25F, 1.0F, 1.25F);
        }
    }

    private static Object drawn(int n) {
        Random random = new Random(8000 + n);
        Thing one = thing(random);
        StringBuilder told = new StringBuilder();
        ModelPart root = made(random);
        EntityModel<Thing> model = switch (n % 4) {
            case 1 -> new Listed(root, random);
            case 2 -> new Four(root, random);
            case 3 -> new Young(root, random);
            default -> new Whole(root, told);
        };
        Drawer drawer = new Drawer(model);
        drawer.addLayer(new Layer(drawer, told));
        Written into = new Written();
        PoseStack pose = new PoseStack();
        pose.translate(1.5, 2.25, -3.0);
        // No one looks: what the player's own state makes of it isn't asked.
        net.minecraft.client.player.LocalPlayer player = HorizonCanvas.minecraft().player;
        HorizonCanvas.minecraft().player = null;
        try {
            drawer.render(one, one.getYRot(), random.nextInt(9) / 8.0F, pose, into, 15728880 - random.nextInt(4) * 16);
        } finally {
            HorizonCanvas.minecraft().player = player;
        }
        return told.append(" / ").append(into.told()).append(pose.clear());
    }

    // ---- moved

    private static AnimationDefinition moves(Random random, float length) {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(length);
        if (random.nextBoolean()) b.looping();
        String[] names = {"head", "nose", "tip", "body", "root", "nobody"};
        for (int i = 1 + random.nextInt(5); i > 0; i--) {
            int what = random.nextInt(3), count = 1 + random.nextInt(5);
            Keyframe[] all = new Keyframe[count];
            float at = random.nextInt(3) / 4.0F;
            for (int k = 0; k < count; k++) {
                float x = random.nextInt(80) / 3.0F - 12, y = random.nextInt(80) / 3.0F - 12, z = random.nextInt(80) / 7.0F - 5;
                all[k] = new Keyframe(at, what == 0 ? KeyframeAnimations.posVec(x, y, z) : what == 1 ? KeyframeAnimations.degreeVec(x, y, z) : KeyframeAnimations.scaleVec(x / 9, y / 9, z / 9),
                        random.nextBoolean() ? AnimationChannel.Interpolations.LINEAR : AnimationChannel.Interpolations.CATMULLROM);
                at += random.nextInt(9) / 8.0F;
            }
            b.addAnimation(names[random.nextInt(names.length)], new AnimationChannel(what == 0 ? AnimationChannel.Targets.POSITION : what == 1 ? AnimationChannel.Targets.ROTATION : AnimationChannel.Targets.SCALE, all));
        }
        return b.build();
    }

    private static final class Moved extends HierarchicalModel<Thing> {
        final ModelPart root;

        Moved(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(Thing entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

        void does(Random random, StringBuilder b) {
            AnimationState state = new AnimationState();
            AnimationDefinition one = moves(random, 0.5F + random.nextInt(8) / 2.0F), other = moves(random, 1.0F);
            state.start(random.nextInt(100));
            for (int i = 0; i < 6; i++) {
                root.getAllParts().forEach(ModelPart::resetPose);
                switch (random.nextInt(4)) {
                    case 0 -> animateWalk(one, random.nextFloat() * 90, random.nextFloat(), 1 + random.nextInt(3), 1 + random.nextInt(3));
                    case 1 -> applyStatic(other);
                    case 2 -> animate(state, one, 100 + random.nextFloat() * 300, 0.5F + random.nextInt(3));
                    default -> animate(state, other, 100 + random.nextFloat() * 300);
                }
                b.append("; ").append(state.getAccumulatedTime()).append(state.isStarted()).append(' ');
                for (String part : new String[] {"root", "head", "nose", "tip", "body"}) {
                    ModelPart p = getAnyDescendantWithName(part).orElse(null);
                    if (p == null) b.append("none ");
                    else said(b, p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale);
                }
            }
        }
    }

    static void ask(DrawProbe.Say say) {
        for (int n = 0; n < 160; n++) {
            int seed = n;
            say.p("being drawn " + n, () -> drawn(seed));
        }
        for (int n = 0; n < 120; n++) {
            int seed = n;
            say.p("being moved " + n, () -> {
                Random random = new Random(9000 + seed);
                StringBuilder b = new StringBuilder();
                new Moved(made(random)).does(random, b);
                return b;
            });
        }
    }
}
