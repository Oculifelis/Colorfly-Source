package net.local.color.neoforge;

import net.local.color.Colorfly;
import net.local.color.ModCreativeTab;
import net.local.color.ModEntities;
import net.local.color.ModPotions;
import net.local.color.entity.AbstractColorflyEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Colorfly.MOD_ID)
public class ColorflyNeoForge {
    public ColorflyNeoForge(IEventBus bus) {
        bus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(Registries.BLOCK)) Colorfly.initialize();
        });
        bus.addListener(ColorflyNeoForge::attributes);
        bus.addListener(ColorflyNeoForge::spawnPlacements);
        bus.addListener(ColorflyNeoForge::creativeTabs);
        NeoForge.EVENT_BUS.addListener((RegisterBrewingRecipesEvent event) -> ModPotions.addMixes(event.getBuilder()));
    }

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GREENFLY, AbstractColorflyEntity.createAttributes().build());
        event.put(ModEntities.BLUEFLY, AbstractColorflyEntity.createAttributes().build());
    }

    static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.GREENFLY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AbstractColorflyEntity::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.BLUEFLY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AbstractColorflyEntity::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    static void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(ModCreativeTab.INGREDIENTS)) after(event, ModCreativeTab.INGREDIENTS_AFTER, ModCreativeTab.ingredients());
        else if (event.getTabKey().equals(ModCreativeTab.FUNCTIONAL_BLOCKS)) after(event, ModCreativeTab.FUNCTIONAL_AFTER, ModCreativeTab.functional());
        else if (event.getTabKey().equals(ModCreativeTab.SPAWN_EGGS)) after(event, ModCreativeTab.SPAWN_EGGS_AFTER, ModCreativeTab.spawnEggs());
    }

    private static void after(BuildCreativeModeTabContentsEvent event, ItemLike anchor, ItemLike[] items) {
        ItemStack prev = new ItemStack(anchor);
        for (ItemLike item : items) {
            ItemStack stack = new ItemStack(item);
            event.insertAfter(prev, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            prev = stack;
        }
    }
}
