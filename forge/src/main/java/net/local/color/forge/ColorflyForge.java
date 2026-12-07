package net.local.color.forge;

import net.local.color.Colorfly;
import net.local.color.ModCreativeTab;
import net.local.color.ModEntities;
import net.local.color.ModItems;
import net.local.color.ModPotions;
import net.local.color.Reg;
import net.local.color.entity.AbstractColorflyEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Colorfly.MOD_ID)
public class ColorflyForge {
    public ColorflyForge() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Reg.defer();
        bus.addListener(ColorflyForge::register);
        bus.addListener(ColorflyForge::attributes);
        bus.addListener(ColorflyForge::spawnPlacements);
        bus.addListener(ColorflyForge::creativeTabs);
        bus.addListener(ColorflyForge::setup);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void register(RegisterEvent event) {
        // Blocks fire first; building every object there keeps the original static holders, then each registry takes its own.
        if (event.getRegistryKey().equals(Registries.BLOCK)) Colorfly.initialize();
        ResourceKey key = event.getRegistryKey();
        Reg.drain(key, (id, value) -> event.register(key, id, () -> value));
    }

    static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Awkward potion plus either bottle brews the glowing potion, in every potion container like a vanilla mix.
            for (Item container : new Item[]{Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
                ItemStack awkward = PotionUtils.setPotion(new ItemStack(container), Potions.AWKWARD);
                ItemStack glowing = PotionUtils.setPotion(new ItemStack(container), ModPotions.GLOWING_POTION);
                for (Item bottle : new Item[]{ModItems.GREENFLY_BOTTLE, ModItems.BLUEFLY_BOTTLE}) {
                    BrewingRecipeRegistry.addRecipe(new BrewingRecipe(StrictNBTIngredient.of(awkward), Ingredient.of(bottle), glowing));
                }
            }
        });
    }

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GREENFLY, AbstractColorflyEntity.createAttributes().build());
        event.put(ModEntities.BLUEFLY, AbstractColorflyEntity.createAttributes().build());
    }

    static void spawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.GREENFLY, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AbstractColorflyEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.BLUEFLY, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AbstractColorflyEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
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
            event.getEntries().putAfter(prev, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            prev = stack;
        }
    }
}
