package net.local.color;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    public static final TagKey<Block> COLORFLY_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, Colorfly.id("colorfly_spawnable_on"));
    public static final TagKey<Biome> SPAWNS_GREENFLY = TagKey.create(Registries.BIOME, Colorfly.id("spawns_greenfly"));
    public static final TagKey<Biome> SPAWNS_BLUEFLY = TagKey.create(Registries.BIOME, Colorfly.id("spawns_bluefly"));

    private ModTags() {}

    /** Entity types that make a colorfly blink the given signal, from data/color/tags/entity_type/blink/NAME.json. */
    public static TagKey<EntityType<?>> blink(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, Colorfly.id("blink/" + name));
    }
}
