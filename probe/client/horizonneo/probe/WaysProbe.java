package horizonneo.probe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Each way to draw the stand-ins have (RenderType), whole: its corners, how what is behind shows through, its light...; and the names of the models' layers. */
final class WaysProbe {
    private WaysProbe() {}

    /** Those of the stand-ins': the game has a few more (a glint, the clouds, the end's portals). */
    private static final String[] WAYS = {"armorCutoutNoCull", "beaconBeam", "breezeEyes", "breezeWind", "createArmorDecalCutoutNoCull", "cutout", "cutoutMipped", "debugFilledBox", "debugQuads", "debugSectionQuads",
            "dragonRays", "energySwirl", "entityCutout", "entityCutoutNoCull", "entityCutoutNoCullZOffset", "entityDecal", "entityNoOutline", "entityShadow", "entitySmoothCutout", "entitySolid", "entityTranslucent",
            "entityTranslucentCull", "entityTranslucentEmissive", "eyes", "gui", "guiGhostRecipeOverlay", "guiOverlay", "guiTextHighlight", "itemEntityTranslucentCull", "leash", "lightning", "lineStrip", "lines", "solid",
            "text", "textBackground", "textBackgroundSeeThrough", "textIntensity", "textIntensityPolygonOffset", "textIntensitySeeThrough", "textPolygonOffset", "textSeeThrough", "translucent", "translucentMovingBlock",
            "tripwire"};

    private static Object field(Object of, Class<?> in, String name) throws ReflectiveOperationException {
        Field f = in.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(of);
    }

    /** A part of how it draws: its name and what is said of it. */
    private static String part(Object state, String name) throws ReflectiveOperationException {
        Object shard = field(state, state.getClass(), name);
        StringBuilder b = new StringBuilder(" ").append(field(shard, RenderStateShard.class, "name"));
        for (Class<?> c = shard.getClass(); c != RenderStateShard.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType() != boolean.class && f.getType() != java.util.Optional.class) continue;
                f.setAccessible(true);
                b.append(' ').append(f.getName()).append('=').append(f.get(shard));
            }
        }
        return b.toString();
    }

    private static String of(RenderType type) throws ReflectiveOperationException {
        Object state = field(type, type.getClass(), "state");
        StringBuilder b = new StringBuilder().append(field(type, RenderStateShard.class, "name")).append(' ').append(type.mode()).append(' ').append(type.format().getVertexSize()).append(' ').append(type.bufferSize())
                .append(' ').append(type.affectsCrumbling()).append(' ').append(field(type, RenderType.class, "sortOnUpload")).append(type.canConsolidateConsecutiveGeometry());
        for (String part : new String[] {"textureState", "transparencyState", "depthTestState", "cullState", "lightmapState", "overlayState", "layeringState", "outputState", "writeMaskState", "texturingState"}) {
            b.append(part(state, part));
        }
        return b.toString();
    }

    static void ask(DrawProbe.Say say) {
        ResourceLocation picture = ResourceLocation.parse("m:t.png");
        java.util.Set<String> asked = java.util.Set.of(WAYS);
        Map<String, Method> all = new TreeMap<>();
        for (Method m : RenderType.class.getMethods()) {
            if (Modifier.isStatic(m.getModifiers()) && asked.contains(m.getName())) all.put(m.getName() + java.util.Arrays.toString(m.getParameterTypes()), m);
        }
        for (Map.Entry<String, Method> e : all.entrySet()) {
            for (boolean yes : new boolean[] {true, false}) {
                Method m = e.getValue();
                if (!yes && !java.util.List.of(m.getParameterTypes()).contains(boolean.class)) continue;
                say.p("way " + e.getKey() + " " + yes, () -> {
                    Object[] with = new Object[m.getParameterCount()];
                    for (int i = 0; i < with.length; i++) with[i] = m.getParameterTypes()[i] == ResourceLocation.class ? picture : m.getParameterTypes()[i] == boolean.class ? yes : (Object) 0.5F;
                    RenderType one = (RenderType) m.invoke(null, with);
                    // Whether the game keeps the one it made.
                    return of(one) + (one == m.invoke(null, with));
                });
            }
        }
        say.p("layers", () -> {
            StringBuilder b = new StringBuilder();
            Map<String, Object> names = new TreeMap<>();
            for (Field f : ModelLayers.class.getFields()) if (Modifier.isStatic(f.getModifiers()) && f.get(null) instanceof ModelLayerLocation at) names.put(f.getName(), at);
            for (Map.Entry<String, Object> e : names.entrySet()) b.append(e.getKey()).append('=').append(e.getValue()).append(' ');
            return b.append(ModelLayers.createSignModelName(net.minecraft.world.level.block.state.properties.WoodType.OAK)).append(ModelLayers.createHangingSignModelName(net.minecraft.world.level.block.state.properties.WoodType.CHERRY));
        });
    }
}
