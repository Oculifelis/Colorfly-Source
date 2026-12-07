package net.local.color;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Registers straight away (Fabric), or holds entries until the loader's own register event for that registry (Forge).
 */
public final class Reg {
    private static boolean deferred;
    private static final Map<ResourceKey<?>, List<Map.Entry<ResourceLocation, Object>>> QUEUE = new LinkedHashMap<>();

    private Reg() {}

    public static void defer() {
        deferred = true;
    }

    public static <T> T add(Registry<T> registry, ResourceLocation id, T value) {
        if (!deferred) return Registry.register(registry, id, value);
        QUEUE.computeIfAbsent(registry.key(), k -> new ArrayList<>()).add(Map.entry(id, value));
        return value;
    }

    public static void drain(ResourceKey<?> registry, BiConsumer<ResourceLocation, Object> sink) {
        List<Map.Entry<ResourceLocation, Object>> entries = QUEUE.remove(registry);
        if (entries != null) entries.forEach(e -> sink.accept(e.getKey(), e.getValue()));
    }
}
