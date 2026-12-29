package net.minecraft.client.sounds;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.resources.model.HorizonAssets;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** The stand-in for the game's SoundManager: the sounds there are, as each namespace's `sounds.json` has them, played by Horizon's client for this player alone (SoundEngine). */
public class SoundManager extends SimplePreparableReloadListener {
    public static final ResourceLocation EMPTY_SOUND_LOCATION = ResourceLocation.withDefaultNamespace("empty");
    public static final Sound EMPTY_SOUND = new Sound(EMPTY_SOUND_LOCATION, 1.0F, 1.0F, 1, 16);
    public static final ResourceLocation INTENTIONALLY_EMPTY_SOUND_LOCATION = ResourceLocation.withDefaultNamespace("intentionally_empty");
    public static final WeighedSoundEvents INTENTIONALLY_EMPTY_SOUND_EVENT = new WeighedSoundEvents(INTENTIONALLY_EMPTY_SOUND_LOCATION, null);
    public static final Sound INTENTIONALLY_EMPTY_SOUND = new Sound(INTENTIONALLY_EMPTY_SOUND_LOCATION, 1.0F, 1.0F, 1, 16);

    private final Map<ResourceLocation, WeighedSoundEvents> registry = new HashMap<>();
    private final Set<String> read = new HashSet<>();
    /** The namespaces whose file can't be read here. */
    private final Set<String> unread = new HashSet<>();
    /** Opened by a mod's access transformer (Mekanism's). */
    public final SoundEngine soundEngine = new SoundEngine(this, null, null);

    SoundManager() {}

    /** Not the game's: the one there is. */
    public static final SoundManager HORIZON = new SoundManager();

    /** Not the game's: one of those sounds alone, for the client's probe. */
    public static SoundManager horizonOf(Map<ResourceLocation, WeighedSoundEvents> sounds) {
        SoundManager made = new SoundManager();
        made.registry.putAll(sounds);
        for (ResourceLocation id : sounds.keySet()) made.read.add(id.getNamespace());
        return made;
    }

    public WeighedSoundEvents getSoundEvent(ResourceLocation location) {
        String namespace = location.getNamespace();
        if (read.add(namespace) && !read(namespace)) unread.add(namespace);
        WeighedSoundEvents known = registry.get(location);
        if (known != null || !unread.contains(namespace)) return known;
        // Horizon has its files all the same: played as it has them.
        WeighedSoundEvents made = new WeighedSoundEvents(location, null);
        made.addSound(new Sound(location, 1.0F, 1.0F, 1, 16));
        registry.put(location, made);
        return made;
    }

    /** A namespace's `sounds.json`: each sound's files, a name alone or with its own numbers; one that is another sound is that one's. False when there is none to read. */
    private boolean read(String namespace) {
        String text = HorizonAssets.find(ResourceLocation.fromNamespaceAndPath(namespace, "sounds.json"));
        if (text == null) return false;
        for (Map.Entry<String, JsonElement> e : JsonParser.parseString(text).getAsJsonObject().entrySet()) {
            JsonObject one = e.getValue().getAsJsonObject();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, e.getKey());
            WeighedSoundEvents events = new WeighedSoundEvents(id, one.has("subtitle") ? one.get("subtitle").getAsString() : null);
            if (one.has("sounds")) for (JsonElement file : one.getAsJsonArray("sounds")) events.addSound(file(file));
            registry.put(id, events);
        }
        return true;
    }

    private Weighted<Sound> file(JsonElement of) {
        if (!of.isJsonObject()) return new Sound(ResourceLocation.parse(of.getAsString()), 1.0F, 1.0F, 1, 16);
        JsonObject o = of.getAsJsonObject();
        ResourceLocation name = ResourceLocation.parse(o.get("name").getAsString());
        float volume = o.has("volume") ? o.get("volume").getAsFloat() : 1.0F, pitch = o.has("pitch") ? o.get("pitch").getAsFloat() : 1.0F;
        int weight = o.has("weight") ? o.get("weight").getAsInt() : 1, distance = o.has("attenuation_distance") ? o.get("attenuation_distance").getAsInt() : 16;
        if (!o.has("type") || !o.get("type").getAsString().equals("event")) return new Sound(name, volume, pitch, weight, distance);
        return new HorizonSoundOf(this, name, volume, pitch, weight);
    }

    public Collection<ResourceLocation> getAvailableSounds() {
        return registry.keySet();
    }

    public void play(SoundInstance sound) {
        soundEngine.play(sound);
    }

    public void playDelayed(SoundInstance sound, int delay) {
        soundEngine.playDelayed(sound, delay);
    }

    public void stop() {
        soundEngine.stopAll();
    }

    public void stop(SoundInstance sound) {
        soundEngine.stop(sound);
    }

    public void stop(ResourceLocation id, net.minecraft.sounds.SoundSource category) {
        soundEngine.stop(id, category);
    }

    public boolean isActive(SoundInstance sound) {
        return soundEngine.isActive(sound);
    }

    public void tick(boolean isGamePaused) {
        soundEngine.tick(isGamePaused);
    }

    public void addListener(SoundEventListener listener) {
        soundEngine.addEventListener(listener);
    }

    public void removeListener(SoundEventListener listener) {
        soundEngine.removeEventListener(listener);
    }

    protected Preparations prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.sounds.SoundManager.prepare");
    }

    protected void apply(Preparations object, ResourceManager resourceManager, ProfilerFiller profiler) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.sounds.SoundManager.apply");
    }

    /** What the game reads of its sounds' files: Horizon reads them. */
    protected static class Preparations {
        protected Preparations() {}
    }
}
