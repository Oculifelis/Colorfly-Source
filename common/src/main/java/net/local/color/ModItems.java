package net.local.color;

import java.util.function.Function;
import net.local.color.item.ColorflyBottleItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;

public final class ModItems {
    public static final Item GREENFLY_BOTTLE = register("greenfly_bottle",
            p -> new ColorflyBottleItem(ModEntities.GREENFLY, p), new Item.Properties().stacksTo(16));
    public static final Item BLUEFLY_BOTTLE = register("bluefly_bottle",
            p -> new ColorflyBottleItem(ModEntities.BLUEFLY, p), new Item.Properties().stacksTo(16));
    public static final Item GREENFLY_LANTERN = block(ModBlocks.GREENFLY_LANTERN);
    public static final Item BLUEFLY_LANTERN = block(ModBlocks.BLUEFLY_LANTERN);
    public static final Item GREENFLY_SPAWN_EGG = register("greenfly_spawn_egg",
            SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.GREENFLY));
    public static final Item BLUEFLY_SPAWN_EGG = register("bluefly_spawn_egg",
            SpawnEggItem::new, new Item.Properties().spawnEgg(ModEntities.BLUEFLY));

    private ModItems() {}

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Colorfly.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
    }

    private static Item block(Block block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BuiltInRegistries.BLOCK.getKey(block));
        return Registry.register(BuiltInRegistries.ITEM, key,
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(key)));
    }

    public static void initialize() {}
}
