package net.local.color;

import net.local.color.item.ColorflyBottleItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;

public final class ModItems {
    public static final Item GREENFLY_BOTTLE = register("greenfly_bottle",
            new ColorflyBottleItem(ModEntities.GREENFLY, new Item.Properties().stacksTo(16)));
    public static final Item BLUEFLY_BOTTLE = register("bluefly_bottle",
            new ColorflyBottleItem(ModEntities.BLUEFLY, new Item.Properties().stacksTo(16)));
    public static final Item GREENFLY_LANTERN = block(ModBlocks.GREENFLY_LANTERN);
    public static final Item BLUEFLY_LANTERN = block(ModBlocks.BLUEFLY_LANTERN);
    // Egg colours from the original.
    public static final Item GREENFLY_SPAWN_EGG = register("greenfly_spawn_egg",
            new SpawnEggItem(ModEntities.GREENFLY, 0x959B9B, 0x85F1BC, new Item.Properties()));
    public static final Item BLUEFLY_SPAWN_EGG = register("bluefly_spawn_egg",
            new SpawnEggItem(ModEntities.BLUEFLY, 0x959B9B, 0x9FEDF4, new Item.Properties()));

    private ModItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Colorfly.id(name), item);
    }

    private static Item block(Block block) {
        return Registry.register(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK.getKey(block), new BlockItem(block, new Item.Properties()));
    }

    public static void initialize() {}
}
