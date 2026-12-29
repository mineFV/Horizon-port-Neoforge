package horizonneo.probe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.minecraft.client.gui.HorizonCanvas;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** An arrow, drawn as it flies, as it shakes where it stuck: corner by corner to the bit; and what a sound with a place is made of. */
final class ArrowDrawnProbe {
    private ArrowDrawnProbe() {}

    private static final class Shot extends AbstractArrow {
        private Shot() {
            super(EntityType.ARROW, null);
        }

        @Override
        protected ItemStack getDefaultPickupItem() {
            return ItemStack.EMPTY;
        }

        /** Its own would ask its level for its team. */
        @Override
        public net.minecraft.network.chat.Component getDisplayName() {
            return net.minecraft.network.chat.Component.literal("shot");
        }
    }

    private static final class Written implements VertexConsumer, MultiBufferSource {
        final StringBuilder all = new StringBuilder();

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            all.append(type.mode());
            return this;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            all.append(" |");
            return said(x, y, z);
        }

        private VertexConsumer said(float... of) {
            for (float f : of) all.append(DrawProbe.bits(f)).append(' ');
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            all.append(r).append(',').append(g).append(',').append(b).append(',').append(a).append(' ');
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return said(u, v);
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
            return said(x, y, z);
        }
    }

    private static final class Drawer extends ArrowRenderer<Shot> {
        Drawer() {
            super(HorizonCanvas.context());
        }

        @Override
        public ResourceLocation getTextureLocation(Shot entity) {
            return ResourceLocation.parse("m:textures/a.png");
        }

        @Override
        protected boolean shouldShowName(Shot entity) {
            return false;
        }
    }

    /** Made without its constructor, which wants a loader's registries. */
    private static Shot shot() {
        try {
            java.lang.reflect.Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
            f.setAccessible(true);
            Shot one = (Shot) f.get(null).getClass().getMethod("allocateInstance", Class.class).invoke(f.get(null), Shot.class);
            for (java.lang.reflect.Field own : net.minecraft.world.entity.Entity.class.getDeclaredFields()) {
                // The stand-ins' own: it is in no world.
                if (!own.getName().equals("horizonId")) continue;
                own.setAccessible(true);
                own.setInt(one, -1);
            }
            return one;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object drawn(int n) {
        Random random = new Random(400 + n);
        Shot one = shot();
        if (n > 0) {
            one.setYRot(random.nextInt(720) - 360);
            one.setXRot(random.nextInt(360) / 2.0F - 90);
            one.yRotO = one.getYRot() + random.nextInt(40) - 20;
            one.xRotO = one.getXRot() + random.nextInt(40) - 20;
        }
        if (n % 3 == 1) one.shakeTime = random.nextInt(8);
        Written into = new Written();
        PoseStack pose = new PoseStack();
        if (n > 1) pose.translate(1.5, 2.25, -3.0);
        new Drawer().render(one, random.nextInt(360), n == 0 ? 0 : random.nextInt(9) / 8.0F, pose, into, 15728880 - random.nextInt(4) * 16);
        return n < 4 ? into.all + " " + pose.clear() : into.all.toString().hashCode() + " " + into.all.length() + " " + pose.clear();
    }

    /** What it was given: asked of a sound's own volume and pitch, the game reads its file too, which no one read here. */
    private static Object given(SoundInstance sound, String field) throws ReflectiveOperationException {
        java.lang.reflect.Field of = net.minecraft.client.resources.sounds.AbstractSoundInstance.class.getDeclaredField(field);
        of.setAccessible(true);
        return of.get(sound);
    }

    private static String of(SoundInstance sound) throws ReflectiveOperationException {
        return sound.getLocation() + " " + sound.getSource() + " " + given(sound, "volume") + " " + given(sound, "pitch") + " " + sound.getX() + " " + sound.getY() + " " + sound.getZ() + " " + sound.isLooping() + " "
                + sound.getDelay() + " " + sound.getAttenuation() + " " + sound.isRelative() + " " + sound.canStartSilent() + sound.canPlaySound();
    }

    static void ask(DrawProbe.Say say) {
        for (int n = 0; n < 40; n++) {
            int seed = n;
            say.p("arrow drawn " + n, () -> drawn(seed));
        }
        say.p("arrow's corner", () -> {
            Written into = new Written();
            PoseStack pose = new PoseStack();
            pose.translate(1.0, 2.0, 3.0);
            new Drawer().vertex(pose.last(), into, 1, 2, 3, 0.5F, 0.25F, 1, 0, 0, 240);
            new Drawer().vertex(pose.last(), into, 1, 2, 3, 0.5F, 0.25F, 0, 1, 0, 15728640);
            new Drawer().vertex(pose.last(), into, 1, 2, 3, 0.5F, 0.25F, 0, 0, 1, 15728880);
            return into.all;
        });
        SoundEvent heard = SoundEvent.createVariableRangeEvent(ResourceLocation.parse("m:heard"));
        say.p("sound with a place", () -> {
            StringBuilder b = new StringBuilder();
            for (SoundInstance sound : new SoundInstance[] {new SimpleSoundInstance(heard, SoundSource.NEUTRAL, 0.5F, 1.25F, RandomSource.create(3), new BlockPos(1, 2, 3)),
                    new SimpleSoundInstance(heard, SoundSource.BLOCKS, 0.75F, 0.5F, RandomSource.create(3), 1.25, 2.5, -3.0),
                    new SimpleSoundInstance(ResourceLocation.parse("m:other"), SoundSource.MUSIC, 0.75F, 0.5F, RandomSource.create(3), true, 5, SoundInstance.Attenuation.NONE, 1.25, 2.5, -3.0, true),
                    SimpleSoundInstance.forMusic(heard), SimpleSoundInstance.forJukeboxSong(heard, new Vec3(1, 2, 3)), SimpleSoundInstance.forLocalAmbience(heard, 0.75F, 0.5F),
                    SimpleSoundInstance.forAmbientAddition(heard), SimpleSoundInstance.forAmbientMood(heard, RandomSource.create(3), 1, 2, 3), SimpleSoundInstance.forUI(heard, 0.5F)}) {
                b.append(of(sound)).append("; ");
            }
            return b;
        });
        ClampedItemPropertyFunction property = (stack, level, holder, seed) -> seed / 4.0F;
        say.p("clamped number", () -> {
            StringBuilder b = new StringBuilder();
            for (int n = -2; n < 7; n++) b.append(property.call(ItemStack.EMPTY, (ClientLevel) null, (LivingEntity) null, n)).append('/').append(property.unclampedCall(ItemStack.EMPTY, null, null, n)).append(' ');
            return b;
        });
    }
}
