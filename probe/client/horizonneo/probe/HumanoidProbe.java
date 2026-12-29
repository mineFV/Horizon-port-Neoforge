package horizonneo.probe;

import java.util.Random;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** A body with a head, two arms and two legs: its boxes, and how each part is turned as it walks, sits, swims, glides, strikes, and holds what it holds; to the bit. */
final class HumanoidProbe {
    private HumanoidProbe() {}

    /** One that is told what it does. */
    private static final class One extends PathfinderMob {
        HumanoidArm main;
        boolean uses, swims, crouches;
        InteractionHand hand;
        int glides;
        float swim;
        Vec3 goes;

        @SuppressWarnings("unchecked")
        private One() {
            super((EntityType<? extends PathfinderMob>) (EntityType<?>) EntityType.PIG, null);
        }

        @Override
        public HumanoidArm getMainArm() {
            return main;
        }

        @Override
        public boolean isUsingItem() {
            return uses;
        }

        @Override
        public InteractionHand getUsedItemHand() {
            return hand;
        }

        @Override
        public ItemStack getUseItem() {
            return ItemStack.EMPTY;
        }

        @Override
        public int getFallFlyingTicks() {
            return glides;
        }

        @Override
        public boolean isVisuallySwimming() {
            return swims;
        }

        @Override
        public boolean isCrouching() {
            return crouches;
        }

        @Override
        public float getSwimAmount(float partialTicks) {
            return swim;
        }

        @Override
        public Vec3 getDeltaMovement() {
            return goes;
        }
    }

    private static One one(Random random) {
        One one;
        try {
            java.lang.reflect.Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
            f.setAccessible(true);
            one = (One) f.get(null).getClass().getMethod("allocateInstance", Class.class).invoke(f.get(null), One.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        one.main = random.nextInt(4) == 0 ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        one.uses = random.nextInt(3) == 0;
        one.hand = random.nextBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        one.swims = random.nextBoolean();
        one.crouches = random.nextInt(4) == 0;
        one.glides = random.nextInt(4) == 0 ? random.nextInt(12) : 0;
        one.swim = random.nextInt(3) == 0 ? random.nextFloat() : 0.0F;
        one.goes = new Vec3(random.nextDouble() - 0.5, random.nextDouble() * 2 - 1, random.nextDouble() * 2);
        one.swingingArm = random.nextInt(3) == 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        return one;
    }

    private static final String[] PARTS = {"head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg"};

    private static String of(ModelPart root) {
        StringBuilder b = new StringBuilder();
        for (String name : PARTS) {
            ModelPart p = root.getChild(name);
            b.append(name).append(' ');
            for (float f : new float[] {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot}) b.append(DrawProbe.bits(f)).append(' ');
        }
        return b.toString();
    }

    private static ModelPart root(Random random) {
        return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64).bakeRoot();
    }

    static void ask(DrawProbe.Say say) {
        for (float larger : new float[] {0.0F, 0.5F, 1.0F}) {
            say.p("humanoid's boxes " + larger, () -> {
                ModelPart root = LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(larger), larger * 3), 64, 32).bakeRoot();
                StringBuilder b = new StringBuilder(of(root));
                root.visit(new com.mojang.blaze3d.vertex.PoseStack(), (pose, path, index, cube) -> b.append(path).append(index).append(' ').append(cube.minX).append(',').append(cube.minY).append(',').append(cube.minZ)
                        .append(',').append(cube.maxX).append(',').append(cube.maxY).append(',').append(cube.maxZ).append(' '));
                return b;
            });
        }
        HumanoidModel.ArmPose[] poses = {HumanoidModel.ArmPose.EMPTY, HumanoidModel.ArmPose.ITEM, HumanoidModel.ArmPose.BLOCK, HumanoidModel.ArmPose.BOW_AND_ARROW, HumanoidModel.ArmPose.THROW_SPEAR,
                HumanoidModel.ArmPose.CROSSBOW_HOLD, HumanoidModel.ArmPose.SPYGLASS, HumanoidModel.ArmPose.TOOT_HORN, HumanoidModel.ArmPose.BRUSH};
        for (int n = 0; n < 400; n++) {
            int seed = n;
            say.p("humanoid moves " + n, () -> {
                Random random = new Random(12000 + seed);
                ModelPart root = root(random);
                HumanoidModel<One> model = new HumanoidModel<>(root);
                One one = one(random);
                model.rightArmPose = poses[random.nextInt(3) == 0 ? random.nextInt(poses.length) : 0];
                model.leftArmPose = poses[random.nextInt(3) == 0 ? random.nextInt(poses.length) : 0];
                model.riding = random.nextInt(4) == 0;
                model.crouching = random.nextInt(4) == 0;
                model.attackTime = random.nextInt(3) == 0 ? random.nextFloat() : 0.0F;
                StringBuilder b = new StringBuilder();
                // Twice: what the first left counts where it swims.
                for (int i = 0; i < 2; i++) {
                    float walks = random.nextFloat() * 60, much = random.nextFloat(), age = random.nextFloat() * 400, yaw = random.nextFloat() * 180 - 90, pitch = random.nextFloat() * 180 - 90;
                    model.prepareMobModel(one, walks, much, 0.5F);
                    model.setupAnim(one, walks, much, age, yaw, pitch);
                    b.append(of(root));
                }
                return b;
            });
        }
        for (int n = 0; n < 40; n++) {
            int seed = n;
            say.p("arms move " + n, () -> {
                Random random = new Random(13000 + seed);
                ModelPart root = root(random);
                One one = one(random);
                ModelPart right = root.getChild("right_arm"), left = root.getChild("left_arm"), head = root.getChild("head");
                for (ModelPart p : new ModelPart[] {right, left, head}) p.setRotation(random.nextFloat() - 0.5F, random.nextFloat() - 0.5F, random.nextFloat() - 0.5F);
                float strikes = random.nextFloat(), age = random.nextFloat() * 300;
                switch (seed % 4) {
                    case 0 -> AnimationUtils.animateCrossbowHold(right, left, head, random.nextBoolean());
                    case 1 -> AnimationUtils.swingWeaponDown(right, left, one, strikes, age);
                    case 2 -> AnimationUtils.animateZombieArms(left, right, random.nextBoolean(), strikes, age);
                    default -> AnimationUtils.bobArms(right, left, age);
                }
                return of(root);
            });
        }
    }
}
