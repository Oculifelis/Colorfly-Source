package net.local.color.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.local.color.Colorfly;

/**
 * Plays the blink clips from colorfly.animation.json. Only the Anim bone's position is keyed in that file,
 * so a clip is a list of keyframes on one offset. A keyframe's easing shapes the segment that ends on it.
 */
public final class ColorflyAnimation {
    /** The original controller played every clip at this speed. */
    public static final float SPEED = 1.25F;
    private static final Map<String, Clip> CLIPS = load();

    private ColorflyAnimation() {}

    record Key(float time, float x, float y, float z, boolean easeInExpo) {}

    record Clip(float length, List<Key> keys) {}

    /** Offset of the Anim bone in model pixels, {@code seconds} into the named clip. Zero once the clip ends. */
    public static void sample(String name, float seconds, float[] out) {
        out[0] = out[1] = out[2] = 0;
        Clip clip = CLIPS.get(name);
        if (clip == null || clip.keys().isEmpty() || seconds < 0 || seconds > clip.length()) return;
        List<Key> keys = clip.keys();
        Key prev = keys.get(0);
        if (seconds <= prev.time()) {
            set(out, prev);
            return;
        }
        for (int i = 1; i < keys.size(); i++) {
            Key next = keys.get(i);
            if (seconds <= next.time()) {
                float span = next.time() - prev.time();
                float f = span <= 0 ? 1 : (seconds - prev.time()) / span;
                if (next.easeInExpo()) f = f == 0 ? 0 : (float) Math.pow(2, 10 * f - 10);
                out[0] = prev.x() + (next.x() - prev.x()) * f;
                out[1] = prev.y() + (next.y() - prev.y()) * f;
                out[2] = prev.z() + (next.z() - prev.z()) * f;
                return;
            }
            prev = next;
        }
        set(out, prev);
    }

    private static void set(float[] out, Key k) {
        out[0] = k.x();
        out[1] = k.y();
        out[2] = k.z();
    }

    private static Map<String, Clip> load() {
        Map<String, Clip> clips = new HashMap<>();
        try (InputStream in = ColorflyAnimation.class.getResourceAsStream("/assets/color/animations/colorfly.animation.json")) {
            if (in == null) {
                Colorfly.LOGGER.error("Colorfly animation file is missing");
                return clips;
            }
            JsonObject anims = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonObject("animations");
            for (Map.Entry<String, JsonElement> e : anims.entrySet()) {
                String name = e.getKey().substring(e.getKey().lastIndexOf('.') + 1);
                JsonObject anim = e.getValue().getAsJsonObject();
                float length = anim.has("animation_length") ? anim.get("animation_length").getAsFloat() : 0;
                List<Key> keys = new ArrayList<>();
                JsonObject bones = anim.getAsJsonObject("bones");
                if (bones != null && bones.has("Anim") && bones.getAsJsonObject("Anim").has("position")) {
                    JsonObject pos = bones.getAsJsonObject("Anim").getAsJsonObject("position");
                    for (Map.Entry<String, JsonElement> k : pos.entrySet()) {
                        JsonObject kf = k.getValue().getAsJsonObject();
                        JsonArray v = kf.getAsJsonArray("vector");
                        boolean expo = kf.has("easing") && "easeInExpo".equals(kf.get("easing").getAsString());
                        keys.add(new Key(Float.parseFloat(k.getKey()), v.get(0).getAsFloat(), v.get(1).getAsFloat(),
                                v.get(2).getAsFloat(), expo));
                    }
                    keys.sort((a, b) -> Float.compare(a.time(), b.time()));
                }
                clips.put(name, new Clip(length, keys));
            }
        } catch (Exception ex) {
            Colorfly.LOGGER.error("Could not read the colorfly animations", ex);
        }
        return clips;
    }
}
