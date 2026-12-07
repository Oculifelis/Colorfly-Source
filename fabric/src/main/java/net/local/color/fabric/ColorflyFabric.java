package net.local.color.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.local.color.Colorfly;
import net.local.color.ModCreativeTab;
import net.local.color.ModEntities;
import net.local.color.ModPotions;
import net.local.color.ModTags;
import net.local.color.entity.AbstractColorflyEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.local.color.ModItems;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public class ColorflyFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Colorfly.initialize();

        FabricDefaultAttributeRegistry.register(ModEntities.GREENFLY, AbstractColorflyEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.BLUEFLY, AbstractColorflyEntity.createAttributes());

        SpawnPlacements.register(ModEntities.GREENFLY, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractColorflyEntity::canSpawn);
        SpawnPlacements.register(ModEntities.BLUEFLY, SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractColorflyEntity::canSpawn);

        // Same weights and group sizes as the original; which biomes is set by the spawns_* biome tags.
        BiomeModifications.addSpawn(BiomeSelectors.tag(ModTags.SPAWNS_GREENFLY), MobCategory.AMBIENT, ModEntities.GREENFLY, 10, 10, 15);
        BiomeModifications.addSpawn(BiomeSelectors.tag(ModTags.SPAWNS_BLUEFLY), MobCategory.AMBIENT, ModEntities.BLUEFLY, 1, 1, 3);

        // Awkward potion plus either bottle brews the glowing potion.
        PotionBrewing.addMix(Potions.AWKWARD, ModItems.GREENFLY_BOTTLE, ModPotions.GLOWING_POTION);
        PotionBrewing.addMix(Potions.AWKWARD, ModItems.BLUEFLY_BOTTLE, ModPotions.GLOWING_POTION);

        ItemGroupEvents.modifyEntriesEvent(ModCreativeTab.INGREDIENTS)
                .register(out -> out.addAfter(ModCreativeTab.INGREDIENTS_AFTER, ModCreativeTab.ingredients()));
        ItemGroupEvents.modifyEntriesEvent(ModCreativeTab.FUNCTIONAL_BLOCKS)
                .register(out -> out.addAfter(ModCreativeTab.FUNCTIONAL_AFTER, ModCreativeTab.functional()));
        ItemGroupEvents.modifyEntriesEvent(ModCreativeTab.SPAWN_EGGS)
                .register(out -> out.addAfter(ModCreativeTab.SPAWN_EGGS_AFTER, ModCreativeTab.spawnEggs()));
    }
}
