package net.local.color.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder;
import net.local.color.Colorfly;
import net.local.color.ModCreativeTab;
import net.local.color.ModEntities;
import net.local.color.ModPotions;
import net.local.color.ModTags;
import net.local.color.entity.AbstractColorflyEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public class ColorflyFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Colorfly.initialize();

        FabricDefaultAttributeRegistry.register(ModEntities.GREENFLY, AbstractColorflyEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.BLUEFLY, AbstractColorflyEntity.createAttributes());

        SpawnPlacements.register(ModEntities.GREENFLY, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractColorflyEntity::canSpawn);
        SpawnPlacements.register(ModEntities.BLUEFLY, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractColorflyEntity::canSpawn);

        // Same weights and group sizes as the original; which biomes is set by the spawns_* biome tags.
        BiomeModifications.addSpawn(BiomeSelectors.tag(ModTags.SPAWNS_GREENFLY), MobCategory.AMBIENT, ModEntities.GREENFLY, 10, 10, 15);
        BiomeModifications.addSpawn(BiomeSelectors.tag(ModTags.SPAWNS_BLUEFLY), MobCategory.AMBIENT, ModEntities.BLUEFLY, 1, 1, 3);

        FabricPotionBrewingBuilder.BUILD.register(ModPotions::addMixes);

        CreativeModeTabEvents.modifyOutputEvent(ModCreativeTab.INGREDIENTS)
                .register(out -> out.insertAfter(ModCreativeTab.INGREDIENTS_AFTER, ModCreativeTab.ingredients()));
        CreativeModeTabEvents.modifyOutputEvent(ModCreativeTab.FUNCTIONAL_BLOCKS)
                .register(out -> out.insertAfter(ModCreativeTab.FUNCTIONAL_AFTER, ModCreativeTab.functional()));
        CreativeModeTabEvents.modifyOutputEvent(ModCreativeTab.SPAWN_EGGS)
                .register(out -> out.insertAfter(ModCreativeTab.SPAWN_EGGS_AFTER, ModCreativeTab.spawnEggs()));
    }
}
